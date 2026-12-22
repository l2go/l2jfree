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
import com.l2jfree.gameserver.instancemanager.PartyRoomManager;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * Sent when the party matching window is closed by the 'X' on the
 * upper right corner.
 * Format: (ch)
 * @author Crion/kombat (format)
 * @author Myzreal (implementation)
 */
public record RequestExitPartyMatchingWaitingRoom()
{
	private static final String _C__D0_25_REQUESTEXITPARTYMATCHINGWAITINGROOM =
			"[C] D0:25 RequestExitPartyMatchingWaitingRoom";
	
	public static RequestExitPartyMatchingWaitingRoom read(PacketReader in)
	{
		// trigger packet
		return new RequestExitPartyMatchingWaitingRoom();
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		PartyRoomManager.getInstance().removeFromWaitingList(activeChar);
		
		session.actionFailed();
	}
}
