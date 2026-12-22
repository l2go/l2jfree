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

/**
 * This class ...
 * 
 */
public record RequestShortCutDel(int slot, int page)
{
	/**
	 * packet type id 0x35
	 * format:		cd
	 * @param rawPacket
	 */
	public static RequestShortCutDel read(PacketReader in)
	{
		int id = in.readD();
		int slot = id % 12;
		int page = id / 12;
		return new RequestShortCutDel(slot, page);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (page > 10 || page < 0)
		{
			session.actionFailed();
			return;
		}
		
		activeChar.deleteShortCut(slot, page);
		// client needs no confirmation. this packet is just to inform the server
	}
}
