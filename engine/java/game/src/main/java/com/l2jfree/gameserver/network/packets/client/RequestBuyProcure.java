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

import static com.l2jfree.gameserver.gameobjects.L2Npc.INTERACTION_DISTANCE;

import com.l2jfree.gameserver.datatables.ItemTable;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.Inventory;
import com.l2jfree.gameserver.gameobjects.instance.L2ManorManagerInstance;
import com.l2jfree.gameserver.gameobjects.itemcontainer.SlotCount;
import com.l2jfree.gameserver.instancemanager.CastleManorManager;
import com.l2jfree.gameserver.model.L2Manor;
import com.l2jfree.gameserver.model.entity.Castle;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.network.packets.server.StatusUpdate;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.settings.Settings;

/** [C] C3 RequestBuyProcure */
public record RequestBuyProcure(Procure[] items)
{
	private static final int BATCH_LENGTH = 16;
	
	//private int _listId;

	static boolean needsAdditionalSlot(L2ItemInstance item, int rewardId)
	{
		return item == null || item.getItemId() != rewardId;
	}
	
	public static RequestBuyProcure read(PacketReader in)
	{
		Procure[] items = null;
		/* _listId = */in.readD();
		
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestBuyProcure(items);
		}
		
		items = new Procure[count];
		for (int i = 0; i < count; i++)
		{
			in.readD(); //service
			int itemId = in.readD();
			long cnt = in.readQ();
			if (itemId < 1 || cnt < 1)
			{
				items = null;
				session.send(ActionFailed.STATIC_PACKET);
				return new RequestBuyProcure(items);
			}
			items[i] = new Procure(itemId, cnt);
		}
		return new RequestBuyProcure(items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (!Settings.current().alt().karmaPlayerCanShop() && player.getKarma() > 0)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		L2Object manager = player.getTarget();
		
		if (!(manager instanceof L2ManorManagerInstance))
			manager = player.getLastFolkNPC();
		
		if (!(manager instanceof L2ManorManagerInstance))
			return;
		
		if (!player.isInsideRadius(manager, INTERACTION_DISTANCE, true, false))
			return;
		
		Castle castle = ((L2ManorManagerInstance)manager).getCastle();
		//long subTotal = 0;
		//int tax = 0;
		int slots = 0;
		long weight = 0;
		
		for (Procure i : items)
		{
			i.setReward(castle);
			
			L2Item template = ItemTable.getInstance().getTemplate(i.getReward());
			weight = Inventory.addLoad(weight, template.getWeight(), i.getCount());
			if (weight < 0)
			{
				session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
				return;
			}
			
			if (!template.isStackable())
				slots = SlotCount.add(slots, i.getCount());
			else if (needsAdditionalSlot(player.getInventory().getItemByItemId(i.getReward()), i.getReward()))
				slots++;
		}
		
		if (!player.getInventory().validateWeight(weight))
		{
			session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
			return;
		}
		if (!player.getInventory().validateCapacity(slots))
		{
			session.fail(SystemMessageId.SLOTS_FULL);
			return;
		}
		
		// Proceed the purchase
		InventoryUpdate playerIU = new InventoryUpdate();
		
		for (Procure i : items)
		{
			// check if player have correct items count
			L2ItemInstance item = player.getInventory().getItemByItemId(i.getItemId());
			if (item == null || item.getCount() < i.getCount())
				continue;
			
			L2ItemInstance iteme =
					player.getInventory().destroyItemByItemId("Manor", i.getItemId(), i.getCount(), player, manager);
			if (iteme == null)
				continue;
			
			item = player.getInventory().addItem("Manor", i.getReward(), i.getCount(), player, manager);
			if (item == null)
				continue;
			
			playerIU.addRemovedItem(iteme);
			if (item.getCount() > i.getCount())
				playerIU.addModifiedItem(item);
			else
				playerIU.addNewItem(item);
			
			// Send Char Buy Messages
			SystemMessage sm = new SystemMessage(SystemMessageId.EARNED_S2_S1_S);
			sm.addItemName(item);
			sm.addItemNumber(i.getCount());
			session.send(sm);
			sm = null;
			
		}
		
		// Send update packets
		session.send(playerIU);
		StatusUpdate su = new StatusUpdate(player.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
		session.send(su);
		su = null;
		
		session.send(ActionFailed.STATIC_PACKET);
	}
	
	private static class Procure
	{
		private final int _itemId;
		private final long _count;
		private int _reward;
		
		public Procure(int id, long num)
		{
			_itemId = id;
			_count = num;
		}
		
		public int getItemId()
		{
			return _itemId;
		}
		
		public long getCount()
		{
			return _count;
		}
		
		public int getReward()
		{
			return _reward;
		}
		
		public void setReward(Castle c)
		{
			_reward =
					L2Manor.getInstance().getRewardItem(_itemId,
							c.getCrop(_itemId, CastleManorManager.PERIOD_CURRENT).getReward());
		}
	}
}
