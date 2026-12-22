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

import com.l2jfree.gameserver.cache.CrestCache;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ExPledgeCrestLarge;

/**
 * Fomat : chd
 * c: (id) 0xD0
 * h: (subid) 0x10
 * d: the crest id
 * 
 * This is a trigger
 * @author -Wooden-
 *
 */
public record RequestExPledgeCrestLarge(int crestId)
{
	public static RequestExPledgeCrestLarge read(PacketReader in)
	{
		int crestId = in.readD();
		return new RequestExPledgeCrestLarge(crestId);
	}
	
	public void handle(Session session)
	{
		byte[] data = CrestCache.getInstance().getPledgeCrestLarge(crestId);
		if (data != null)
			session.send(new ExPledgeCrestLarge(crestId, data));
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
