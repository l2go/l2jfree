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

import com.l2jfree.gameserver.datatables.ClanTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.settings.Settings;

/** [C] 03 RequestStartPledgewar c[s] */
public record RequestStartPledgeWar(String pledgeName)
{
	public static RequestStartPledgeWar read(PacketReader in)
	{
		String pledgeName = in.readS();
		return new RequestStartPledgeWar(pledgeName);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		L2Clan clan = player.getClan();
		if (!L2Clan.checkPrivileges(player, L2Clan.CP_CL_PLEDGE_WAR))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		else if (clan.getLevel() < 3 || clan.getMembersCount() < Settings.current().clans().altClanMembersForWar())
		{
			session.fail(SystemMessageId.CLAN_WAR_DECLARED_IF_CLAN_LVL3_OR_15_MEMBER);
			return;
		}
		
		L2Clan warClan = ClanTable.getInstance().getClanByName(pledgeName);
		if (warClan == null)
		{
			session.fail(SystemMessageId.CLAN_WAR_CANNOT_DECLARED_CLAN_NOT_EXIST);
			return;
		}
		else if (clan.getAllyId() != 0 && clan.getAllyId() == warClan.getAllyId())
		{
			session.fail(SystemMessageId.CLAN_WAR_AGAINST_A_ALLIED_CLAN_NOT_WORK);
			return;
		}
		else if (warClan.getLevel() < 3 || warClan.getMembersCount() < Settings.current().clans().altClanMembersForWar())
		{
			SystemMessage sm =
					new SystemMessage(SystemMessageId.S1_CANNOT_DECLARE_WAR_TOO_LOW_LEVEL_OR_NOT_ENOUGH_MEMBERS);
			sm.addString(warClan.getName());
			session.fail(sm);
			return;
		}
		else if (warClan.getDissolvingExpiryTime() > 0)
		{
			session.fail(SystemMessageId.NO_CLAN_WAR_AGAINST_DISSOLVING_CLAN);
			return;
		}
		else if (clan.isAtWarWith(warClan.getClanId()))
		{
			session.actionFailed();
			return;
		}
		
		
		//        L2Player leader = L2World.getInstance().getPlayer(clan.getLeaderName());
		
		
		
		//            SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_BUSY_TRY_LATER);
		
		//            SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_BUSY_TRY_LATER);
		
		ClanTable.getInstance().storeclanswars(clan.getClanId(), warClan.getClanId());
		
		session.actionFailed();
	}
}
