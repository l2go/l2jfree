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

import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] D0:52 RequestWriteHeroWords ch[qq] */
public record RequestWithDrawPremiumItem(long unk1, long unk2)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestWithDrawPremiumItem read(PacketReader in)
	{
		long unk1 = in.readQ();
		long unk2 = in.readQ();
		return new RequestWithDrawPremiumItem(unk1, unk2);
	}
	
	public void handle(Session session)
	{
		_log.info("RequestWithDrawPremiumItem, unk=" + unk1 + ", unk=" + unk2 + ", sent by " + session.player());
		session.fail(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
	}
}
