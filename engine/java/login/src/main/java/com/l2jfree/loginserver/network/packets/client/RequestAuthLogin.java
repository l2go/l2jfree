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

import java.security.GeneralSecurityException;

import javax.crypto.Cipher;

import com.l2jfree.contract.WorldPort;
import com.l2jfree.loginserver.LoginConfig;
import com.l2jfree.loginserver.manager.LoginManager;
import com.l2jfree.loginserver.manager.LoginManager.AuthLoginResult;
import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.loginserver.network.L2Client.LoginClientState;
import com.l2jfree.loginserver.network.packets.server.LoginFail;
import com.l2jfree.loginserver.network.packets.server.LoginOk;
import com.l2jfree.loginserver.network.packets.server.ServerList;
import com.l2jfree.loginserver.services.exception.AccountBannedException;
import com.l2jfree.loginserver.services.exception.AccountWrongPasswordException;
import com.l2jfree.loginserver.services.exception.IPRestrictedException;

/**
 * Format: x 0 (a leading null) x: the rsa encrypted block with the login an
 * password
 */
public record RequestAuthLogin(byte[] raw)
{
	public static final int MINIMUM_LENGTH = 128;
	
	private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(RequestAuthLogin.class);
	
	public static RequestAuthLogin read(ByteBuffer in)
	{
		final byte[] raw = new byte[MINIMUM_LENGTH];
		in.get(raw);
		
		// 47 bytes of unknown meaning, the first three partly the same as in AuthGameGuard
		skip(in, 47);
		
		return new RequestAuthLogin(raw);
	}
	
	public void handle(L2Client client)
	{
		byte[] decrypted = null;
		try
		{
			Cipher rsaCipher = Cipher.getInstance("RSA/ECB/nopadding");
			rsaCipher.init(Cipher.DECRYPT_MODE, client.getRSAPrivateKey());
			decrypted = rsaCipher.doFinal(raw, 0x00, 0x80);
		}
		catch (GeneralSecurityException e)
		{
			LOG.error("runImpl failed", e);
			return;
		}
		
		final String login = new String(decrypted, 0x5E, 14).trim();
		final String user = login.toLowerCase();
		final String password = new String(decrypted, 0x6C, 16).trim();
		
		LoginManager lc = client.logins();
		try
		{
			AuthLoginResult result = lc.tryAuthLogin(user, password, client);
			switch (result)
			{
				case AUTH_SUCCESS:
					client.setAccount(user);
					client.setState(LoginClientState.AUTHED_LOGIN);
					client.setSessionKey(lc.assignSessionKeyToClient(user, client));
					if (client.isDisconnected())
					{
						// the connection went away while this packet ran: nothing will remove the entry later
						lc.removeAuthedLoginClient(user, client);
						break;
					}
					if (LoginConfig.SECURITY_CARD_LOGIN)
						client.sendPacket(new LoginFail(LoginFail.REASON_INVALID_SECURITY_CARD_NO));
					else if (LoginConfig.SHOW_LICENCE)
						client.sendPacket(new LoginOk(client.getSessionKey()));
					else
						client.sendPacket(new ServerList(client));
					break;
				case ALREADY_ON_LS:
					// Only the client that held the account when the refusal was decided. A client that
					// took the slot after that one left keeps the session.
					L2Client oldClient = lc.takeOccupiedLogin(client);
					if (oldClient != null)
					{
						oldClient.closeLogin(LoginFail.REASON_ALREADY_IN_USE);
						lc.removeAuthedLoginClient(user, oldClient);
					}
					client.closeLogin(LoginFail.REASON_ALREADY_IN_USE);
					break;
				case ALREADY_ON_GS:
					if (lc.isAccountInWorld(user))
					{
						client.closeLogin(LoginFail.REASON_ALREADY_IN_USE);
						
						// kick from there
						WorldPort world = lc.world();
						if (world != null)
							world.kick(user);
					}
					break;
				case SYSTEM_ERROR:
				default:
					client.closeLogin(LoginFail.REASON_THERE_IS_A_SYSTEM_ERROR);
					
			}
		}
		// 	InetAddress address = client.getSocket().getInetAddress();
		catch (AccountBannedException e)
		{
			client.closeBanned();
		}
		catch (AccountWrongPasswordException e)
		{
			client.closeLogin(LoginFail.REASON_PASSWORD_INCORRECT);
		}
		catch (IPRestrictedException e)
		{
			client.closeBanned(-1);
		}
	}
	
	private static void skip(ByteBuffer in, int bytes)
	{
		if (in.remaining() < bytes)
			throw new BufferUnderflowException();
		
		in.position(in.position() + bytes);
	}
}
