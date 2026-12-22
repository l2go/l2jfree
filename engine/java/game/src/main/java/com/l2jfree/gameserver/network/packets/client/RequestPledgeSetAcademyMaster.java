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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.clan.L2ClanMember;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * Format: (ch) dSS
 * @author  -Wooden-
 * 
 */
public record RequestPledgeSetAcademyMaster(String currPlayerName, int set, String targetPlayerName)
{
	public static RequestPledgeSetAcademyMaster read(PacketReader in)
	{
		int set = in.readD();
		String currPlayerName = in.readS();
		String targetPlayerName = in.readS();
		return new RequestPledgeSetAcademyMaster(currPlayerName, set, targetPlayerName);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Clan clan = activeChar.getClan();
		if (!L2Clan.checkPrivileges(activeChar, L2Clan.CP_CL_APPRENTICE))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		L2ClanMember currentMember = clan.getClanMember(currPlayerName);
		L2ClanMember targetMember = clan.getClanMember(targetPlayerName);
		if (currentMember == null || targetMember == null)
		{
			session.fail(SystemMessageId.TARGET_MUST_BE_IN_CLAN);
			return;
		}
		
		L2ClanMember apprenticeMember, sponsorMember;
		if (currentMember.getSubPledgeType() == L2Clan.SUBUNIT_ACADEMY)
		{
			apprenticeMember = currentMember;
			sponsorMember = targetMember;
		}
		else
		{
			apprenticeMember = targetMember;
			sponsorMember = currentMember;
		}
		
		L2Player apprentice = apprenticeMember.getPlayerInstance();
		L2Player sponsor = sponsorMember.getPlayerInstance();
		
		SystemMessage sm = null;
		if (set == 0)
		{
			// test: do we get the current sponsor & apprentice from this packet or no?
			if (apprentice != null)
				apprentice.setSponsor(0);
			else
				// offline
				apprenticeMember.initApprenticeAndSponsor(0, 0);
			
			if (sponsor != null)
				sponsor.setApprentice(0);
			else
				// offline
				sponsorMember.initApprenticeAndSponsor(0, 0);
			
			apprenticeMember.saveApprenticeAndSponsor(0, 0);
			sponsorMember.saveApprenticeAndSponsor(0, 0);
			
			sm = new SystemMessage(SystemMessageId.S2_CLAN_MEMBER_C1_S_APPRENTICE_HAS_BEEN_REMOVED);
		}
		else
		{
			if (apprenticeMember.getSponsor() != 0 || sponsorMember.getApprentice() != 0
					|| apprenticeMember.getApprentice() != 0 || sponsorMember.getSponsor() != 0)
			{
				activeChar.sendMessage("Remove previous connections first.");
				return;
			}
			if (apprentice != null)
				apprentice.setSponsor(sponsorMember.getObjectId());
			else
				// offline
				apprenticeMember.initApprenticeAndSponsor(0, sponsorMember.getObjectId());
			
			if (sponsor != null)
				sponsor.setApprentice(apprenticeMember.getObjectId());
			else
				// offline
				sponsorMember.initApprenticeAndSponsor(apprenticeMember.getObjectId(), 0);
			
			// saving to database even if online, since both must match
			apprenticeMember.saveApprenticeAndSponsor(0, sponsorMember.getObjectId());
			sponsorMember.saveApprenticeAndSponsor(apprenticeMember.getObjectId(), 0);
			
			sm = new SystemMessage(SystemMessageId.S2_HAS_BEEN_DESIGNATED_AS_APPRENTICE_OF_CLAN_MEMBER_S1);
		}
		sm.addString(sponsorMember.getName());
		sm.addString(apprenticeMember.getName());
		if (sponsor != activeChar && sponsor != apprentice)
			activeChar.sendPacket(sm);
		if (sponsor != null)
			sponsor.sendPacket(sm);
		if (apprentice != null)
			apprentice.sendPacket(sm);
	}
}
