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
import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.MAX_ADENA;

import com.l2jfree.gameserver.settings.Settings;
import java.util.HashMap;
import java.util.Map;

import com.l2jfree.gameserver.datatables.ItemTable;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.Inventory;
import com.l2jfree.gameserver.gameobjects.instance.L2ManorManagerInstance;
import com.l2jfree.gameserver.gameobjects.itemcontainer.SlotCount;
import com.l2jfree.gameserver.instancemanager.CastleManager;
import com.l2jfree.gameserver.instancemanager.CastleManorManager;
import com.l2jfree.gameserver.instancemanager.CastleManorManager.SeedProduction;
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

/**
 * Format: cdd[dd] c // id (0xC4)
 * 
 * d // manor id d // seeds to buy [ d // seed id d // count ]
 * 
 * @author l3x
 */
public record RequestBuySeed(int manorId, Seed[] seeds)
{
	private static final int BATCH_LENGTH = 12;
	
	public static RequestBuySeed read(PacketReader in)
	{
		Seed[] seeds = null;
		int manorId = in.readD();
		
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestBuySeed(manorId, seeds);
		}
		
		seeds = new Seed[count];
		for (int i = 0; i < count; i++)
		{
			int itemId = in.readD();
			long cnt = in.readQ();
			if (cnt < 1)
			{
				seeds = null;
				return new RequestBuySeed(manorId, seeds);
			}
			seeds[i] = new Seed(itemId, cnt);
		}
		return new RequestBuySeed(manorId, seeds);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (seeds == null)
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
		
		Castle castle = CastleManager.getInstance().getCastleById(manorId);
		
		long totalPrice = 0;
		int slots = 0;
		long totalWeight = 0;
		Map<Integer, Long> reservedSeeds = new HashMap<Integer, Long>();
		
		for (Seed i : seeds)
		{
			if (!i.setProduction(castle))
				return;
			long reserved = reservedSeeds.containsKey(i.getSeedId()) ? reservedSeeds.get(i.getSeedId()) : 0;
			if (!ManorStockReservation.canReserve(reserved, i.getCount(), i.getCanProduce()))
				return;
			reservedSeeds.put(i.getSeedId(), reserved + i.getCount());
			
			totalPrice += i.getPrice();
			
			if (totalPrice > MAX_ADENA)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			
			L2Item template = ItemTable.getInstance().getTemplate(i.getSeedId());
			totalWeight = Inventory.addLoad(totalWeight, template.getWeight(), i.getCount());
			if (totalWeight < 0)
			{
				session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
				return;
			}
			if (!template.isStackable())
				slots = SlotCount.add(slots, i.getCount());
			else if (player.getInventory().getItemByItemId(i.getSeedId()) == null)
				slots++;
		}
		
		if (totalPrice >= MAX_ADENA)
		{
			session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
			return;
		}
		if (!player.getInventory().validateWeight(totalWeight))
		{
			session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
			return;
		}
		if (!player.getInventory().validateCapacity(slots))
		{
			session.fail(SystemMessageId.SLOTS_FULL);
			return;
		}
		
		// Charge buyer
		if ((totalPrice < 0) || !player.reduceAdena("Buy", totalPrice, manager, false))
		{
			session.fail(SystemMessageId.YOU_NOT_ENOUGH_ADENA);
			return;
		}
		
		// Adding to treasury for Manor Castle
		castle.addToTreasuryNoTax(totalPrice);
		
		// Proceed the purchase
		InventoryUpdate playerIU = new InventoryUpdate();
		for (Seed i : seeds)
		{
			i.updateProduction(castle);
			
			// Add item to Inventory and adjust update packet
			L2ItemInstance item = player.getInventory().addItem("Buy", i.getSeedId(), i.getCount(), player, manager);
			
			if (item.getCount() > i.getCount())
				playerIU.addModifiedItem(item);
			else
				playerIU.addNewItem(item);
			
			// Send Char Buy Messages
			SystemMessage sm = null;
			sm = new SystemMessage(SystemMessageId.EARNED_S2_S1_S);
			sm.addItemName(item);
			sm.addItemNumber(i.getCount());
			player.sendPacket(sm);
		}
		
		// Send update packets
		session.send(playerIU);
		
		StatusUpdate su = new StatusUpdate(player.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
		session.send(su);
		su = null;
		
		session.send(ActionFailed.STATIC_PACKET);
	}
	
	private static class Seed
	{
		private final int _seedId;
		private final long _count;
		SeedProduction _seed;
		
		public Seed(int id, long num)
		{
			_seedId = id;
			_count = num;
		}
		
		public int getSeedId()
		{
			return _seedId;
		}
		
		public long getCount()
		{
			return _count;
		}
		
		public long getCanProduce()
		{
			return _seed.getCanProduce();
		}

		public long getPrice()
		{
			return _seed.getPrice() * _count;
		}
		
		public boolean setProduction(Castle c)
		{
			_seed = c.getSeed(_seedId, CastleManorManager.PERIOD_CURRENT);
			// invalid price - seed disabled
			if (_seed.getPrice() <= 0)
				return false;
			if (_seed.getCanProduce() < _count)
				return false;
			// check for overflow
			if ((MAX_ADENA / _count) < _seed.getPrice())
				return false;
			
			return true;
		}
		
		public void updateProduction(Castle c)
		{
			_seed.setCanProduce(_seed.getCanProduce() - _count);
			// Update Castle Seeds Amount
			if (Settings.current().alt().manorSaveAllActions())
				c.updateSeed(_seedId, _seed.getCanProduce(), CastleManorManager.PERIOD_CURRENT);
		}
	}
}
