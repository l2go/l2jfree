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
package com.l2jfree.gameserver.network.packets.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.datatables.GmListTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory;
import com.l2jfree.gameserver.instancemanager.MercTicketManager;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.templates.L2EtcItemType;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.model.restriction.global.GlobalRestrictions;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.network.packets.server.UserInfo;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;
import com.l2jfree.gameserver.util.IllegalPlayerAction;
import com.l2jfree.gameserver.util.Util;

/**
 * This class represents a packet that is sent when a player is dropping an item
 *
 */
public record RequestDropItem(int objectId, long count, int x, int y, int z)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestDropItem read(PacketReader in)
	{
		int objectId = in.readD();
		long count = in.readQ();
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		return new RequestDropItem(objectId, count, x, y, z);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null || activeChar.isDead())
			return;
		
		// Flood protect drop to avoid packet lag, do not add any messages here
		if (!FloodProtector.tryPerformAction(activeChar, Protected.DROPITEM))
			return;
		else if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		else if (Settings.current().gm().disableTransaction().forbids(activeChar.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_DROP_ITEMS);
			return;
		}
		
		L2ItemInstance item = activeChar.checkItemManipulation(objectId, count, "Drop");
		if (failIfItemMissing(session, item))
			return;

		if (count > item.getCount() || count < 1)
		{
			session.actionFailed();
			return;
		}
		else if (!item.isStackable() && count > 1)
		{
			session.actionFailed();
			Util.handleIllegalPlayerAction(activeChar,
					"[RequestDropItem] count > 1 but item is not stackable! ban! oid: " + objectId + " owner: "
							+ activeChar.getName(), IllegalPlayerAction.PUNISH_KICK);
			return;
		}
		else if (!canDrop(session, item)) // TODO: merge to restriction
			return;
		else if (!GlobalRestrictions.canDestroyItem(activeChar, item.getItemId(), item))
		{
			session.actionFailed();
			return;
		}
		
		if (_log.isDebugEnabled())
			_log.debug("requested drop item " + objectId + "(" + item.getCount() + ") at " + x + "/" + y + "/" + z);
		
		if (item.isEquipped())
		{
			L2ItemInstance[] unequiped =
					activeChar.getInventory().unEquipItemInBodySlotAndRecord(item.getItem().getBodyPart());
			InventoryUpdate iu = new InventoryUpdate();
			for (L2ItemInstance element : unequiped)
				iu.addModifiedItem(element);
			session.send(iu);
			
			// must be sent explicitly after IU
			session.send(new UserInfo(activeChar));
			
			activeChar.broadcastUserInfo();
		}
		
		if (MercTicketManager.getInstance().isTicket(item.getItemId()))
		{
			MercTicketManager.getInstance().reqPosition(activeChar, item);
			session.actionFailed();
			return;
		}
		
		L2ItemInstance dropedItem = activeChar.dropItem("Drop", objectId, count, x, y, z, activeChar, false);
		
		session.actionFailed();
		
		if (_log.isDebugEnabled())
			_log.debug("dropping " + objectId + " item(" + count + ") at: " + x + " " + y + " " + z);
		if (dropedItem != null && dropedItem.getItemId() == PlayerInventory.ADENA_ID && dropedItem.getCount() >= 1000000)
		{
			String msg =
					"Character (" + activeChar.getName() + ") has dropped (" + dropedItem.getCount() + ")adena at ("
							+ x + "," + y + "," + z + ")";
			_log.warn(msg);
			GmListTable.broadcastMessageToGMs(msg);
		}
	}
	
	static boolean failIfItemMissing(Session session, final L2ItemInstance item)
	{
		if (item != null)
			return false;

		session.actionFailed();
		return true;
	}

	private final boolean canDrop(Session session, L2ItemInstance item)
	{
		L2Player activeChar = session.player();
		
		if (activeChar.isProcessingTransaction() || activeChar.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.CANNOT_TRADE_DISCARD_DROP_ITEM_WHILE_IN_SHOPMODE);
			return false;
		}
		else if (activeChar.isFishing())
		{
			session.fail(SystemMessageId.CANNOT_DO_WHILE_FISHING_2);
			return false;
		}
		// Cannot discard item that the skill is consuming
		else if (activeChar.isCastingNow() && activeChar.getCurrentSkill() != null
				&& activeChar.getCurrentSkill().getSkill().getItemConsumeId() == item.getItemId())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (activeChar.isFlying())
		{
			session.actionFailed();
			return false;
		}
		else if (activeChar.isCastingSimultaneouslyNow() && activeChar.getLastSimultaneousSkillCast() != null
				&& activeChar.getLastSimultaneousSkillCast().getItemConsumeId() == item.getItemId())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (!activeChar.isInsideRadius(x, y, 150, false) || Math.abs(z - activeChar.getZ()) > 50)
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_DISTANCE_TOO_FAR);
			return false;
		}
		
		else if (item == null)
		{
			_log.warn("Error while droping item for char " + activeChar.getName() + " (validity check).");
			session.actionFailed();
			return false;
		}
		else if (!activeChar.isGM() && !Settings.current().options().allowDiscardItem())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (!(activeChar.isGM() && Settings.current().gm().tradeRestrictedItems()) && !item.isDropable())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (!(activeChar.isGM() && Settings.current().gm().tradeRestrictedItems()) && item.getItemType() == L2EtcItemType.QUEST)
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (!activeChar.isGM() && activeChar.isInvul() && Settings.current().other().playerSpawnProtection() > 0)
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (Settings.current().alt().strictHeroSystem() && item.isHeroItem())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return false;
		}
		else if (L2Item.TYPE2_QUEST == item.getItem().getType2())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_EXCHANGE_ITEM);
			return false;
		}
		
		return true;
	}
}
