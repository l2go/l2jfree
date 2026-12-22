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

import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.ADENA_ID;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.ItemContainer;
import com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerWarehouse;
import com.l2jfree.gameserver.gameobjects.itemcontainer.SlotCount;
import com.l2jfree.gameserver.model.TradeList;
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
 * 31  SendWareHouseDepositList  cd (dd)
 * 
 */
public record SendWareHouseDepositList(WarehouseItem[] items)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final int BATCH_LENGTH = 12;
	
	public static SendWareHouseDepositList read(PacketReader in)
	{
		WarehouseItem[] items = null;
		final int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new SendWareHouseDepositList(items);
		}
		
		items = new WarehouseItem[count];
		for (int i = 0; i < count; i++)
		{
			int objId = in.readD();
			long cnt = in.readQ();
			
			if (objId < 1 || cnt < 0)
			{
				items = null;
				return new SendWareHouseDepositList(items);
			}
			items[i] = new WarehouseItem(objId, cnt);
		}
		return new SendWareHouseDepositList(items);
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
		
		boolean isPrivate = warehouse instanceof PlayerWarehouse;
		
		L2Npc manager = player.getLastFolkNPC();
		if ((manager == null || !manager.isWarehouse() || !manager.canInteract(player)) && !player.isGM())
		{
			session.fail(SystemMessageId.WAREHOUSE_TOO_FAR);
			return;
		}
		
		if (!isPrivate && Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		
		if (player.getActiveEnchantItem() != null)
		{
			session.fail(SystemMessageId.TRY_AGAIN_LATER);
			return;
		}
		
		// A deposit cannot proceed while the player is trading. Check before charging the fee.
		if (hasActiveTrade(player.getActiveTradeList()))
			return;

		// Alt game - Karma punishment
		if (!Settings.current().alt().karmaPlayerCanUseWareHouse() && player.getKarma() > 0)
		{
			session.actionFailed();
			return;
		}
		
		// Freight price from config or normal price per item slot (30)
		final long fee = items.length * 30;
		long currentAdena = player.getAdena();
		int slots = 0;
		
		for (WarehouseItem i : items)
		{
			L2ItemInstance item = player.checkItemManipulation(i.getObjectId(), i.getCount(), "deposit");
			if (item == null)
			{
				session.fail(SystemMessageId.NO_ITEM_DEPOSITED_IN_WH);
				_log.warn("Error depositing a warehouse object for char " + player.getName() + " (validity check)");
				return;
			}
			
			// Calculate needed adena and slots
			if (item.getItemId() == ADENA_ID)
				currentAdena -= i.getCount();
			if (!item.isStackable())
				slots = SlotCount.add(slots, i.getCount());
			else if (warehouse.getItemByItemId(item.getItemId()) == null)
				slots++;
		}
		
		// Item Max Limit Check
		if (!warehouse.validateCapacity(slots))
		{
			session.fail(SystemMessageId.WAREHOUSE_CAPACITY_EXCEEDED);
			return;
		}
		
		// Check if enough adena and charge the fee
		if (currentAdena < fee || !player.reduceAdena(warehouse.getName(), fee, manager, false))
		{
			session.fail(SystemMessageId.YOU_NOT_ENOUGH_ADENA);
			return;
		}
		
		// Proceed to the transfer
		InventoryUpdate playerIU = Settings.current().options().forceInventoryUpdate() ? null : new InventoryUpdate();
		for (WarehouseItem i : items)
		{
			// Check validity of requested item
			L2ItemInstance oldItem = player.checkItemManipulation(i.getObjectId(), i.getCount(), "deposit");
			if (oldItem == null)
			{
				session.fail(SystemMessageId.NO_ITEM_DEPOSITED_IN_WH);
				_log.warn("Error depositing a warehouse object for char " + player.getName() + " (olditem == null)");
				return;
			}
			
			if (!oldItem.isDepositable(isPrivate) || !oldItem.isAvailable(player, true, isPrivate))
				continue;
			
			final L2ItemInstance newItem =
					player.getInventory().transferItem(warehouse.getName(), i.getObjectId(), i.getCount(), warehouse,
							player, manager);
			if (newItem == null)
			{
				// continue instead of return
				_log.warn("Error depositing a warehouse object for char " + player.getName() + " (newitem == null)");
				continue;
			}
			
			if (playerIU != null)
			{
				if (oldItem.getCount() > 0 && oldItem != newItem)
					playerIU.addModifiedItem(oldItem);
				else
					playerIU.addRemovedItem(oldItem);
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
	
	static boolean hasActiveTrade(final TradeList tradeList)
	{
		return tradeList != null;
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
