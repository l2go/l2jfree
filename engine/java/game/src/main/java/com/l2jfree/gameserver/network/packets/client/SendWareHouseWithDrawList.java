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
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.ClanWarehouse;
import com.l2jfree.gameserver.gameobjects.itemcontainer.Inventory;
import com.l2jfree.gameserver.gameobjects.itemcontainer.ItemContainer;
import com.l2jfree.gameserver.gameobjects.itemcontainer.SlotCount;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.network.packets.server.ItemList;
import com.l2jfree.gameserver.network.packets.server.StatusUpdate;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;

/**
 * This class ...
 *
 * 32  SendWareHouseWithDrawList  cd (dd)
 * WootenGil rox :P
 */
public record SendWareHouseWithDrawList(WarehouseItem[] items)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final int BATCH_LENGTH = 12;
	
	public static SendWareHouseWithDrawList read(PacketReader in)
	{
		WarehouseItem[] items = null;
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new SendWareHouseWithDrawList(items);
		}
		
		items = new WarehouseItem[count];
		for (int i = 0; i < count; i++)
		{
			int objId = in.readD();
			long cnt = in.readQ();
			if (objId < 1 || cnt < 0)
			{
				items = null;
				return new SendWareHouseWithDrawList(items);
			}
			items[i] = new WarehouseItem(objId, cnt);
		}
		return new SendWareHouseWithDrawList(items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		else if (!FloodProtector.tryPerformAction(player, Protected.TRANSACTION))
			return;
		
		if (items == null)
		{
			session.actionFailed();
			return;
		}
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		ItemContainer warehouse = player.getActiveWarehouse();
		if (warehouse == null)
		{
			session.fail(SystemMessageId.TRY_AGAIN_LATER);
			return;
		}
		
		L2Npc manager = player.getLastFolkNPC();
		if ((manager == null || !manager.isWarehouse() || !player.isInsideRadius(manager, L2Npc.INTERACTION_DISTANCE,
				false, false)) && !player.isGM())
		{
			session.fail(SystemMessageId.WAREHOUSE_TOO_FAR);
			return;
		}
		
		if (warehouse instanceof ClanWarehouse && Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		
		// Alt game - Karma punishment
		if (!Settings.current().alt().karmaPlayerCanUseWareHouse() && player.getKarma() > 0)
		{
			session.actionFailed();
			return;
		}
		
		if (Settings.current().alt().membersCanWithdrawFromClanWH())
		{
			if (warehouse instanceof ClanWarehouse && !L2Clan.checkPrivileges(player, L2Clan.CP_CL_VIEW_WAREHOUSE))
			{
				session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
				return;
			}
		}
		else if (warehouse instanceof ClanWarehouse && !player.isClanLeader())
		{
			session.fail(SystemMessageId.ONLY_THE_CLAN_LEADER_IS_ENABLED);
			return;
		}
		
		long weight = 0;
		int slots = 0;
		
		for (WarehouseItem i : items)
		{
			// Calculate needed slots
			L2ItemInstance item = warehouse.getItemByObjectId(i.getObjectId());
			if (item == null || item.getCount() < i.getCount())
			{/*
				Util.handleIllegalPlayerAction(player, "Warning!! Character "
						+ player.getName() + " of account "
						+ player.getAccountName() + " tried to withdraw non-existent item from warehouse.",
						Settings.current().options().defaultPunish());
				*/
				session.fail(SystemMessageId.NO_ITEM_DEPOSITED_IN_WH);
				return;
			}
			
			weight = Inventory.addLoad(weight, item.getItem().getWeight(), i.getCount());
			if (weight < 0)
			{
				session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
				return;
			}
			if (!item.isStackable())
				slots = SlotCount.add(slots, i.getCount());
			else if (player.getInventory().getItemByItemId(item.getItemId()) == null)
				slots++;
		}
		
		// Item Max Limit Check
		if (!player.getInventory().validateCapacity(slots))
		{
			session.fail(SystemMessageId.SLOTS_FULL);
			return;
		}
		
		// Weight limit Check
		if (!player.getInventory().validateWeight(weight))
		{
			session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
			return;
		}
		
		// Proceed to the transfer
		InventoryUpdate playerIU = Settings.current().options().forceInventoryUpdate() ? null : new InventoryUpdate();
		for (WarehouseItem i : items)
		{
			L2ItemInstance oldItem = warehouse.getItemByObjectId(i.getObjectId());
			if (oldItem == null || oldItem.getCount() < i.getCount())
			{
				session.fail(SystemMessageId.NO_ITEM_DEPOSITED_IN_WH);
				_log.warn("Error withdrawing a warehouse object for char " + player.getName() + " (olditem == null)");
				return;
			}
			L2ItemInstance newItem =
					warehouse.transferItem(warehouse.getName(), i.getObjectId(), i.getCount(), player.getInventory(),
							player, manager);
			if (newItem == null)
			{
				session.fail(SystemMessageId.NO_ITEM_DEPOSITED_IN_WH);
				_log.warn("Error withdrawing a warehouse object for char " + player.getName() + " (newitem == null)");
				return;
			}
			
			if (playerIU != null)
			{
				if (newItem.getCount() > i.getCount())
					playerIU.addModifiedItem(newItem);
				else
					playerIU.addNewItem(newItem);
			}
		}
		
		// Send updated item list to the player
		if (playerIU != null)
			player.sendPacket(playerIU);
		else
			player.sendPacket(new ItemList(player, false));
		
		// Update current load status on player
		StatusUpdate su = new StatusUpdate(player.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
		session.send(su);
		
		session.actionFailed();
	}
	
	private static class WarehouseItem
	{
		private final int _objectId;
		private final long _count;
		
		public WarehouseItem(int id, long num)
		{
			_objectId = id;
			_count = num;
		}
		
		public int getObjectId()
		{
			return _objectId;
		}
		
		public long getCount()
		{
			return _count;
		}
	}
}
