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

import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.CharSelectionInfo;
import com.l2jfree.gameserver.network.packets.server.CharacterDeleteFail;
import com.l2jfree.gameserver.network.packets.server.CharacterDeleteSuccess;

/**
 * This class represents a packet sent by the client when a character is being marked for deletion ("Yes" is clicked in the deletion confirmation dialog)
 */
public record CharacterDelete(int charSlot)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static CharacterDelete read(PacketReader in)
	{
		int charSlot = in.readD();
		return new CharacterDelete(charSlot);
	}
	
	public void handle(Session session)
	{
		if (_log.isDebugEnabled())
			_log.debug("deleting slot:" + charSlot);
		
		try
		{
			byte answer = session.client().markToDeleteChar(charSlot);
			
			switch (answer)
			{
				default:
				case -1: // Error
					break;
				case 0: // Success!
					session.send(CharacterDeleteSuccess.PACKET);
					break;
				case 1:
					session.send(new CharacterDeleteFail(CharacterDeleteFail.REASON_YOU_MAY_NOT_DELETE_CLAN_MEMBER));
					break;
				case 2:
					session.send(new CharacterDeleteFail(CharacterDeleteFail.REASON_CLAN_LEADERS_MAY_NOT_BE_DELETED));
					break;
			}
		}
		catch (Exception e)
		{
			_log.error("Couldn't mark character for deletion!", e);
		}
		
		CharSelectionInfo.sendInBackground(session.client(), session::actionFailed);
	}
}
