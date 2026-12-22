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
package com.l2jfree.gameserver.network.packets;

import org.jspecify.annotations.Nullable;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;

/** The client a request came from, and the ways to answer it. */
public record Session(L2Client client)
{
	/** The character in the game, if the client has one. */
	public @Nullable L2Player player()
	{
		return client.getActiveChar();
	}
	
	public void send(L2ServerPacket packet)
	{
		client.sendPacket(packet);
	}
	
	public void send(SystemMessageId message)
	{
		client.sendPacket(message.getSystemMessage());
	}
	
	/** Sends the message, and tells the client that its action is over. */
	public void fail(SystemMessageId message)
	{
		fail(message.getSystemMessage());
	}
	
	/** Sends the packet, and tells the client that its action is over. */
	public void fail(L2ServerPacket packet)
	{
		send(packet);
		actionFailed();
	}
	
	public void actionFailed()
	{
		send(ActionFailed.STATIC_PACKET);
	}
}
