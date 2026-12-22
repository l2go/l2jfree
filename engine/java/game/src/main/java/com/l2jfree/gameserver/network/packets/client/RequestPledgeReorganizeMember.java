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
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * Format: (ch) dSdS
 * @author  -Wooden-
 */
public record RequestPledgeReorganizeMember(int isMemberSelected, String memberName, int newPledgeType, String selectedMember)
{
	public static RequestPledgeReorganizeMember read(PacketReader in)
	{
		int isMemberSelected = in.readD();
		String memberName = in.readS();
		int newPledgeType = in.readD();
		String selectedMember = in.readS();
		return new RequestPledgeReorganizeMember(isMemberSelected, memberName, newPledgeType, selectedMember);
	}
	
	public void handle(Session session)
	{
		if (isMemberSelected == 0)
			return;
		
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		//do we need powers to do that??
		L2Clan clan = activeChar.getClan();
		if (clan == null)
			return;
		L2ClanMember member1 = clan.getClanMember(memberName);
		L2ClanMember member2 = clan.getClanMember(selectedMember);
		if (member1 == null || member2 == null)
			return;
		int oldPledgeType = member1.getSubPledgeType();
		if (oldPledgeType == newPledgeType)
			return;
		member1.setSubPledgeType(newPledgeType);
		member2.setSubPledgeType(oldPledgeType);
		clan.broadcastClanStatus();
	}
	
	/**
	 * @see com.l2jfree.gameserver.network.BasePacket#getType()
	 */
}
