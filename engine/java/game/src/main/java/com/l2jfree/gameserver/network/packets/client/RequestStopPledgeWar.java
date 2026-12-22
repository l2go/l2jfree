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
import com.l2jfree.gameserver.model.clan.L2ClanMember;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.taskmanager.AttackStanceTaskManager;

/** [C] 4F RequestStopPledgeWar */
public record RequestStopPledgeWar(String pledgeName)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestStopPledgeWar read(PacketReader in)
	{
		String pledgeName = in.readS();
		return new RequestStopPledgeWar(pledgeName);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		L2Clan clan = player.getClan();
		if (clan == null)
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_A_CLAN_MEMBER);
			return;
		}
		else if (!L2Clan.checkPrivileges(player, L2Clan.CP_CL_PLEDGE_WAR))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		L2Clan warClan = ClanTable.getInstance().getClanByName(pledgeName);
		if (warClan == null)
		{
			session.fail(SystemMessageId.CLAN_DOESNT_EXISTS);
			return;
		}
		else if (!clan.isAtWarWith(warClan.getClanId()))
		{
			session.fail(new SystemMessage(SystemMessageId.NO_CLAN_WAR_AGAINST_CLAN_S1).addString(warClan.getName()));
			return;
		}
		
		for (L2ClanMember member : clan.getMembers())
		{
			if (member == null || member.getPlayerInstance() == null)
				continue;
			if (AttackStanceTaskManager.getInstance().getAttackStanceTask(member.getPlayerInstance()))
			{
				session.fail(SystemMessageId.CANT_STOP_CLAN_WAR_WHILE_IN_COMBAT);
				return;
			}
		}
		
		//_log.info("RequestStopPledgeWar: By leader: " + playerClan.getLeaderName() + " of clan: "
		//	+ playerClan.getName() + " to clan: " + pledgeName);
		
		//        L2Player leader = L2World.getInstance().getPlayer(clan.getLeaderName());
		
		//            SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_BUSY_TRY_LATER);
		
		ClanTable.getInstance().deleteclanswars(clan.getClanId(), warClan.getClanId());
		
		session.actionFailed();
	}
}
