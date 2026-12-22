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
import com.l2jfree.gameserver.settings.Settings;

/** [C] 8F RequestOustAlly c[s] */
public record RequestOustAlly(String clanName)
{
	public static RequestOustAlly read(PacketReader in)
	{
		String clanName = in.readS();
		return new RequestOustAlly(clanName);
	}
	
	public void handle(Session session)
	{
		if (clanName == null)
			return;
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		L2Clan leaderClan = player.getClan();
		if (leaderClan == null)
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_A_CLAN_MEMBER);
			return;
		}
		else if (leaderClan.getAllyId() == 0)
		{
			session.fail(SystemMessageId.NO_CURRENT_ALLIANCES);
			return;
		}
		else if (!player.isClanLeader() || leaderClan.getClanId() != leaderClan.getAllyId())
		{
			session.fail(SystemMessageId.FEATURE_ONLY_FOR_ALLIANCE_LEADER);
			return;
		}
		
		L2Clan clan = ClanTable.getInstance().getClanByName(clanName);
		if (clan == null)
		{
			session.fail(SystemMessageId.CLAN_DOESNT_EXISTS);
			return;
		}
		else if (clan.getClanId() == leaderClan.getClanId())
		{
			session.fail(SystemMessageId.ALLIANCE_LEADER_CANT_WITHDRAW);
			return;
		}
		else if (clan.getAllyId() != leaderClan.getAllyId())
		{
			session.fail(SystemMessageId.DIFFERENT_ALLIANCE);
			return;
		}
		
		long currentTime = System.currentTimeMillis();
		leaderClan.setAllyPenaltyExpiryTime(currentTime + Settings.current().clans().daysBeforeAcceptNewClanWhenDismissed() * 86400000L,
				L2Clan.PENALTY_TYPE_DISMISS_CLAN);
		leaderClan.updateClanInDB();
		
		clan.setAllyId(0);
		clan.setAllyName(null);
		clan.setAllyCrestId(0);
		clan.setAllyPenaltyExpiryTime(currentTime + Settings.current().clans().daysBeforeJoinAllyWhenDismissed() * 86400000L,
				L2Clan.PENALTY_TYPE_CLAN_DISMISSED);
		clan.updateClanInDB();
		session.send(SystemMessageId.YOU_HAVE_EXPELED_A_CLAN);
		
		session.actionFailed();
		
		for (L2Player member : player.getClan().getOnlineMembers(0))
			member.broadcastUserInfo();
	}
}
