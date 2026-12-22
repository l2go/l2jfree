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
import com.l2jfree.gameserver.handler.IUserCommandHandler;
import com.l2jfree.gameserver.handler.UserCommandHandler;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] B3 BypassUserCmd c[d] */
public record BypassUserCmd(int command)
{
	public static BypassUserCmd read(PacketReader in)
	{
		int command = in.readD();
		return new BypassUserCmd(command);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		IUserCommandHandler handler = UserCommandHandler.getInstance().getUserCommandHandler(command);
		if (handler == null)
			session.send(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
		else
			handler.useUserCommand(command, player);
		
		// no AF here
	}
}
