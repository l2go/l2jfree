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

import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.clan.L2ClanMember;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.PledgeReceivePowerInfo;

/**
 * This class ...
 * 
 */
public record RequestPledgeMemberPowerInfo(int unk1, String target)
{
	@SuppressWarnings("unused")
	
	public static RequestPledgeMemberPowerInfo read(PacketReader in)
	{
		int unk1 = in.readD();
		String target = in.readS();
		return new RequestPledgeMemberPowerInfo(unk1, target);
	}
	
	public void handle(Session session)
	{
		L2Clan clan = session.client().getActiveChar().getClan();
		if (clan != null)
		{
			L2ClanMember cm = clan.getClanMember(target);
			if (cm != null && cm.isOnline())
			{
				session.client().getActiveChar().sendPacket(new PledgeReceivePowerInfo(cm));
			}
		}
	}
	
	/* (non-Javadoc)
	 * @see com.l2jfree.gameserver.clientpackets.ClientBasePacket#getType()
	 */
}
