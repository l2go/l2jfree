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

import com.l2jfree.gameserver.instancemanager.CastleManager;
import com.l2jfree.gameserver.instancemanager.ClanHallManager;
import com.l2jfree.gameserver.model.entity.Castle;
import com.l2jfree.gameserver.model.entity.ClanHall;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SiegeDefenderList;

/** [C] a3 RequestSiegeDefenderList */
public record RequestSiegeDefenderList(int siegeableID)
{
	public static RequestSiegeDefenderList read(PacketReader in)
	{
		int siegeableID = in.readD();
		return new RequestSiegeDefenderList(siegeableID);
	}
	
	public void handle(Session session)
	{
		SiegeDefenderList sdl = null;
		Castle castle = CastleManager.getInstance().getCastleById(siegeableID);
		if (castle == null)
		{
			ClanHall hideout = ClanHallManager.getInstance().getClanHallById(siegeableID);
			if (hideout != null && hideout.getSiege() != null)
				sdl = new SiegeDefenderList(hideout);
		}
		else
			sdl = new SiegeDefenderList(castle);
		
		if (sdl != null)
			session.send(sdl);
		
		session.actionFailed();
	}
}
