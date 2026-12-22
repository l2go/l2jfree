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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.cache.CrestCache;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.PledgeCrest;

/** [C] 67 RequestPledgeCrest c[d] */
public record RequestPledgeCrest(int crestId)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestPledgeCrest read(PacketReader in)
	{
		int crestId = in.readD();
		return new RequestPledgeCrest(crestId);
	}
	
	public void handle(Session session)
	{
		if (crestId == 0)
			return;
		
		if (_log.isDebugEnabled())
			_log.debug("Clan crest " + crestId + " requested.");
		
		byte[] data = CrestCache.getInstance().getPledgeCrest(crestId);
		
		if (data != null)
			session.send(new PledgeCrest(crestId, data));
		else if (_log.isDebugEnabled())
			_log.debug("Clan crest is missing: " + crestId);
	}
}
