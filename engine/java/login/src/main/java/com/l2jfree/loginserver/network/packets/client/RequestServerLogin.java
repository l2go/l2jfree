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

import com.l2jfree.contract.SessionKey;
import com.l2jfree.contract.WorldPort;
import com.l2jfree.loginserver.LoginConfig;
import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.loginserver.network.packets.server.LoginFail;
import com.l2jfree.loginserver.network.packets.server.PlayOk;
import com.l2jfree.loginserver.admission.WorldAdmission;

/**
 * Fromat is ddc
 * d: first part of session id
 * d: second part of session id
 * c: server ID
 */
public record RequestServerLogin(int sessionKey1, int sessionKey2, int serverId)
{
	public static final int MINIMUM_LENGTH = 9;
	
	public static RequestServerLogin read(ByteBuffer in)
	{
		final int sessionKey1 = in.getInt();
		final int sessionKey2 = in.getInt();
		final int serverId = in.get() & 0xFF;
		
		// 22 bytes of unknown meaning, partly the same as the tail of RequestServerList
		skip(in, 22);
		
		return new RequestServerLogin(sessionKey1, sessionKey2, serverId);
	}
	
	public void handle(L2Client client)
	{
		SessionKey sk = client.getSessionKey();
		
		if (LoginConfig.SECURITY_CARD_LOGIN && !client.isCardAuthed())
		{
			client.closeLoginGame(LoginFail.REASON_IGNORE);
			return;
		}
		
		if (!LoginConfig.SHOW_LICENCE || client.hasLoginPair(sessionKey1, sessionKey2))
		{
			WorldPort world = client.logins().world();
			boolean chosenWorldExists = world != null && world.status().serverId() == serverId;
			if (chosenWorldExists)
			{
				// make sure the world handles the info packet
				world.expect(client.getIp());
			}
			// a server id that is not the id of the world is refused like a world under maintenance
			WorldAdmission admission = chosenWorldExists
					? client.logins().admission(client.getAge(), client.getAccessLevel())
					: new WorldAdmission.UnderMaintenance();
			switch (admission)
			{
				case WorldAdmission.Admitted admitted ->
				{
					client.setJoinedGS(true);
					client.sendPacket(new PlayOk(sk));
					client.logins().setAccountLastServerId(client.getAccount(), serverId);
				}
				case WorldAdmission.Full full -> client.closeLoginGame(LoginFail.REASON_TOO_HIGH_TRAFFIC);
				case WorldAdmission.UnderMaintenance maintenance ->
					client.closeLoginGame(LoginFail.REASON_MAINTENANCE_UNDERGOING);
				case WorldAdmission.TooYoung young -> client.closeLoginGame(LoginFail.REASON_AGE_LIMITATION);
			}
		}
		else
		{
			client.closeLoginGame(LoginFail.REASON_ACCESS_FAILED_TRY_AGAIN);
		}
	}
	
	private static void skip(ByteBuffer in, int bytes)
	{
		if (in.remaining() < bytes)
			throw new BufferUnderflowException();
		
		in.position(in.position() + bytes);
	}
}
