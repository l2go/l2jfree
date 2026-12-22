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
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.RecipeShopSellList;

/**
 * Packet sent when player clicks "< Previous" button when viewing a selected recipe in the
 * manufacture shop.
 */
public record RequestRecipeShopSellList(int targetId)
{
	public static RequestRecipeShopSellList read(PacketReader in)
	{
		int targetId = in.readD();
		return new RequestRecipeShopSellList(targetId);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (player.isAlikeDead())
		{
			session.actionFailed();
			return;
		}
		
		final L2Player manufacturer;
		if (player.getTargetId() == targetId)
			manufacturer = player.getTarget(L2Player.class);
		else
			manufacturer = L2World.getInstance().findPlayer(targetId);
		if (manufacturer != null)
			session.send(new RecipeShopSellList(player, manufacturer));
		
		session.actionFailed();
	}
}
