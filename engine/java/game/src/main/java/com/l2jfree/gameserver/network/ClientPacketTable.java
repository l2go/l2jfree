/*
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program. If not, see <http://www.gnu.org/licenses/>.
 */
package com.l2jfree.gameserver.network;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.network.L2Client.GameClientState;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.RequestHandler;
import com.l2jfree.gameserver.network.packets.client.*;
import com.l2jfree.gameserver.settings.Settings;

/**
 * Which packet a client may send in which state: an opcode, for some of them a second and a third one. An opcode that
 * is skipped is one the client is known to send and the server has nothing to do for.
 */
final class ClientPacketTable
{
	private static final Logger _log = LoggerFactory.getLogger(ClientPacketTable.class);
	
	private sealed interface Slot
	{
	}
	
	private record Packet(Supplier<? extends @Nullable L2ClientPacket> factory) implements Slot
	{
	}
	
	private record Skipped(String reason) implements Slot
	{
	}
	
	private record Nested(int bytes, Table table) implements Slot
	{
	}
	
	private static final class Table
	{
		private final Map<Integer, Slot> _slots = new HashMap<>();
		
		void on(int opcode, Supplier<? extends @Nullable L2ClientPacket> factory)
		{
			add(opcode, new Packet(factory));
		}
		
		<R> void on(int opcode, Class<R> type, Function<PacketReader, R> reader, RequestHandler<R> handler)
		{
			on(opcode, () -> L2ClientPacket.of(type, reader, handler));
		}
		
		void skip(int opcode, String reason)
		{
			add(opcode, new Skipped(reason));
		}
		
		/** A table of the opcodes that follow this one, {@code bytes} long each. */
		Table nested(int opcode, int bytes)
		{
			Table table = new Table();
			add(opcode, new Nested(bytes, table));
			return table;
		}
		
		private void add(int opcode, Slot slot)
		{
			if (_slots.put(opcode, slot) != null)
				throw new IllegalStateException("Opcode 0x" + Integer.toHexString(opcode) + " is registered twice");
		}
		
		void collect(List<Supplier<? extends @Nullable L2ClientPacket>> factories)
		{
			for (Slot slot : _slots.values())
			{
				if (slot instanceof Packet packet)
					factories.add(packet.factory());
				else if (slot instanceof Nested nested)
					nested.table().collect(factories);
			}
		}
	}
	
	private final Map<GameClientState, Table> _states;
	
	private ClientPacketTable(Map<GameClientState, Table> states)
	{
		_states = states;
	}
	
	/**
	 * The packet of the opcode, reading any further opcodes from the buffer; {@code null} for a skipped opcode and for
	 * an unknown one, which is also reported with all the opcodes read.
	 */
	@Nullable
	L2ClientPacket create(GameClientState state, int opcode, ByteBuffer buf, BiConsumer<GameClientState, int[]> unknown)
	{
		Table table = _states.get(state);
		int[] path = { opcode };
		while (table != null)
		{
			Slot slot = table._slots.get(path[path.length - 1]);
			if (slot instanceof Packet packet)
				return packet.factory().get();
			if (slot instanceof Skipped)
				return null;
			if (!(slot instanceof Nested nested))
				break;
			
			// a third opcode that was not sent counts as zero, a second one as an opcode nothing has
			int next = nested.bytes() == Integer.BYTES ? 0 : -1;
			if (buf.remaining() >= nested.bytes())
				next = readOpcode(buf, nested.bytes());
			else if (Settings.current().server().packetHandlerDebug())
				_log.warn("A client sent opcode 0x" + Integer.toHexString(path[path.length - 1])
						+ " without the opcode that follows it.");
			
			path = Arrays.copyOf(path, path.length + 1);
			path[path.length - 1] = next;
			table = nested.table();
		}
		unknown.accept(state, path);
		return null;
	}
	
	private static int readOpcode(ByteBuffer buf, int bytes)
	{
		return switch (bytes)
		{
			case Byte.BYTES -> buf.get() & 0xff;
			case Short.BYTES -> buf.getShort() & 0xffff;
			default -> buf.getInt();
		};
	}
	
	/** Every factory of the table. */
	List<Supplier<? extends @Nullable L2ClientPacket>> factories()
	{
		List<Supplier<? extends @Nullable L2ClientPacket>> factories = new ArrayList<>();
		for (Table table : _states.values())
			table.collect(factories);
		return factories;
	}
	
