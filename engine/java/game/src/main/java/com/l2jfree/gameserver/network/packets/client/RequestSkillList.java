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
public record RequestSkillList()
{
	/**
	 * packet type id 0x3f
	 * format:		c
	 * @param rawPacket
	 */
	public static RequestSkillList read(PacketReader in)
	{
		// this is just a trigger packet. it has no content
		return new RequestSkillList();
	}
	
	public void handle(Session session)
	{
		L2Player cha = session.client().getActiveChar();
		if (cha == null)
			return;
		
		cha.sendSkillList();
		
		session.actionFailed();
	}
}
