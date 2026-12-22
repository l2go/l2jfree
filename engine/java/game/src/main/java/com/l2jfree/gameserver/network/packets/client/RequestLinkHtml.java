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
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.NpcLinkHtmlMessage;
import com.l2jfree.gameserver.util.Util;

/**
 * Lets drink to code!
 * 
 * @author zabbix
 */
public record RequestLinkHtml(String link)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final String REQUESTLINKHTML__C__20 = "[C] 20 RequestLinkHtml";
	
	public static RequestLinkHtml read(PacketReader in)
	{
		String link = in.readS();
		return new RequestLinkHtml(link);
	}
	
	public void handle(Session session)
	{
		L2Player actor = session.client().getActiveChar();
		if (actor == null)
			return;
		
		if (link.contains("..") || !link.contains(".htm"))
		{
			Util.handleIllegalPlayerAction(actor, "[RequestLinkHtml] hack by " + actor.getName()
					+ "? link contains prohibited characters: '" + link + "', skipped");
			return;
		}
		
		try
		{
			String filename = "data/html/" + link;
			NpcLinkHtmlMessage msg = new NpcLinkHtmlMessage();
			msg.setFile(filename);
			session.send(msg);
		}
		catch (Exception e)
		{
			_log.warn("Bad RequestLinkHtml: ", e);
		}
	}
}
