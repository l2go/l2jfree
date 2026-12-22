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
public record RequestSetPledgeCrest(int length, byte[] data)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestSetPledgeCrest read(PacketReader in)
	{
		int length = in.readD();
		if (length < 0 || length > 256)
			return new RequestSetPledgeCrest(length, data);
		
		byte[] data = new byte[length];
		in.readB(data);
		return new RequestSetPledgeCrest(length, data);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		L2Clan clan = activeChar.getClan();
		if (!L2Clan.checkPrivileges(activeChar, L2Clan.CP_CL_REGISTER_CREST))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		else if (clan.getLevel() < 3)
		{
			session.fail(SystemMessageId.CLAN_LVL_3_NEEDED_TO_SET_CREST);
			return;
		}
		else if (clan.getDissolvingExpiryTime() > 0)
		{
			session.fail(SystemMessageId.CANNOT_SET_CREST_WHILE_DISSOLUTION_IN_PROGRESS);
			return;
		}
		
		if (length < 0 || length > 256)
		{
			session.fail(SystemMessageId.INVALID_INSIGNIA_FORMAT);
			return;
		}
		
		CrestCache crestCache = CrestCache.getInstance();
		
		if (length == 0 || data.length == 0)
		{
			int oldId = clan.getCrestId();
			try
			{
				ClanRepository.getInstance().updateClanCrest(clan.getClanId(), 0);
			}
			catch (Exception e)
			{
				_log.warn("could not clear the crest id:", e);
			}
			crestCache.removePledgeCrest(oldId);
			clan.setCrestId(0);
			clan.setHasCrest(false);
			session.send(SystemMessageId.CLAN_CREST_HAS_BEEN_DELETED);
			
			for (L2Player member : clan.getOnlineMembers(0))
				member.broadcastUserInfo();
		}
		else
		{
			int newId = IdFactory.getInstance().getNextId();
			if (!crestCache.savePledgeCrest(newId, data))
			{
				//all lies, the problem is server-side :D
				session.fail(SystemMessageId.INVALID_INSIGNIA_COLOR);
				_log.warn("Error saving crest of clan:" + clan.getName());
				return;
			}
			
			try
			{
				ClanRepository.getInstance().updateClanCrest(clan.getClanId(), newId);
			}
			catch (Exception e)
			{
				_log.warn("could not update the crest id:", e);
			}
			
			// The clan points at the new crest now, so the old image can go
			if (clan.hasCrest())
				crestCache.removePledgeCrest(clan.getCrestId());
			
			clan.setCrestId(newId);
			clan.setHasCrest(true);
			
			for (L2Player member : clan.getOnlineMembers(0))
				member.broadcastUserInfo();
		}
		
		session.actionFailed();
	}
}
