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
package com.l2jfree.loginserver.network.packets.client;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;

import com.l2jfree.loginserver.LoginConfig;
import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.loginserver.network.packets.server.LoginFail;
import com.l2jfree.loginserver.network.packets.server.ServerList;

/**
 * Format: ddc
 * d: fist part of session id
 * d: second part of session id
 * c: ?
 */
public record RequestServerList(int sessionKey1, int sessionKey2)
{
	public static final int MINIMUM_LENGTH = 8;
	
	public static RequestServerList read(ByteBuffer in)
	{
		final int sessionKey1 = in.getInt();
		final int sessionKey2 = in.getInt();
		
		// 23 bytes of unknown meaning: nulls, a byte equal to 4, then bytes that partly match RequestServerLogin's tail
		skip(in, 23);
		
		return new RequestServerList(sessionKey1, sessionKey2);
	}
	
	public void handle(L2Client client)
	{
		if (LoginConfig.SECURITY_CARD_LOGIN && !client.isCardAuthed())
		{
			client.closeLogin(LoginFail.REASON_IGNORE);
			return;
		}
		
		if (client.hasLoginPair(sessionKey1, sessionKey2))
			client.sendPacket(new ServerList(client));
		else
			client.closeLogin(LoginFail.REASON_ACCESS_FAILED_TRY_AGAIN);
	}
	
	private static void skip(ByteBuffer in, int bytes)
	{
		if (in.remaining() < bytes)
			throw new BufferUnderflowException();
		
		in.position(in.position() + bytes);
	}
}
