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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlEvent;
import com.l2jfree.gameserver.model.L2CharPosition;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * This class represents a packet that is sent by the client once a character has been
 * running into a wall for a few moments and the client stopped the movement
 */
public record CannotMoveAnymore(int x, int y, int z, int heading)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static CannotMoveAnymore read(PacketReader in)
	{
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		int heading = in.readD();
		return new CannotMoveAnymore(x, y, z, heading);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (_log.isDebugEnabled())
			_log.debug("client: x:" + x + " y:" + y + " z:" + z + " server x:" + player.getX() + " y:"
					+ player.getY() + " z:" + player.getZ());
		
		player.getAI().notifyEvent(CtrlEvent.EVT_ARRIVED_BLOCKED, new L2CharPosition(x, y, z, heading));
		session.actionFailed();
	}
}
