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
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;

/**
 * This class represents a packet sent by the client when a clan's leader requests to
 * quit the alliance
 *
 */
public record RequestDismissAlly()
{
	public static RequestDismissAlly read(PacketReader in)
	{
		return new RequestDismissAlly();
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		if (!activeChar.isClanLeader())
		{
			session.fail(SystemMessageId.FEATURE_ONLY_FOR_ALLIANCE_LEADER);
			return;
		}
		activeChar.getClan().dissolveAlly(activeChar);
		session.send(ActionFailed.STATIC_PACKET);
	}
}
