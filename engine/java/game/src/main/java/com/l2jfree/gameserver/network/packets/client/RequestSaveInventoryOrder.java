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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.Inventory;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.L2ItemInstance.ItemLocation;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * Format:(ch) d[dd]
 * 
 * @author -Wooden-
 */
public record RequestSaveInventoryOrder(InventoryOrder[] order)
{
	/** client limit */
	private static final int LIMIT = 125;
	
	public static RequestSaveInventoryOrder read(PacketReader in)
	{
		int size = in.readD();
		final int limit = Math.min(size, LIMIT);
		
		InventoryOrder[] order = new InventoryOrder[limit];
		
		for (int i = 0; i < limit; i++)
		{
			int objectId = in.readD();
			int position = in.readD();
			order[i] = new InventoryOrder(objectId, position);
		}
		return new RequestSaveInventoryOrder(order);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		Inventory inventory = player.getInventory();
		for (InventoryOrder order : order)
		{
			L2ItemInstance item = inventory.getItemByObjectId(order.objectID);
			if (item != null && item.getLocation() == ItemLocation.INVENTORY)
				item.setLocation(ItemLocation.INVENTORY, order.order);
		}
	}
	
	private static final class InventoryOrder
	{
		final int order;
		final int objectID;
		
		private InventoryOrder(int id, int ord)
		{
			objectID = id;
			order = ord;
		}
	}
}
