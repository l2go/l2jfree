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
import com.l2jfree.gameserver.network.packets.server.PrivateStoreManageListBuy;
import com.l2jfree.gameserver.network.packets.server.PrivateStoreMsgBuy;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class ...
 * 
 */
public record SetPrivateStoreListBuy(Item[] items)
{
	private static final int BATCH_LENGTH = 40;
	

	static long addCostWithinAdenaCap(long totalCost, long lineCost)
	{
		return lineCost < 0 || lineCost > MAX_ADENA - totalCost ? -1 : totalCost + lineCost;
	}
	
	public static SetPrivateStoreListBuy read(PacketReader in)
	{
		Item[] items = null;
		int count = in.readD();
		if (count < 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new SetPrivateStoreListBuy(items);
		}
		
		items = new Item[count];
		for (int i = 0; i < count; i++)
		{
			int itemId = in.readD();
			/*_unk1=*/in.readH();//TODO: analyse this
			/*_unk2=*/in.readH();//TODO: analyse this
			long cnt = in.readQ();
			long price = in.readQ();
			
			if (itemId < 1 || cnt < 1 || price < 0)
			{
				items = null;
				return new SetPrivateStoreListBuy(items);
			}
			in.readC(); // FE
			in.readD(); // FF 00 00 00
			in.readD(); // 00 00 00 00
			in.readB(new byte[7]); // Completely Unknown
			items[i] = new Item(itemId, cnt, price);
		}
		return new SetPrivateStoreListBuy(items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null)
		{
			player.setPrivateStoreType(L2Player.STORE_PRIVATE_NONE);
			player.broadcastUserInfo();
			session.actionFailed();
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
		
		TradeList tradeList = player.getBuyList();
		tradeList.clear();
		
		// Check maximum number of allowed slots for pvt shops
		if (items.length > player.getPrivateBuyStoreLimit())
		{
			player.sendPacket(new PrivateStoreManageListBuy(player));
			session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
			return;
		}
		
		long totalCost = 0;
		for (Item i : items)
		{
			if (!i.addToTradeList(tradeList))
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			
			totalCost = addCostWithinAdenaCap(totalCost, i.getCost());
			if (totalCost < 0)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
		}
		
		// Check for available funds
		if (totalCost > player.getAdena())
		{
			player.sendPacket(new PrivateStoreManageListBuy(player));
			session.fail(SystemMessageId.THE_PURCHASE_PRICE_IS_HIGHER_THAN_MONEY);
			return;
		}
		
		// Prevents player to start buying inside a nostore zone. By heX1r0
		if (player.isInsideZone(L2Zone.FLAG_NOSTORE))
		{
			player.sendPacket(new PrivateStoreManageListBuy(player));
			session.fail(SystemMessageId.NO_PRIVATE_STORE_HERE);
			return;
		}
		
		player.sitDown();
		player.setPrivateStoreType(L2Player.STORE_PRIVATE_BUY);
		player.broadcastUserInfo();
		player.broadcastPacket(new PrivateStoreMsgBuy(player));
		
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
			
			list.addItemByItemId(_itemId, _count, _price);
			return true;
		}
		
		public long getCost()
		{
			return _count * _price;
		}
	}
}
