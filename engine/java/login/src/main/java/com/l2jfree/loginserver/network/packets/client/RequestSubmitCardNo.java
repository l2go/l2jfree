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

import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;

import com.l2jfree.loginserver.LoginConfig;
import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.loginserver.network.packets.server.LoginFail;
import com.l2jfree.loginserver.network.packets.server.LoginOk;
import com.l2jfree.loginserver.network.packets.server.ServerList;

/**
 * Analysis left for better times, since anyway it's too easy to counter as
 * a anti-emulator measure.
 * @author savormix
 */
public record RequestSubmitCardNo(byte[] raw)
{
	public static final int MINIMUM_LENGTH = 151;
	
	private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(RequestSubmitCardNo.class);
	
	public static RequestSubmitCardNo read(ByteBuffer in)
	{
		if (in.remaining() != 151)
			throw new BufferOverflowException();
		
		final byte[] raw = new byte[151];
		in.get(raw);
		return new RequestSubmitCardNo(raw);
	}
	
	public void handle(L2Client client)
	{
		/* This definetly shouldn't be used, since it isn't a RSA crypted block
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
		LOG.debug(HexUtil.printData(decrypted));
		*/
		// The body is not decrypted. Only an exact match of SecurityCardID is accepted, and a
		// blank id matches nothing, so an enabled check no longer lets every 151-byte packet through.
		if (!submittedCardMatches(LoginConfig.SECURITY_CARD_ID))
		{
			client.closeLogin(LoginFail.REASON_INVALID_SECURITY_CARD_NO);
			return;
		}
		client.setCardAuthed(true);
		if (LoginConfig.SHOW_LICENCE)
			client.sendPacket(new LoginOk(client.getSessionKey()));
		else
			client.sendPacket(new ServerList(client));
	}
	
	private boolean submittedCardMatches(String expected)
	{
		if (expected == null || expected.isEmpty())
			return false;
		
		int start = 0;
		int end = raw.length;
		while (start < end && (raw[start] == 0 || raw[start] == ' '))
			start++;
		while (end > start && (raw[end - 1] == 0 || raw[end - 1] == ' '))
			end--;
		if (end - start != expected.length())
			return false;
		
		for (int i = 0; i < expected.length(); i++)
		{
			if (raw[start + i] != expected.charAt(i))
				return false;
		}
		return true;
	}
}
