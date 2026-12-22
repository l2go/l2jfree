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

import com.l2jfree.gameserver.LoginLink;
import com.l2jfree.contract.SessionKey;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.LoginFail;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents the packet that is sent by the client when the server
 * selection is confirmed.
 * 
 * Note for sync: packet structure changed in Epilogue.
 */
public record AuthLogin(String loginName, int playKey1, int playKey2, int loginKey1, int loginKey2)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static AuthLogin read(PacketReader in)
	{
		String loginName = in.readS().toLowerCase();
		int playKey2 = in.readD();
		int playKey1 = in.readD();
		int loginKey1 = in.readD();
		int loginKey2 = in.readD();
		if (Settings.current().server().strictFinal())
			in.skip(16);
		else
			in.skipAll();
		return new AuthLogin(loginName, playKey1, playKey2, loginKey1, loginKey2);
	}
	
	public void handle(Session session)
	{
		if (!session.client().isProtocolOk())
			return;
		
		SessionKey key = new SessionKey(loginKey1, loginKey2, playKey1, playKey2);
		if (_log.isDebugEnabled())
		{
			_log.info("User: " + loginName);
			_log.info("Key: " + key);
		}
		
		L2Client client = session.client();
		// avoid potential exploits
		if (client.getAccountName() == null)
		{
			if (!LoginLink.getInstance().addWaitingClientAndSendRequest(loginName, client, key))
			{
				client.sendPacket(new LoginFail(LoginFail.ACOUNT_ALREADY_IN_USE));
				client.closeNow();
				return;
			}
		}
	}
}
