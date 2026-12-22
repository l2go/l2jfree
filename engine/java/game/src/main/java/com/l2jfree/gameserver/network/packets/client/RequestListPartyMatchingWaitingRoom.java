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
import com.l2jfree.gameserver.network.packets.server.ExListPartyMatchingWaitingRoom;

/**
 * Sent when a player opens the party matching window with waiting list or
 * clicks "List Update" (either waiting or room).
 * Format: (ch) dddd
 * @author Crion/kombat (format)
 * @author Myzreal (implementation)
 */
public record RequestListPartyMatchingWaitingRoom(int page, boolean showAll, int minLevel, int maxLevel)
{
	private static final String _C__D0_31_REQUESTLISTPARTYMATCHINGWAITINGROOM =
			"[C] D0:31 RequestListPartyMatchingWaitingRoom";
	
	@SuppressWarnings("unused")
	
	public static RequestListPartyMatchingWaitingRoom read(PacketReader in)
	{
		int page = in.readD();
		int minLevel = in.readD();
		int maxLevel = in.readD();
		boolean showAll = in.readD() == 1; // client sends 0 if in party room, 1 if not in party room. If you are in party room, only players with matching level are shown.
		return new RequestListPartyMatchingWaitingRoom(page, showAll, minLevel, maxLevel);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		// show all isn't used. TODO: test & compare
		session.send(new ExListPartyMatchingWaitingRoom(minLevel, maxLevel, page));
		
		session.actionFailed();
	}
}
