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
		authedD05A.on(0x00, RequestExCubeGameChangeTeam.class, RequestExCubeGameChangeTeam::read, RequestExCubeGameChangeTeam::handle);
		authed.skip(0x59, "ValidatePosition");

		// IN_GAME
		Table inGame = new Table();
		inGame.skip(0x12, "CharacterSelected");
		inGame.on(0x00, Logout.class, Logout::read, Logout::handle);
		inGame.on(0x01, AttackRequest.class, AttackRequest::read, AttackRequest::handle);
		inGame.on(0x03, RequestStartPledgeWar.class, RequestStartPledgeWar::read, RequestStartPledgeWar::handle);
		inGame.on(0x04, RequestReplyStartPledgeWar.class, RequestReplyStartPledgeWar::read, RequestReplyStartPledgeWar::handle);
		inGame.on(0x05, RequestStopPledgeWar.class, RequestStopPledgeWar::read, RequestStopPledgeWar::handle);
		inGame.on(0x06, RequestReplyStopPledgeWar.class, RequestReplyStopPledgeWar::read, RequestReplyStopPledgeWar::handle);
		inGame.on(0x07, RequestSurrenderPledgeWar.class, RequestSurrenderPledgeWar::read, RequestSurrenderPledgeWar::handle);
		inGame.on(0x08, RequestReplySurrenderPledgeWar.class, RequestReplySurrenderPledgeWar::read, RequestReplySurrenderPledgeWar::handle);
		inGame.on(0x09, RequestSetPledgeCrest.class, RequestSetPledgeCrest::read, RequestSetPledgeCrest::handle);
		inGame.on(0x0b, RequestGiveNickName.class, RequestGiveNickName::read, RequestGiveNickName::handle);
		inGame.on(0x0f, MoveBackwardToLocation.class, MoveBackwardToLocation::read, MoveBackwardToLocation::handle);
		inGame.skip(0x10, "Say");
		inGame.on(0x11, EnterWorld.class, EnterWorld::read, EnterWorld::handle);
		inGame.on(0x14, RequestItemList.class, RequestItemList::read, RequestItemList::handle);
		inGame.skip(0x15, "RequestEquipItem");
		inGame.on(0x16, RequestUnEquipItem.class, RequestUnEquipItem::read, RequestUnEquipItem::handle);
		inGame.on(0x17, RequestDropItem.class, RequestDropItem::read, RequestDropItem::handle);
		inGame.on(0x19, UseItem.class, UseItem::read, UseItem::handle);
		inGame.on(0x1a, TradeRequest.class, TradeRequest::read, TradeRequest::handle);
		inGame.on(0x1b, AddTradeItem.class, AddTradeItem::read, AddTradeItem::handle);
		inGame.on(0x1c, TradeDone.class, TradeDone::read, TradeDone::handle);
		inGame.on(0x1f, Action.class, Action::read, Action::handle);
		inGame.on(0x22, RequestLinkHtml.class, RequestLinkHtml::read, RequestLinkHtml::handle);
		inGame.on(0x23, RequestBypassToServer.class, RequestBypassToServer::read, RequestBypassToServer::handle);
		inGame.on(0x24, RequestBBSwrite.class, RequestBBSwrite::read, RequestBBSwrite::handle);
		inGame.skip(0x25, "RequestCreatePledge");
		inGame.on(0x26, RequestJoinPledge.class, RequestJoinPledge::read, RequestJoinPledge::handle);
		inGame.on(0x27, RequestAnswerJoinPledge.class, RequestAnswerJoinPledge::read, RequestAnswerJoinPledge::handle);
		inGame.on(0x28, RequestWithdrawalPledge.class, RequestWithdrawalPledge::read, RequestWithdrawalPledge::handle);
		inGame.on(0x29, RequestOustPledgeMember.class, RequestOustPledgeMember::read, RequestOustPledgeMember::handle);
		inGame.on(0x2c, RequestGetItemFromPet.class, RequestGetItemFromPet::read, RequestGetItemFromPet::handle);
		inGame.on(0x2e, RequestAllyInfo.class, RequestAllyInfo::read, RequestAllyInfo::handle);
		inGame.on(0x2f, RequestCrystallizeItem.class, RequestCrystallizeItem::read, RequestCrystallizeItem::handle);
		inGame.on(0x30, RequestPrivateStoreManageSell.class, RequestPrivateStoreManageSell::read, RequestPrivateStoreManageSell::handle);
		inGame.on(0x31, SetPrivateStoreListSell.class, SetPrivateStoreListSell::read, SetPrivateStoreListSell::handle);
		inGame.on(0x32, AttackRequest.class, AttackRequest::read, AttackRequest::handle);
		inGame.skip(0x33, "RequestTeleportPacket");
		inGame.on(0x34, RequestSocialAction.class, RequestSocialAction::read, RequestSocialAction::handle);
		inGame.on(0x35, ChangeMoveType.class, ChangeMoveType::read, ChangeMoveType::handle);
		inGame.on(0x36, ChangeWaitType.class, ChangeWaitType::read, ChangeWaitType::handle);
		inGame.on(0x37, RequestSellItem.class, RequestSellItem::read, RequestSellItem::handle);
		inGame.skip(0x38, "RequestMagicSkillList");
		inGame.on(0x39, RequestMagicSkillUse.class, RequestMagicSkillUse::read, RequestMagicSkillUse::handle);
		inGame.on(0x3a, SendAppearing.class, SendAppearing::read, SendAppearing::handle);
		inGame.on(0x3b, () -> Settings.current().options().allowWarehouse() ? L2ClientPacket.of(SendWareHouseDepositList.class, SendWareHouseDepositList::read, SendWareHouseDepositList::handle) : null);
		inGame.on(0x3c, SendWareHouseWithDrawList.class, SendWareHouseWithDrawList::read, SendWareHouseWithDrawList::handle);
		inGame.on(0x3d, RequestShortCutReg.class, RequestShortCutReg::read, RequestShortCutReg::handle);
		inGame.on(0x3f, RequestShortCutDel.class, RequestShortCutDel::read, RequestShortCutDel::handle);
		inGame.on(0x40, RequestBuyItem.class, RequestBuyItem::read, RequestBuyItem::handle);
		inGame.skip(0x41, "RequestDismissPledge");
		inGame.on(0x42, RequestJoinParty.class, RequestJoinParty::read, RequestJoinParty::handle);
		inGame.on(0x43, RequestAnswerJoinParty.class, RequestAnswerJoinParty::read, RequestAnswerJoinParty::handle);
		inGame.on(0x44, RequestWithDrawalParty.class, RequestWithDrawalParty::read, RequestWithDrawalParty::handle);
		inGame.on(0x45, RequestOustPartyMember.class, RequestOustPartyMember::read, RequestOustPartyMember::handle);
		inGame.skip(0x46, "RequestDismissParty");
		inGame.on(0x47, CannotMoveAnymore.class, CannotMoveAnymore::read, CannotMoveAnymore::handle);
		inGame.on(0x48, RequestTargetCanceld.class, RequestTargetCanceld::read, RequestTargetCanceld::handle);
		inGame.on(0x49, Say2.class, Say2::read, Say2::handle);
		Table inGame4A = inGame.nested(0x4a, Byte.BYTES);
		inGame4A.on(0x00, SuperCmdCharacterInfo.class, SuperCmdCharacterInfo::read, SuperCmdCharacterInfo::handle);
		inGame4A.on(0x01, SuperCmdSummonCmd.class, SuperCmdSummonCmd::read, SuperCmdSummonCmd::handle);
		inGame4A.on(0x02, SuperCmdServerStatus.class, SuperCmdServerStatus::read, SuperCmdServerStatus::handle);
		inGame4A.on(0x03, SendL2ParamSetting.class, SendL2ParamSetting::read, SendL2ParamSetting::handle);
		inGame.on(0x4d, RequestPledgeMemberList.class, RequestPledgeMemberList::read, RequestPledgeMemberList::handle);
		inGame.skip(0x4f, "RequestMagicList");
		inGame.on(0x50, RequestSkillList.class, RequestSkillList::read, RequestSkillList::handle);
		inGame.on(0x52, MoveWithDelta.class, MoveWithDelta::read, MoveWithDelta::handle);
		inGame.on(0x53, RequestGetOnVehicle.class, RequestGetOnVehicle::read, RequestGetOnVehicle::handle);
		inGame.on(0x54, RequestGetOffVehicle.class, RequestGetOffVehicle::read, RequestGetOffVehicle::handle);
		inGame.on(0x55, AnswerTradeRequest.class, AnswerTradeRequest::read, AnswerTradeRequest::handle);
		inGame.on(0x56, RequestActionUse.class, RequestActionUse::read, RequestActionUse::handle);
		inGame.on(0x57, RequestRestart.class, RequestRestart::read, RequestRestart::handle);
		inGame.on(0x58, RequestSiegeInfo.class, RequestSiegeInfo::read, RequestSiegeInfo::handle);
		inGame.on(0x59, ValidatePosition.class, ValidatePosition::read, ValidatePosition::handle);
		inGame.skip(0x5a, "RequestSEKCustom");
		inGame.skip(0x5b, "StartRotating");
		inGame.skip(0x5c, "FinishRotating");
		inGame.on(0x5e, RequestShowBoard.class, RequestShowBoard::read, RequestShowBoard::handle);
		inGame.on(0x5f, RequestEnchantItem.class, RequestEnchantItem::read, RequestEnchantItem::handle);
		inGame.on(0x60, RequestDestroyItem.class, RequestDestroyItem::read, RequestDestroyItem::handle);
		inGame.on(0x62, RequestQuestList.class, RequestQuestList::read, RequestQuestList::handle);
		inGame.on(0x63, RequestQuestAbort.class, RequestQuestAbort::read, RequestQuestAbort::handle);
		inGame.on(0x65, RequestPledgeInfo.class, RequestPledgeInfo::read, RequestPledgeInfo::handle);
		inGame.on(0x66, RequestPledgeExtendedInfo.class, RequestPledgeExtendedInfo::read, RequestPledgeExtendedInfo::handle);
		inGame.on(0x67, RequestPledgeCrest.class, RequestPledgeCrest::read, RequestPledgeCrest::handle);
		inGame.on(0x6b, RequestSendFriendMsg.class, RequestSendFriendMsg::read, RequestSendFriendMsg::handle);
		inGame.on(0x6c, RequestShowMiniMap.class, RequestShowMiniMap::read, RequestShowMiniMap::handle);
		inGame.skip(0x6d, "RequestSendMsnChatLog");
		inGame.on(0x6e, RequestRecordInfo.class, RequestRecordInfo::read, RequestRecordInfo::handle);
		inGame.on(0x6f, RequestHennaEquip.class, RequestHennaEquip::read, RequestHennaEquip::handle);
		inGame.on(0x70, RequestHennaRemoveList.class, RequestHennaRemoveList::read, RequestHennaRemoveList::handle);
		inGame.on(0x71, RequestHennaItemRemoveInfo.class, RequestHennaItemRemoveInfo::read, RequestHennaItemRemoveInfo::handle);
		inGame.on(0x72, RequestHennaRemove.class, RequestHennaRemove::read, RequestHennaRemove::handle);
		inGame.on(0x73, RequestAquireSkillInfo.class, RequestAquireSkillInfo::read, RequestAquireSkillInfo::handle);
		inGame.on(0x74, SendBypassBuildCmd.class, SendBypassBuildCmd::read, SendBypassBuildCmd::handle);
		inGame.on(0x75, RequestMoveToLocationInVehicle.class, RequestMoveToLocationInVehicle::read, RequestMoveToLocationInVehicle::handle);
		inGame.on(0x76, CannotMoveAnymoreInVehicle.class, CannotMoveAnymoreInVehicle::read, CannotMoveAnymoreInVehicle::handle);
		inGame.on(0x77, RequestFriendInvite.class, RequestFriendInvite::read, RequestFriendInvite::handle);
		inGame.on(0x78, RequestAnswerFriendInvite.class, RequestAnswerFriendInvite::read, RequestAnswerFriendInvite::handle);
		inGame.on(0x79, RequestFriendList.class, RequestFriendList::read, RequestFriendList::handle);
		inGame.on(0x7a, RequestFriendDel.class, RequestFriendDel::read, RequestFriendDel::handle);
		inGame.on(0x7c, RequestAquireSkill.class, RequestAquireSkill::read, RequestAquireSkill::handle);
		inGame.on(0x7d, RequestRestartPoint.class, RequestRestartPoint::read, RequestRestartPoint::handle);
		inGame.on(0x7e, RequestGMCommand.class, RequestGMCommand::read, RequestGMCommand::handle);
		inGame.on(0x7f, RequestPartyMatchConfig.class, RequestPartyMatchConfig::read, RequestPartyMatchConfig::handle);
		inGame.on(0x80, RequestPartyMatchList.class, RequestPartyMatchList::read, RequestPartyMatchList::handle);
		inGame.on(0x81, RequestPartyMatchDetail.class, RequestPartyMatchDetail::read, RequestPartyMatchDetail::handle);
		inGame.on(0x83, RequestPrivateStoreBuy.class, RequestPrivateStoreBuy::read, RequestPrivateStoreBuy::handle);
		inGame.on(0x85, RequestTutorialLinkHtml.class, RequestTutorialLinkHtml::read, RequestTutorialLinkHtml::handle);
		inGame.on(0x86, RequestTutorialPassCmdToServer.class, RequestTutorialPassCmdToServer::read, RequestTutorialPassCmdToServer::handle);
		inGame.on(0x87, RequestTutorialQuestionMark.class, RequestTutorialQuestionMark::read, RequestTutorialQuestionMark::handle);
		inGame.on(0x88, RequestTutorialClientEvent.class, RequestTutorialClientEvent::read, RequestTutorialClientEvent::handle);
		inGame.on(0x89, RequestPetition.class, RequestPetition::read, RequestPetition::handle);
		inGame.on(0x8a, RequestPetitionCancel.class, RequestPetitionCancel::read, RequestPetitionCancel::handle);
		inGame.on(0x8b, RequestGmList.class, RequestGmList::read, RequestGmList::handle);
		inGame.on(0x8c, RequestJoinAlly.class, RequestJoinAlly::read, RequestJoinAlly::handle);
		inGame.on(0x8d, RequestAnswerJoinAlly.class, RequestAnswerJoinAlly::read, RequestAnswerJoinAlly::handle);
		inGame.on(0x8e, RequestWithdrawAlly.class, RequestWithdrawAlly::read, RequestWithdrawAlly::handle);
		inGame.on(0x8f, RequestOustAlly.class, RequestOustAlly::read, RequestOustAlly::handle);
		inGame.on(0x90, RequestDismissAlly.class, RequestDismissAlly::read, RequestDismissAlly::handle);
		inGame.on(0x91, RequestSetAllyCrest.class, RequestSetAllyCrest::read, RequestSetAllyCrest::handle);
		inGame.on(0x92, RequestAllyCrest.class, RequestAllyCrest::read, RequestAllyCrest::handle);
		inGame.on(0x93, RequestChangePetName.class, RequestChangePetName::read, RequestChangePetName::handle);
		inGame.on(0x94, RequestPetUseItem.class, RequestPetUseItem::read, RequestPetUseItem::handle);
		inGame.on(0x95, RequestGiveItemToPet.class, RequestGiveItemToPet::read, RequestGiveItemToPet::handle);
		inGame.on(0x96, RequestPrivateStoreQuitSell.class, RequestPrivateStoreQuitSell::read, RequestPrivateStoreQuitSell::handle);
		inGame.on(0x97, SetPrivateStoreMsgSell.class, SetPrivateStoreMsgSell::read, SetPrivateStoreMsgSell::handle);
		inGame.on(0x98, RequestPetGetItem.class, RequestPetGetItem::read, RequestPetGetItem::handle);
		inGame.on(0x99, RequestPrivateStoreManageBuy.class, RequestPrivateStoreManageBuy::read, RequestPrivateStoreManageBuy::handle);
		inGame.on(0x9a, SetPrivateStoreListBuy.class, SetPrivateStoreListBuy::read, SetPrivateStoreListBuy::handle);
		inGame.on(0x9c, RequestPrivateStoreQuitBuy.class, RequestPrivateStoreQuitBuy::read, RequestPrivateStoreQuitBuy::handle);
		inGame.on(0x9d, SetPrivateStoreMsgBuy.class, SetPrivateStoreMsgBuy::read, SetPrivateStoreMsgBuy::handle);
		inGame.on(0x9f, RequestPrivateStoreSell.class, RequestPrivateStoreSell::read, RequestPrivateStoreSell::handle);
		inGame.skip(0xa0, "SendTimeCheckPacket");
		inGame.skip(0xa6, "RequestSkillCoolTime");
		inGame.on(0xa7, RequestPackageSendableItemList.class, RequestPackageSendableItemList::read, RequestPackageSendableItemList::handle);
		inGame.on(0xa8, RequestPackageSend.class, RequestPackageSend::read, RequestPackageSend::handle);
		inGame.on(0xa9, RequestBlock.class, RequestBlock::read, RequestBlock::handle);
		inGame.on(0xaa, RequestSiegeInfo.class, RequestSiegeInfo::read, RequestSiegeInfo::handle);
		inGame.on(0xab, RequestSiegeAttackerList.class, RequestSiegeAttackerList::read, RequestSiegeAttackerList::handle);
		inGame.on(0xac, RequestSiegeDefenderList.class, RequestSiegeDefenderList::read, RequestSiegeDefenderList::handle);
		inGame.on(0xad, RequestJoinSiege.class, RequestJoinSiege::read, RequestJoinSiege::handle);
		inGame.on(0xae, RequestConfirmSiegeWaitingList.class, RequestConfirmSiegeWaitingList::read, RequestConfirmSiegeWaitingList::handle);
		inGame.skip(0xaf, "RequestSetCastleSiegeTime");
		inGame.on(0xb0, MultiSellChoose.class, MultiSellChoose::read, MultiSellChoose::handle);
		inGame.skip(0xb1, "NetPing");
		inGame.on(0xb2, RequestRemainTime.class, RequestRemainTime::read, RequestRemainTime::handle);
		inGame.on(0xb3, BypassUserCmd.class, BypassUserCmd::read, BypassUserCmd::handle);
		inGame.on(0xb4, SnoopQuit.class, SnoopQuit::read, SnoopQuit::handle);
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
		inGame.on(0xc1, RequestObserverEnd.class, RequestObserverEnd::read, RequestObserverEnd::handle);
		inGame.on(0xc2, VoteSociality.class, VoteSociality::read, VoteSociality::handle);
		inGame.on(0xc3, RequestHennaDrawList.class, RequestHennaDrawList::read, RequestHennaDrawList::handle);
		inGame.on(0xc4, RequestHennaItemDrawInfo.class, RequestHennaItemDrawInfo::read, RequestHennaItemDrawInfo::handle);
		inGame.on(0xc5, RequestBuySeed.class, RequestBuySeed::read, RequestBuySeed::handle);
		inGame.on(0xc6, ConfirmDlgAnswer.class, ConfirmDlgAnswer::read, ConfirmDlgAnswer::handle);
		inGame.on(0xc7, RequestTryOn.class, RequestTryOn::read, RequestTryOn::handle);
		inGame.on(0xc8, RequestSSQStatus.class, RequestSSQStatus::read, RequestSSQStatus::handle);
		inGame.skip(0xc9, "PetitionVote");
		inGame.on(0xcb, GameGuardReply.class, GameGuardReply::read, GameGuardReply::handle);
		inGame.on(0xcc, RequestPledgePower.class, RequestPledgePower::read, RequestPledgePower::handle);
		inGame.on(0xcd, RequestMakeMacro.class, RequestMakeMacro::read, RequestMakeMacro::handle);
		inGame.on(0xce, RequestDeleteMacro.class, RequestDeleteMacro::read, RequestDeleteMacro::handle);
		inGame.on(0xcf, RequestBuyProcure.class, RequestBuyProcure::read, RequestBuyProcure::handle);
		Table inGameD0 = inGame.nested(0xd0, Short.BYTES);
		inGameD0.on(0x01, RequestManorList.class, RequestManorList::read, RequestManorList::handle);
		inGameD0.on(0x02, RequestProcureCropList.class, RequestProcureCropList::read, RequestProcureCropList::handle);
		inGameD0.on(0x03, RequestSetSeed.class, RequestSetSeed::read, RequestSetSeed::handle);
		inGameD0.on(0x04, RequestSetCrop.class, RequestSetCrop::read, RequestSetCrop::handle);
		inGameD0.on(0x05, RequestWriteHeroWords.class, RequestWriteHeroWords::read, RequestWriteHeroWords::handle);
		inGameD0.on(0x06, RequestExAskJoinMPCC.class, RequestExAskJoinMPCC::read, RequestExAskJoinMPCC::handle);
		inGameD0.on(0x07, RequestExAcceptJoinMPCC.class, RequestExAcceptJoinMPCC::read, RequestExAcceptJoinMPCC::handle);
		inGameD0.on(0x08, RequestExOustFromMPCC.class, RequestExOustFromMPCC::read, RequestExOustFromMPCC::handle);
		inGameD0.on(0x09, RequestOustFromPartyRoom.class, RequestOustFromPartyRoom::read, RequestOustFromPartyRoom::handle);
		inGameD0.on(0x0a, RequestDismissPartyRoom.class, RequestDismissPartyRoom::read, RequestDismissPartyRoom::handle);
		inGameD0.on(0x0b, RequestWithdrawPartyRoom.class, RequestWithdrawPartyRoom::read, RequestWithdrawPartyRoom::handle);
		inGameD0.on(0x0c, RequestChangePartyLeader.class, RequestChangePartyLeader::read, RequestChangePartyLeader::handle);
		inGameD0.on(0x0d, RequestAutoSoulShot.class, RequestAutoSoulShot::read, RequestAutoSoulShot::handle);
		inGameD0.on(0x0e, RequestExEnchantSkillInfo.class, RequestExEnchantSkillInfo::read, RequestExEnchantSkillInfo::handle);
		inGameD0.on(0x0f, RequestExEnchantSkill.class, RequestExEnchantSkill::read, RequestExEnchantSkill::handle);
		inGameD0.on(0x10, RequestExPledgeCrestLarge.class, RequestExPledgeCrestLarge::read, RequestExPledgeCrestLarge::handle);
		inGameD0.on(0x11, RequestExSetPledgeCrestLarge.class, RequestExSetPledgeCrestLarge::read, RequestExSetPledgeCrestLarge::handle);
		inGameD0.on(0x12, RequestPledgeSetAcademyMaster.class, RequestPledgeSetAcademyMaster::read, RequestPledgeSetAcademyMaster::handle);
		inGameD0.on(0x13, RequestPledgePowerGradeList.class, RequestPledgePowerGradeList::read, RequestPledgePowerGradeList::handle);
		inGameD0.on(0x14, RequestPledgeMemberPowerInfo.class, RequestPledgeMemberPowerInfo::read, RequestPledgeMemberPowerInfo::handle);
		inGameD0.on(0x15, RequestPledgeSetMemberPowerGrade.class, RequestPledgeSetMemberPowerGrade::read, RequestPledgeSetMemberPowerGrade::handle);
		inGameD0.on(0x16, RequestPledgeMemberInfo.class, RequestPledgeMemberInfo::read, RequestPledgeMemberInfo::handle);
		inGameD0.on(0x17, RequestPledgeWarList.class, RequestPledgeWarList::read, RequestPledgeWarList::handle);
		inGameD0.on(0x18, RequestExFishRanking.class, RequestExFishRanking::read, RequestExFishRanking::handle);
		inGameD0.on(0x19, RequestPCCafeCouponUse.class, RequestPCCafeCouponUse::read, RequestPCCafeCouponUse::handle);
		inGameD0.on(0x1b, RequestDuelStart.class, RequestDuelStart::read, RequestDuelStart::handle);
		inGameD0.on(0x1c, RequestDuelAnswerStart.class, RequestDuelAnswerStart::read, RequestDuelAnswerStart::handle);
		inGameD0.skip(0x1d, "RequestExSetTutorial");
		inGameD0.on(0x1e, RequestExRqItemLink.class, RequestExRqItemLink::read, RequestExRqItemLink::handle);
		inGameD0.skip(0x1f, "CanNotMoveAnymoreAirShip");
		inGameD0.on(0x20, MoveToLocationInAirShip.class, MoveToLocationInAirShip::read, MoveToLocationInAirShip::handle);
		inGameD0.on(0x21, RequestKeyMapping.class, RequestKeyMapping::read, RequestKeyMapping::handle);
		inGameD0.skip(0x22, "RequestSaveKeyMapping");
		inGameD0.on(0x23, RequestExRemoveItemAttribute.class, RequestExRemoveItemAttribute::read, RequestExRemoveItemAttribute::handle);
		inGameD0.on(0x24, RequestSaveInventoryOrder.class, RequestSaveInventoryOrder::read, RequestSaveInventoryOrder::handle);
		inGameD0.on(0x25, RequestExitPartyMatchingWaitingRoom.class, RequestExitPartyMatchingWaitingRoom::read, RequestExitPartyMatchingWaitingRoom::handle);
		inGameD0.on(0x26, RequestConfirmTargetItem.class, RequestConfirmTargetItem::read, RequestConfirmTargetItem::handle);
		inGameD0.on(0x27, RequestConfirmRefinerItem.class, RequestConfirmRefinerItem::read, RequestConfirmRefinerItem::handle);
		inGameD0.on(0x28, RequestConfirmGemStone.class, RequestConfirmGemStone::read, RequestConfirmGemStone::handle);
		inGameD0.on(0x29, RequestOlympiadObserverEnd.class, RequestOlympiadObserverEnd::read, RequestOlympiadObserverEnd::handle);
		inGameD0.on(0x2a, RequestCursedWeaponList.class, RequestCursedWeaponList::read, RequestCursedWeaponList::handle);
		inGameD0.on(0x2b, RequestCursedWeaponLocation.class, RequestCursedWeaponLocation::read, RequestCursedWeaponLocation::handle);
		inGameD0.on(0x2c, RequestPledgeReorganizeMember.class, RequestPledgeReorganizeMember::read, RequestPledgeReorganizeMember::handle);
		inGameD0.on(0x2d, RequestExMPCCShowPartyMembersInfo.class, RequestExMPCCShowPartyMembersInfo::read, RequestExMPCCShowPartyMembersInfo::handle);
		inGameD0.on(0x2e, RequestOlympiadMatchList.class, RequestOlympiadMatchList::read, RequestOlympiadMatchList::handle);
		inGameD0.on(0x2f, RequestAskJoinPartyRoom.class, RequestAskJoinPartyRoom::read, RequestAskJoinPartyRoom::handle);
		inGameD0.on(0x30, AnswerJoinPartyRoom.class, AnswerJoinPartyRoom::read, AnswerJoinPartyRoom::handle);
		inGameD0.on(0x31, RequestListPartyMatchingWaitingRoom.class, RequestListPartyMatchingWaitingRoom::read, RequestListPartyMatchingWaitingRoom::handle);
		inGameD0.on(0x32, RequestExEnchantSkillSafe.class, RequestExEnchantSkillSafe::read, RequestExEnchantSkillSafe::handle);
		inGameD0.on(0x33, RequestExEnchantSkillUntrain.class, RequestExEnchantSkillUntrain::read, RequestExEnchantSkillUntrain::handle);
		inGameD0.on(0x34, RequestExEnchantSkillRouteChange.class, RequestExEnchantSkillRouteChange::read, RequestExEnchantSkillRouteChange::handle);
		inGameD0.on(0x35, RequestExEnchantItemAttribute.class, RequestExEnchantItemAttribute::read, RequestExEnchantItemAttribute::handle);
		inGameD0.on(0x36, ExGetOnAirShip.class, ExGetOnAirShip::read, ExGetOnAirShip::handle);
		inGameD0.skip(0x38, "MoveToLocationAirShip");
		inGameD0.on(0x39, RequestBidItemAuction.class, RequestBidItemAuction::read, RequestBidItemAuction::handle);
		inGameD0.on(0x3a, RequestInfoItemAuction.class, RequestInfoItemAuction::read, RequestInfoItemAuction::handle);
		inGameD0.on(0x3b, RequestExChangeName.class, RequestExChangeName::read, RequestExChangeName::handle);
		inGameD0.on(0x3c, RequestAllCastleInfo.class, RequestAllCastleInfo::read, RequestAllCastleInfo::handle);
		inGameD0.on(0x3d, RequestAllFortressInfo.class, RequestAllFortressInfo::read, RequestAllFortressInfo::handle);
		inGameD0.on(0x3e, RequestAllAgitInfo.class, RequestAllAgitInfo::read, RequestAllAgitInfo::handle);
		inGameD0.on(0x3f, RequestFortressSiegeInfo.class, RequestFortressSiegeInfo::read, RequestFortressSiegeInfo::handle);
		inGameD0.on(0x40, RequestGetBossRecord.class, RequestGetBossRecord::read, RequestGetBossRecord::handle);
		inGameD0.on(0x41, RequestRefine.class, RequestRefine::read, RequestRefine::handle);
		inGameD0.on(0x42, RequestConfirmCancelItem.class, RequestConfirmCancelItem::read, RequestConfirmCancelItem::handle);
		inGameD0.on(0x43, RequestRefineCancel.class, RequestRefineCancel::read, RequestRefineCancel::handle);
		inGameD0.on(0x44, RequestExMagicSkillUseGround.class, RequestExMagicSkillUseGround::read, RequestExMagicSkillUseGround::handle);
		inGameD0.on(0x45, RequestDuelSurrender.class, RequestDuelSurrender::read, RequestDuelSurrender::handle);
		inGameD0.on(0x46, RequestExEnchantSkillInfoDetail.class, RequestExEnchantSkillInfoDetail::read, RequestExEnchantSkillInfoDetail::handle);
		inGameD0.on(0x48, RequestFortressMapInfo.class, RequestFortressMapInfo::read, RequestFortressMapInfo::handle);
		inGameD0.on(0x49, RequestPVPMatchRecord.class, RequestPVPMatchRecord::read, RequestPVPMatchRecord::handle);
		inGameD0.on(0x4a, SetPrivateStoreWholeMsg.class, SetPrivateStoreWholeMsg::read, SetPrivateStoreWholeMsg::handle);
		inGameD0.on(0x4b, RequestDispel.class, RequestDispel::read, RequestDispel::handle);
		inGameD0.on(0x4c, RequestExTryToPutEnchantTargetItem.class, RequestExTryToPutEnchantTargetItem::read, RequestExTryToPutEnchantTargetItem::handle);
		inGameD0.on(0x4d, RequestExTryToPutEnchantSupportItem.class, RequestExTryToPutEnchantSupportItem::read, RequestExTryToPutEnchantSupportItem::handle);
		inGameD0.on(0x4e, RequestExCancelEnchantItem.class, RequestExCancelEnchantItem::read, RequestExCancelEnchantItem::handle);
		inGameD0.on(0x4f, RequestChangeNicknameColor.class, RequestChangeNicknameColor::read, RequestChangeNicknameColor::handle);
		inGameD0.on(0x50, RequestResetNickname.class, RequestResetNickname::read, RequestResetNickname::handle);
		Table inGameD051 = inGameD0.nested(0x51, Integer.BYTES);
		inGameD051.on(0x00, RequestBookMarkSlotInfo.class, RequestBookMarkSlotInfo::read, RequestBookMarkSlotInfo::handle);
		inGameD051.on(0x01, RequestSaveBookMarkSlot.class, RequestSaveBookMarkSlot::read, RequestSaveBookMarkSlot::handle);
		inGameD051.on(0x02, RequestModifyBookMarkSlot.class, RequestModifyBookMarkSlot::read, RequestModifyBookMarkSlot::handle);
		inGameD051.on(0x03, RequestDeleteBookMarkSlot.class, RequestDeleteBookMarkSlot::read, RequestDeleteBookMarkSlot::handle);
		inGameD051.on(0x04, RequestTeleportBookMark.class, RequestTeleportBookMark::read, RequestTeleportBookMark::handle);
		inGameD051.skip(0x05, "RequestChangeBookMarkSlot");
		inGameD0.on(0x52, RequestWithDrawPremiumItem.class, RequestWithDrawPremiumItem::read, RequestWithDrawPremiumItem::handle);
		inGameD0.on(0x53, RequestJump.class, RequestJump::read, RequestJump::handle);
		inGameD0.on(0x54, RequestStartShowCrataeCubeRank.class, RequestStartShowCrataeCubeRank::read, RequestStartShowCrataeCubeRank::handle);
		inGameD0.on(0x55, RequestStopShowCrataeCubeRank.class, RequestStopShowCrataeCubeRank::read, RequestStopShowCrataeCubeRank::handle);
		inGameD0.on(0x56, NotifyStartMiniGame.class, NotifyStartMiniGame::read, NotifyStartMiniGame::handle);
		inGameD0.on(0x57, RequestJoinDominionWar.class, RequestJoinDominionWar::read, RequestJoinDominionWar::handle);
		inGameD0.on(0x58, RequestDominionInfo.class, RequestDominionInfo::read, RequestDominionInfo::handle);
		inGameD0.on(0x59, RequestExCleftEnter.class, RequestExCleftEnter::read, RequestExCleftEnter::handle);
		Table inGameD05A = inGameD0.nested(0x5a, Integer.BYTES);
		inGameD05A.on(0x00, RequestExCubeGameChangeTeam.class, RequestExCubeGameChangeTeam::read, RequestExCubeGameChangeTeam::handle);
		inGameD0.on(0x5b, EndScenePlayer.class, EndScenePlayer::read, EndScenePlayer::handle);
		inGameD0.on(0x5c, RequestExBlockGameVote.class, RequestExBlockGameVote::read, RequestExBlockGameVote::handle);
		inGameD0.on(0x63, RequestSeedPhase.class, RequestSeedPhase::read, RequestSeedPhase::handle);
		inGameD0.on(0x65, BrGamePoint.class, BrGamePoint::read, BrGamePoint::handle);
		inGameD0.on(0x66, BrProductList.class, BrProductList::read, BrProductList::handle);
		inGameD0.on(0x67, BrProductInfo.class, BrProductInfo::read, BrProductInfo::handle);
		inGameD0.on(0x68, BrBuyProduct.class, BrBuyProduct::read, BrBuyProduct::handle);
		
		return new ClientPacketTable(Map.of(GameClientState.CONNECTED, connected, GameClientState.AUTHED, authed,
				GameClientState.IN_GAME, inGame));
	}
}