	static ClientPacketTable create()
	{

		// CONNECTED
		Table connected = new Table();
		connected.on(0x0e, ProtocolVersion.class, ProtocolVersion::read, ProtocolVersion::handle);
		connected.on(0x2b, AuthLogin.class, AuthLogin::read, AuthLogin::handle);

		// AUTHED
		Table authed = new Table();
		authed.on(0x00, Logout.class, Logout::read, Logout::handle);
		authed.on(0x0c, NewCharacter.class, NewCharacter::read, NewCharacter::handle);
		authed.on(0x0d, CharacterDelete.class, CharacterDelete::read, CharacterDelete::handle);
		authed.skip(0x0f, "MoveBackwardsToLocation, lag issue");
		authed.on(0x12, CharacterSelected.class, CharacterSelected::read, CharacterSelected::handle);
		authed.on(0x13, NewCharacterInit.class, NewCharacterInit::read, NewCharacterInit::handle);
		authed.skip(0x57, "RequestRestart, lag issue");
		authed.on(0x7b, CharacterRestore.class, CharacterRestore::read, CharacterRestore::handle);
		Table authedD0 = authed.nested(0xd0, Short.BYTES);
		authedD0.skip(0x24, "RequestSaveInventoryOrder, lag issue");
		authedD0.on(0x36, CharacterPrevState.class, CharacterPrevState::read, CharacterPrevState::handle);
		authedD0.skip(0x39, "most probably using L2NET");
		authedD0.skip(0x3d, "client definitely sends it right now, enable if supposed to be");
		Table authedD05A = authedD0.nested(0x5a, Integer.BYTES);
		authedD05A.on(0x00, RequestExCubeGameChangeTeam::new);
		authed.skip(0x59, "ValidatePosition");

		// IN_GAME
		Table inGame = new Table();
		inGame.skip(0x12, "CharacterSelected");
		inGame.on(0x00, Logout.class, Logout::read, Logout::handle);
		inGame.on(0x01, AttackRequest.class, AttackRequest::read, AttackRequest::handle);
		inGame.on(0x03, RequestStartPledgeWar::new);
		inGame.on(0x04, RequestReplyStartPledgeWar::new);
		inGame.on(0x05, RequestStopPledgeWar::new);
		inGame.on(0x06, RequestReplyStopPledgeWar::new);
		inGame.on(0x07, RequestSurrenderPledgeWar::new);
		inGame.on(0x08, RequestReplySurrenderPledgeWar::new);
		inGame.on(0x09, RequestSetPledgeCrest::new);
		inGame.on(0x0b, RequestGiveNickName::new);
		inGame.on(0x0f, MoveBackwardToLocation.class, MoveBackwardToLocation::read, MoveBackwardToLocation::handle);
		inGame.skip(0x10, "Say");
		inGame.on(0x11, EnterWorld::new);
		inGame.on(0x14, RequestItemList::new);
		inGame.skip(0x15, "RequestEquipItem");
		inGame.on(0x16, RequestUnEquipItem::new);
		inGame.on(0x17, RequestDropItem::new);
		inGame.on(0x19, UseItem::new);
		inGame.on(0x1a, TradeRequest.class, TradeRequest::read, TradeRequest::handle);
		inGame.on(0x1b, AddTradeItem.class, AddTradeItem::read, AddTradeItem::handle);
		inGame.on(0x1c, TradeDone.class, TradeDone::read, TradeDone::handle);
		inGame.on(0x1f, Action.class, Action::read, Action::handle);
		inGame.on(0x22, RequestLinkHtml.class, RequestLinkHtml::read, RequestLinkHtml::handle);
		inGame.on(0x23, RequestBypassToServer.class, RequestBypassToServer::read, RequestBypassToServer::handle);
		inGame.on(0x24, RequestBBSwrite.class, RequestBBSwrite::read, RequestBBSwrite::handle);
		inGame.skip(0x25, "RequestCreatePledge");
		inGame.on(0x26, RequestJoinPledge::new);
		inGame.on(0x27, RequestAnswerJoinPledge::new);
		inGame.on(0x28, RequestWithdrawalPledge::new);
		inGame.on(0x29, RequestOustPledgeMember::new);
		inGame.on(0x2c, RequestGetItemFromPet::new);
		inGame.on(0x2e, RequestAllyInfo::new);
		inGame.on(0x2f, RequestCrystallizeItem::new);
		inGame.on(0x30, RequestPrivateStoreManageSell.class, RequestPrivateStoreManageSell::read, RequestPrivateStoreManageSell::handle);
		inGame.on(0x31, SetPrivateStoreListSell.class, SetPrivateStoreListSell::read, SetPrivateStoreListSell::handle);
		inGame.on(0x32, AttackRequest.class, AttackRequest::read, AttackRequest::handle);
		inGame.skip(0x33, "RequestTeleportPacket");
		inGame.on(0x34, RequestSocialAction::new);
		inGame.on(0x35, ChangeMoveType.class, ChangeMoveType::read, ChangeMoveType::handle);
		inGame.on(0x36, ChangeWaitType.class, ChangeWaitType::read, ChangeWaitType::handle);
		inGame.on(0x37, RequestSellItem.class, RequestSellItem::read, RequestSellItem::handle);
		inGame.skip(0x38, "RequestMagicSkillList");
		inGame.on(0x39, RequestMagicSkillUse.class, RequestMagicSkillUse::read, RequestMagicSkillUse::handle);
		inGame.on(0x3a, SendAppearing.class, SendAppearing::read, SendAppearing::handle);
		inGame.on(0x3b, () -> Settings.current().options().allowWarehouse() ? L2ClientPacket.of(SendWareHouseDepositList.class, SendWareHouseDepositList::read, SendWareHouseDepositList::handle) : null);
		inGame.on(0x3c, SendWareHouseWithDrawList.class, SendWareHouseWithDrawList::read, SendWareHouseWithDrawList::handle);
		inGame.on(0x3d, RequestShortCutReg::new);
		inGame.on(0x3f, RequestShortCutDel::new);
		inGame.on(0x40, RequestBuyItem.class, RequestBuyItem::read, RequestBuyItem::handle);
		inGame.skip(0x41, "RequestDismissPledge");
		inGame.on(0x42, RequestJoinParty::new);
		inGame.on(0x43, RequestAnswerJoinParty::new);
		inGame.on(0x44, RequestWithDrawalParty::new);
		inGame.on(0x45, RequestOustPartyMember::new);
		inGame.skip(0x46, "RequestDismissParty");
		inGame.on(0x47, CannotMoveAnymore.class, CannotMoveAnymore::read, CannotMoveAnymore::handle);
		inGame.on(0x48, RequestTargetCanceld.class, RequestTargetCanceld::read, RequestTargetCanceld::handle);
		inGame.on(0x49, Say2::new);
		Table inGame4A = inGame.nested(0x4a, Byte.BYTES);
		inGame4A.on(0x00, SuperCmdCharacterInfo::new);
		inGame4A.on(0x01, SuperCmdSummonCmd::new);
		inGame4A.on(0x02, SuperCmdServerStatus::new);
		inGame4A.on(0x03, SendL2ParamSetting::new);
		inGame.on(0x4d, RequestPledgeMemberList::new);
		inGame.skip(0x4f, "RequestMagicList");
		inGame.on(0x50, RequestSkillList::new);
		inGame.on(0x52, MoveWithDelta.class, MoveWithDelta::read, MoveWithDelta::handle);
		inGame.on(0x53, RequestGetOnVehicle.class, RequestGetOnVehicle::read, RequestGetOnVehicle::handle);
		inGame.on(0x54, RequestGetOffVehicle.class, RequestGetOffVehicle::read, RequestGetOffVehicle::handle);
		inGame.on(0x55, AnswerTradeRequest.class, AnswerTradeRequest::read, AnswerTradeRequest::handle);
		inGame.on(0x56, RequestActionUse.class, RequestActionUse::read, RequestActionUse::handle);
		inGame.on(0x57, RequestRestart.class, RequestRestart::read, RequestRestart::handle);
		inGame.on(0x58, RequestSiegeInfo::new);
		inGame.on(0x59, ValidatePosition.class, ValidatePosition::read, ValidatePosition::handle);
		inGame.skip(0x5a, "RequestSEKCustom");
		inGame.skip(0x5b, "StartRotating");
		inGame.skip(0x5c, "FinishRotating");
		inGame.on(0x5e, RequestShowBoard.class, RequestShowBoard::read, RequestShowBoard::handle);
		inGame.on(0x5f, RequestEnchantItem::new);
		inGame.on(0x60, RequestDestroyItem::new);
		inGame.on(0x62, RequestQuestList::new);
		inGame.on(0x63, RequestQuestAbort::new);
		inGame.on(0x65, RequestPledgeInfo::new);
		inGame.on(0x66, RequestPledgeExtendedInfo::new);
		inGame.on(0x67, RequestPledgeCrest::new);
		inGame.on(0x6b, RequestSendFriendMsg::new);
		inGame.on(0x6c, RequestShowMiniMap::new);
		inGame.skip(0x6d, "RequestSendMsnChatLog");
		inGame.on(0x6e, RequestRecordInfo::new);
		inGame.on(0x6f, RequestHennaEquip::new);
		inGame.on(0x70, RequestHennaRemoveList::new);
		inGame.on(0x71, RequestHennaItemRemoveInfo::new);
		inGame.on(0x72, RequestHennaRemove::new);
		inGame.on(0x73, RequestAquireSkillInfo::new);
		inGame.on(0x74, SendBypassBuildCmd.class, SendBypassBuildCmd::read, SendBypassBuildCmd::handle);
		inGame.on(0x75, RequestMoveToLocationInVehicle.class, RequestMoveToLocationInVehicle::read, RequestMoveToLocationInVehicle::handle);
		inGame.on(0x76, CannotMoveAnymoreInVehicle.class, CannotMoveAnymoreInVehicle::read, CannotMoveAnymoreInVehicle::handle);
		inGame.on(0x77, RequestFriendInvite::new);
		inGame.on(0x78, RequestAnswerFriendInvite::new);
		inGame.on(0x79, RequestFriendList::new);
		inGame.on(0x7a, RequestFriendDel::new);
		inGame.on(0x7c, RequestAquireSkill::new);
		inGame.on(0x7d, RequestRestartPoint::new);
		inGame.on(0x7e, RequestGMCommand::new);
		inGame.on(0x7f, RequestPartyMatchConfig::new);
		inGame.on(0x80, RequestPartyMatchList::new);
		inGame.on(0x81, RequestPartyMatchDetail::new);
		inGame.on(0x83, RequestPrivateStoreBuy.class, RequestPrivateStoreBuy::read, RequestPrivateStoreBuy::handle);
		inGame.on(0x85, RequestTutorialLinkHtml.class, RequestTutorialLinkHtml::read, RequestTutorialLinkHtml::handle);
		inGame.on(0x86, RequestTutorialPassCmdToServer.class, RequestTutorialPassCmdToServer::read, RequestTutorialPassCmdToServer::handle);
		inGame.on(0x87, RequestTutorialQuestionMark.class, RequestTutorialQuestionMark::read, RequestTutorialQuestionMark::handle);
		inGame.on(0x88, RequestTutorialClientEvent.class, RequestTutorialClientEvent::read, RequestTutorialClientEvent::handle);
		inGame.on(0x89, RequestPetition::new);
		inGame.on(0x8a, RequestPetitionCancel::new);
		inGame.on(0x8b, RequestGmList::new);
		inGame.on(0x8c, RequestJoinAlly::new);
		inGame.on(0x8d, RequestAnswerJoinAlly::new);
		inGame.on(0x8e, RequestWithdrawAlly::new);
		inGame.on(0x8f, RequestOustAlly::new);
		inGame.on(0x90, RequestDismissAlly::new);
		inGame.on(0x91, RequestSetAllyCrest::new);
		inGame.on(0x92, RequestAllyCrest::new);
		inGame.on(0x93, RequestChangePetName::new);
		inGame.on(0x94, RequestPetUseItem::new);
		inGame.on(0x95, RequestGiveItemToPet::new);
		inGame.on(0x96, RequestPrivateStoreQuitSell.class, RequestPrivateStoreQuitSell::read, RequestPrivateStoreQuitSell::handle);
		inGame.on(0x97, SetPrivateStoreMsgSell.class, SetPrivateStoreMsgSell::read, SetPrivateStoreMsgSell::handle);
		inGame.on(0x98, RequestPetGetItem::new);
		inGame.on(0x99, RequestPrivateStoreManageBuy.class, RequestPrivateStoreManageBuy::read, RequestPrivateStoreManageBuy::handle);
		inGame.on(0x9a, SetPrivateStoreListBuy.class, SetPrivateStoreListBuy::read, SetPrivateStoreListBuy::handle);
		inGame.on(0x9c, RequestPrivateStoreQuitBuy.class, RequestPrivateStoreQuitBuy::read, RequestPrivateStoreQuitBuy::handle);
		inGame.on(0x9d, SetPrivateStoreMsgBuy.class, SetPrivateStoreMsgBuy::read, SetPrivateStoreMsgBuy::handle);
		inGame.on(0x9f, RequestPrivateStoreSell.class, RequestPrivateStoreSell::read, RequestPrivateStoreSell::handle);
		inGame.skip(0xa0, "SendTimeCheckPacket");
		inGame.skip(0xa6, "RequestSkillCoolTime");
		inGame.on(0xa7, RequestPackageSendableItemList.class, RequestPackageSendableItemList::read, RequestPackageSendableItemList::handle);
		inGame.on(0xa8, RequestPackageSend.class, RequestPackageSend::read, RequestPackageSend::handle);
		inGame.on(0xa9, RequestBlock::new);
		inGame.on(0xaa, RequestSiegeInfo::new);
		inGame.on(0xab, RequestSiegeAttackerList::new);
		inGame.on(0xac, RequestSiegeDefenderList::new);
		inGame.on(0xad, RequestJoinSiege::new);
		inGame.on(0xae, RequestConfirmSiegeWaitingList::new);
		inGame.skip(0xaf, "RequestSetCastleSiegeTime");
		inGame.on(0xb0, MultiSellChoose::new);
		inGame.skip(0xb1, "NetPing");
		inGame.on(0xb2, RequestRemainTime::new);
		inGame.on(0xb3, BypassUserCmd.class, BypassUserCmd::read, BypassUserCmd::handle);
		inGame.on(0xb4, SnoopQuit::new);
		inGame.on(0xb5, RequestRecipeBookOpen.class, RequestRecipeBookOpen::read, RequestRecipeBookOpen::handle);
		inGame.on(0xb6, RequestRecipeBookDestroy.class, RequestRecipeBookDestroy::read, RequestRecipeBookDestroy::handle);
		inGame.on(0xb7, RequestRecipeItemMakeInfo.class, RequestRecipeItemMakeInfo::read, RequestRecipeItemMakeInfo::handle);
		inGame.on(0xb8, RequestRecipeItemMakeSelf.class, RequestRecipeItemMakeSelf::read, RequestRecipeItemMakeSelf::handle);
		inGame.skip(0xb9, "RequestRecipeShopManageList");
		inGame.on(0xba, RequestRecipeShopMessageSet.class, RequestRecipeShopMessageSet::read, RequestRecipeShopMessageSet::handle);
		inGame.on(0xbb, RequestRecipeShopListSet.class, RequestRecipeShopListSet::read, RequestRecipeShopListSet::handle);
		inGame.on(0xbc, RequestRecipeShopManageQuit.class, RequestRecipeShopManageQuit::read, RequestRecipeShopManageQuit::handle);
		inGame.skip(0xbd, "RequestRecipeShopManageCancel");
		inGame.on(0xbe, RequestRecipeShopMakeInfo.class, RequestRecipeShopMakeInfo::read, RequestRecipeShopMakeInfo::handle);
		inGame.on(0xbf, RequestRecipeShopMakeItem.class, RequestRecipeShopMakeItem::read, RequestRecipeShopMakeItem::handle);
		inGame.on(0xc0, RequestRecipeShopSellList.class, RequestRecipeShopSellList::read, RequestRecipeShopSellList::handle);
		inGame.on(0xc1, RequestObserverEnd::new);
		inGame.on(0xc2, VoteSociality::new);
		inGame.on(0xc3, RequestHennaDrawList::new);
		inGame.on(0xc4, RequestHennaItemDrawInfo::new);
		inGame.on(0xc5, RequestBuySeed.class, RequestBuySeed::read, RequestBuySeed::handle);
		inGame.on(0xc6, ConfirmDlgAnswer::new);
		inGame.on(0xc7, RequestWearItem::new);
		inGame.on(0xc8, RequestSSQStatus::new);
		inGame.skip(0xc9, "PetitionVote");
		inGame.on(0xcb, GameGuardReply::new);
		inGame.on(0xcc, RequestPledgePower::new);
		inGame.on(0xcd, RequestMakeMacro::new);
		inGame.on(0xce, RequestDeleteMacro::new);
		inGame.on(0xcf, RequestBuyProcure::new);
		Table inGameD0 = inGame.nested(0xd0, Short.BYTES);
		inGameD0.on(0x01, RequestManorList.class, RequestManorList::read, RequestManorList::handle);
		inGameD0.on(0x02, RequestProcureCropList.class, RequestProcureCropList::read, RequestProcureCropList::handle);
		inGameD0.on(0x03, RequestSetSeed.class, RequestSetSeed::read, RequestSetSeed::handle);
		inGameD0.on(0x04, RequestSetCrop.class, RequestSetCrop::read, RequestSetCrop::handle);
		inGameD0.on(0x05, RequestWriteHeroWords::new);
		inGameD0.on(0x06, RequestExAskJoinMPCC::new);
		inGameD0.on(0x07, RequestExAcceptJoinMPCC::new);
		inGameD0.on(0x08, RequestExOustFromMPCC::new);
		inGameD0.on(0x09, RequestOustFromPartyRoom::new);
		inGameD0.on(0x0a, RequestDismissPartyRoom::new);
		inGameD0.on(0x0b, RequestWithdrawPartyRoom::new);
		inGameD0.on(0x0c, RequestChangePartyLeader::new);
		inGameD0.on(0x0d, RequestAutoSoulShot.class, RequestAutoSoulShot::read, RequestAutoSoulShot::handle);
		inGameD0.on(0x0e, RequestExEnchantSkillInfo::new);
		inGameD0.on(0x0f, RequestExEnchantSkill::new);
		inGameD0.on(0x10, RequestExPledgeCrestLarge::new);
		inGameD0.on(0x11, RequestExSetPledgeCrestLarge::new);
		inGameD0.on(0x12, RequestPledgeSetAcademyMaster::new);
		inGameD0.on(0x13, RequestPledgePowerGradeList::new);
		inGameD0.on(0x14, RequestPledgeMemberPowerInfo::new);
		inGameD0.on(0x15, RequestPledgeSetMemberPowerGrade::new);
		inGameD0.on(0x16, RequestPledgeMemberInfo::new);
		inGameD0.on(0x17, RequestPledgeWarList::new);
		inGameD0.on(0x18, RequestExFishRanking::new);
		inGameD0.on(0x19, RequestPCCafeCouponUse::new);
		inGameD0.on(0x1b, RequestDuelStart::new);
		inGameD0.on(0x1c, RequestDuelAnswerStart::new);
		inGameD0.skip(0x1d, "RequestExSetTutorial");
		inGameD0.on(0x1e, RequestExRqItemLink::new);
		inGameD0.skip(0x1f, "CanNotMoveAnymoreAirShip");
		inGameD0.on(0x20, MoveToLocationInAirShip.class, MoveToLocationInAirShip::read, MoveToLocationInAirShip::handle);
		inGameD0.on(0x21, RequestKeyMapping::new);
		inGameD0.skip(0x22, "RequestSaveKeyMapping");
		inGameD0.on(0x23, RequestExRemoveItemAttribute::new);
		inGameD0.on(0x24, RequestSaveInventoryOrder::new);
		inGameD0.on(0x25, RequestExitPartyMatchingWaitingRoom::new);
		inGameD0.on(0x26, RequestConfirmTargetItem::new);
		inGameD0.on(0x27, RequestConfirmRefinerItem::new);
		inGameD0.on(0x28, RequestConfirmGemStone::new);
		inGameD0.on(0x29, RequestOlympiadObserverEnd::new);
		inGameD0.on(0x2a, RequestCursedWeaponList::new);
		inGameD0.on(0x2b, RequestCursedWeaponLocation::new);
		inGameD0.on(0x2c, RequestPledgeReorganizeMember::new);
		inGameD0.on(0x2d, RequestExMPCCShowPartyMembersInfo::new);
		inGameD0.on(0x2e, RequestOlympiadMatchList::new);
		inGameD0.on(0x2f, RequestAskJoinPartyRoom::new);
		inGameD0.on(0x30, AnswerJoinPartyRoom::new);
		inGameD0.on(0x31, RequestListPartyMatchingWaitingRoom::new);
		inGameD0.on(0x32, RequestExEnchantSkillSafe::new);
		inGameD0.on(0x33, RequestExEnchantSkillUntrain::new);
		inGameD0.on(0x34, RequestExEnchantSkillRouteChange::new);
		inGameD0.on(0x35, RequestExEnchantItemAttribute::new);
		inGameD0.on(0x36, ExGetOnAirShip.class, ExGetOnAirShip::read, ExGetOnAirShip::handle);
		inGameD0.skip(0x38, "MoveToLocationAirShip");
		inGameD0.on(0x39, RequestBidItemAuction::new);
		inGameD0.on(0x3a, RequestInfoItemAuction::new);
		inGameD0.on(0x3b, RequestExChangeName::new);
		inGameD0.on(0x3c, RequestAllCastleInfo::new);
		inGameD0.on(0x3d, RequestAllFortressInfo::new);
		inGameD0.on(0x3e, RequestAllAgitInfo::new);
		inGameD0.on(0x3f, RequestFortressSiegeInfo::new);
		inGameD0.on(0x40, RequestGetBossRecord::new);
		inGameD0.on(0x41, RequestRefine::new);
		inGameD0.on(0x42, RequestConfirmCancelItem::new);
		inGameD0.on(0x43, RequestRefineCancel::new);
		inGameD0.on(0x44, RequestExMagicSkillUseGround.class, RequestExMagicSkillUseGround::read, RequestExMagicSkillUseGround::handle);
		inGameD0.on(0x45, RequestDuelSurrender::new);
		inGameD0.on(0x46, RequestExEnchantSkillInfoDetail::new);
		inGameD0.on(0x48, RequestFortressMapInfo::new);
		inGameD0.on(0x49, RequestPVPMatchRecord::new);
		inGameD0.on(0x4a, SetPrivateStoreWholeMsg.class, SetPrivateStoreWholeMsg::read, SetPrivateStoreWholeMsg::handle);
		inGameD0.on(0x4b, RequestDispel.class, RequestDispel::read, RequestDispel::handle);
		inGameD0.on(0x4c, RequestExTryToPutEnchantTargetItem::new);
		inGameD0.on(0x4d, RequestExTryToPutEnchantSupportItem::new);
		inGameD0.on(0x4e, RequestExCancelEnchantItem::new);
		inGameD0.on(0x4f, RequestChangeNicknameColor::new);
		inGameD0.on(0x50, RequestResetNickname::new);
		Table inGameD051 = inGameD0.nested(0x51, Integer.BYTES);
		inGameD051.on(0x00, RequestBookMarkSlotInfo::new);
		inGameD051.on(0x01, RequestSaveBookMarkSlot::new);
		inGameD051.on(0x02, RequestModifyBookMarkSlot::new);
		inGameD051.on(0x03, RequestDeleteBookMarkSlot::new);
		inGameD051.on(0x04, RequestTeleportBookMark::new);
		inGameD051.skip(0x05, "RequestChangeBookMarkSlot");
		inGameD0.on(0x52, RequestWithDrawPremiumItem::new);
		inGameD0.on(0x53, RequestJump.class, RequestJump::read, RequestJump::handle);
		inGameD0.on(0x54, RequestStartShowCrataeCubeRank::new);
		inGameD0.on(0x55, RequestStopShowCrataeCubeRank::new);
		inGameD0.on(0x56, NotifyStartMiniGame::new);
		inGameD0.on(0x57, RequestJoinDominionWar::new);
		inGameD0.on(0x58, RequestDominionInfo::new);
		inGameD0.on(0x59, RequestExCleftEnter::new);
		Table inGameD05A = inGameD0.nested(0x5a, Integer.BYTES);
		inGameD05A.on(0x00, RequestExCubeGameChangeTeam::new);
		inGameD0.on(0x5b, EndScenePlayer::new);
		inGameD0.on(0x5c, RequestExBlockGameVote::new);
		inGameD0.on(0x63, RequestSeedPhase::new);
		inGameD0.on(0x65, BrGamePoint::new);
		inGameD0.on(0x66, BrProductList::new);
		inGameD0.on(0x67, BrProductInfo::new);
		inGameD0.on(0x68, BrBuyProduct::new);
		
		return new ClientPacketTable(Map.of(GameClientState.CONNECTED, connected, GameClientState.AUTHED, authed,
				GameClientState.IN_GAME, inGame));
	}
}
