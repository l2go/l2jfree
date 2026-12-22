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

import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.MAX_ADENA;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.TradeList;
import com.l2jfree.gameserver.model.zone.L2Zone;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExPrivateStoreSetWholeMsg;
import com.l2jfree.gameserver.network.packets.server.PrivateStoreManageListSell;
import com.l2jfree.gameserver.network.packets.server.PrivateStoreMsgSell;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class ...
 * 
 */
public record SetPrivateStoreListSell(boolean packageSale, Item[] items)
{
	private static final int BATCH_LENGTH = 20;
	
	public static SetPrivateStoreListSell read(PacketReader in)
	{
		Item[] items = null;
		boolean packageSale = (in.readD() == 1);
		int count = in.readD();
		if (count < 1 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
			return new SetPrivateStoreListSell(packageSale, items);
		
		items = new Item[count];
		for (int i = 0; i < count; i++)
		{
			int itemId = in.readD();
			long cnt = in.readQ();
			long price = in.readQ();
			
			if (itemId < 1 || cnt < 1 || price < 0)
			{
				items = null;
				return new SetPrivateStoreListSell(packageSale, items);
			}
			items[i] = new Item(itemId, cnt, price);
		}
		return new SetPrivateStoreListSell(packageSale, items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null)
		{
			session.fail(SystemMessageId.INCORRECT_ITEM_COUNT);
			player.setPrivateStoreType(L2Player.STORE_PRIVATE_NONE);
			player.broadcastUserInfo();
			return;
		}
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		
		// Check maximum number of allowed slots for pvt shops
		if (items.length > player.getPrivateSellStoreLimit())
		{
			session.send(new PrivateStoreManageListSell(player, packageSale));
			session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
			return;
		}
		
		// Prevents player to start selling inside a nostore zone. By heX1r0
		if (player.isInsideZone(L2Zone.FLAG_NOSTORE))
		{
			session.send(new PrivateStoreManageListSell(player, packageSale));
			session.fail(SystemMessageId.NO_PRIVATE_STORE_HERE);
			return;
		}
		
		TradeList tradeList = player.getSellList();
		tradeList.clear();
		tradeList.setPackaged(packageSale);
		
		long totalCost = player.getAdena();
		for (Item i : items)
		{
			if (!i.addToTradeList(tradeList))
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			
			totalCost += i.getPrice();
			if (totalCost > MAX_ADENA)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
		}
		
		player.sitDown();
		
		if (packageSale)
			player.setPrivateStoreType(L2Player.STORE_PRIVATE_PACKAGE_SELL);
		else
			player.setPrivateStoreType(L2Player.STORE_PRIVATE_SELL);
		
		player.broadcastUserInfo();
		
		if (packageSale)
			player.broadcastPacket(new ExPrivateStoreSetWholeMsg(player));
		else
			player.broadcastPacket(new PrivateStoreMsgSell(player));
		
		session.actionFailed();
	}
	
	private static class Item
	{
		private final int _itemId;
		private final long _count;
		private final long _price;
		
		public Item(int id, long num, long pri)
		{
			_itemId = id;
			_count = num;
			_price = pri;
		}
		
		public boolean addToTradeList(TradeList list)
		{
			if ((MAX_ADENA / _count) < _price)
				return false;
			
			list.addItem(_itemId, _count, _price);
			return true;
		}
		
		public long getPrice()
		{
			return _count * _price;
		}
	}
}
