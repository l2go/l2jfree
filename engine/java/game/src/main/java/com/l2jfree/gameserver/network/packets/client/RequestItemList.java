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
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ItemList;

/**
 * This class represents a packet sent by the client when a player opens the inventory.
 * 
 */
public record RequestItemList()
{
	/**
	 * packet type id 0x0f
	 * format:		c
	 */
	public static RequestItemList read(PacketReader in)
	{
		return new RequestItemList();
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		else if (!player.isInventoryDisabled())
			session.send(new ItemList(player, true));
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
