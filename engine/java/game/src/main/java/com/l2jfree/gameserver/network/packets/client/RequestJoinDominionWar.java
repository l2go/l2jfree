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

/**
 * @author savormix
 */
public record RequestJoinDominionWar(int unk1, int unk2, int unk3)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestJoinDominionWar read(PacketReader in)
	{
		int unk1 = in.readD();
		int unk2 = in.readD();
		int unk3 = in.readD();
		return new RequestJoinDominionWar(unk1, unk2, unk3);
	}
	
	public void handle(Session session)
	{
		_log.info("RequestJoinDominionWar, unk=" + unk1 + ", unk=" + unk2 + ", unk=" + unk3 + ", sent by "
				+ session.player());
		session.fail(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
	}
}
