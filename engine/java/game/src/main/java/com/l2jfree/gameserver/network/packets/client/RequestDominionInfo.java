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

import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExReplyDominionInfo;

/**
 * This packet is sent by the client every time the world map is
 * opened (or territory war tab under World Info is clicked).
 * @author savormix
 */
public record RequestDominionInfo()
{
	public static RequestDominionInfo read(PacketReader in)
	{
		// trigger packet
		return new RequestDominionInfo();
	}
	
	public void handle(Session session)
	{
		if (session.player() == null)
			return;
		
		session.send(new ExReplyDominionInfo());
		
		session.actionFailed();
	}
}
