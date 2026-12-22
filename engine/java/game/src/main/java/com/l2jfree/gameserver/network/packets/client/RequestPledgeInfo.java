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

import com.l2jfree.gameserver.datatables.ClanTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.PledgeInfo;

/**
 * This class ...
 * 
 */
public record RequestPledgeInfo(int clanId)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	/**
	 * packet type id 0x66
	 * format:		cd
	 * @param rawPacket
	 */
	public static RequestPledgeInfo read(PacketReader in)
	{
		int clanId = in.readD();
		return new RequestPledgeInfo(clanId);
	}
	
	public void handle(Session session)
	{
		if (_log.isDebugEnabled())
			_log.debug("infos for clan " + clanId + " requested");
		
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Clan clan = ClanTable.getInstance().getClan(clanId);
		if (clan == null)
		{
			_log.warn("Clan data for clanId " + clanId + " is missing for player " + activeChar.getName());
			return; // we have no clan data ?!? should not happen
		}
		
		activeChar.sendPacket(new PledgeInfo(clan));
	}
	
	/* (non-Javadoc)
	 * @see com.l2jfree.gameserver.clientpackets.ClientBasePacket#getType()
	 */
}
