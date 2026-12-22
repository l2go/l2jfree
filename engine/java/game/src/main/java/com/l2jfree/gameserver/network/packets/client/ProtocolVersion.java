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

import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.KeyPacket;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents the first packet that is sent by the client to the game server.
 */
public record ProtocolVersion(int version)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static ProtocolVersion read(PacketReader in)
	{
		int version = in.readD();
		/* A block of bytes
		byte[] b = new byte[260];
		in.readB(b);
		_log.info(HexUtil.printData(b));
		*/
		if (Settings.current().server().strictFinal())
			in.skip(260);
		else
			in.skipAll();
		return new ProtocolVersion(version);
	}
	
	public void handle(Session session)
	{
		L2Client client = session.client();
		KeyPacket kp;
		// this packet is never encrypted
		if (version == -2)
		{
			if (_log.isDebugEnabled())
				_log.info("Ping received");
			// this is just a ping attempt from the C2+ client
			client.closeNow();
		}
		else if (version < Settings.current().server().minProtocolRevision())
		{
			_log.info("Client Protocol Revision:" + version + " is too low. only " + Settings.current().server().minProtocolRevision()
					+ " and " + Settings.current().server().maxProtocolRevision() + " are supported. Closing connection.");
			_log.warn("Wrong Protocol Version " + version);
			kp = new KeyPacket(client.enableCrypt(), 0);
			client.sendPacket(kp);
			client.setProtocolOk(false);
		}
		else if (version > Settings.current().server().maxProtocolRevision())
		{
			_log.info("Client Protocol Revision:" + version + " is too high. only " + Settings.current().server().minProtocolRevision()
					+ " and " + Settings.current().server().maxProtocolRevision() + " are supported. Closing connection.");
			_log.warn("Wrong Protocol Version " + version);
			kp = new KeyPacket(client.enableCrypt(), 0);
			client.sendPacket(kp);
			client.setProtocolOk(false);
		}
		else
		{
			if (_log.isDebugEnabled())
				_log.debug("Client Protocol Revision is ok: " + version);
			kp = new KeyPacket(client.enableCrypt(), 1);
			session.send(kp);
			client.setProtocolOk(true);
		}
	}
}
