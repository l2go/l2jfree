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

import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.loginserver.network.L2Client.LoginClientState;
import com.l2jfree.loginserver.network.packets.server.GGAuth;
import com.l2jfree.loginserver.network.packets.server.LoginFail;

/**
 * Considering the fact that GG packets were never understood, there's
 * no reason to hope they will be.
 */
public record AuthGameGuard(int sessionId)
{
	public static final int MINIMUM_LENGTH = 20;
	
	public static AuthGameGuard read(ByteBuffer in)
	{
		final int sessionId = in.getInt();
		
		// 35 bytes nobody has understood: nulls, one byte, three bytes that match the first of RequestAuthLogin's tail
		skip(in, 35);
		
		return new AuthGameGuard(sessionId);
	}
	
	public void handle(L2Client client)
	{
		if (sessionId == client.getSessionId())
		{
			client.setState(LoginClientState.AUTHED_GG);
			client.sendPacket(new GGAuth(client.getSessionId()));
		}
		else
		{
			client.closeLogin(LoginFail.REASON_IGNORE);
		}
	}
	
	private static void skip(ByteBuffer in, int bytes)
	{
		if (in.remaining() < bytes)
			throw new BufferUnderflowException();
		
		in.position(in.position() + bytes);
	}
}
