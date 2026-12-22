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

import com.l2jfree.gameserver.cache.CrestCache;
import com.l2jfree.gameserver.datatables.ClanTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.idfactory.IdFactory;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.persistence.clan.ClanRepository;

/**
 * This class ...
 * 
 */
public record RequestSetAllyCrest(int length, byte[] data)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestSetAllyCrest read(PacketReader in)
	{
		int length = in.readD();
		if (length < 0 || length > 192)
			return new RequestSetAllyCrest(length, data);
		
		byte[] data = new byte[length];
		in.readB(data);
		return new RequestSetAllyCrest(length, data);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Clan clan = ClanTable.getInstance().getClan(activeChar.getAllyId());
		
		if (clan == null || !activeChar.isClanLeader() || activeChar.getClanId() != clan.getClanId())
		{
			session.fail(SystemMessageId.FEATURE_ONLY_FOR_ALLIANCE_LEADER);
			return;
		}
		
		if (length < 0 || length > 192)
		{
			session.fail(SystemMessageId.INVALID_INSIGNIA_FORMAT);
			return;
		}
		
		CrestCache crestCache = CrestCache.getInstance();
		
		int newId = IdFactory.getInstance().getNextId();
		
		if (!crestCache.saveAllyCrest(newId, data))
		{
			//all lies, the problem is server-side :D
			session.fail(SystemMessageId.INVALID_INSIGNIA_COLOR);
			_log.info("Error saving alliance crest: " + clan.getAllyName());
			return;
		}
		
		try
		{
			// Every clan of the alliance shows the new crest
			ClanRepository.getInstance().updateAllianceCrest(clan.getAllyId(), newId);
		}
		catch (Exception e)
		{
			_log.warn("could not update the ally crest id:", e);
		}
		
		// The clans point at the new crest now, so the old image can go
		if (clan.getAllyCrestId() != 0)
			crestCache.removeAllyCrest(clan.getAllyCrestId());
		
		for (L2Clan c : ClanTable.getInstance().getClans())
		{
			if (c.getAllyId() == activeChar.getAllyId())
			{
				c.setAllyCrestId(newId);
				for (L2Player member : c.getOnlineMembers(0))
					member.broadcastUserInfo();
			}
		}
		
		session.actionFailed();
	}
}
