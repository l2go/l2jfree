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
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/** [C] 51 RequestSurrenderPledgeWar */
public record RequestSurrenderPledgeWar(String pledgeName)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestSurrenderPledgeWar read(PacketReader in)
	{
		String pledgeName = in.readS();
		return new RequestSurrenderPledgeWar(pledgeName);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		L2Clan clan = activeChar.getClan();
		if (clan == null)
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_A_CLAN_MEMBER);
			return;
		}
		
		L2Clan warClan = ClanTable.getInstance().getClanByName(pledgeName);
		if (warClan == null)
		{
			session.fail(SystemMessageId.CLAN_DOESNT_EXISTS);
			return;
		}
		
		_log.info("RequestSurrenderPledgeWar by " + clan.getName() + " with " + pledgeName);
		
		if (!clan.isAtWarWith(warClan.getClanId()))
		{
			session.fail(new SystemMessage(SystemMessageId.NO_CLAN_WAR_AGAINST_CLAN_S1).addString(warClan.getName()));
			return;
		}
		
		SystemMessage msg = new SystemMessage(SystemMessageId.YOU_HAVE_SURRENDERED_TO_THE_S1_CLAN);
		msg.addString(pledgeName);
		session.send(msg);
		activeChar.deathPenalty(false, false, false);
		ClanTable.getInstance().deleteclanswars(clan.getClanId(), warClan.getClanId());
		
		session.actionFailed();
		
		/*L2Player leader = L2World.getInstance().getPlayer(clan.getLeaderName());
		if(leader != null && leader.isOnline() == 0)
		{
		   _activeChar.sendMessage("Clan leader isn't online.");
		    _activeChar.sendPacket(new ActionFailed());
		    return;
		}
		
		if (leader.isTransactionInProgress())
		{
		    SystemMessage sm = new SystemMessage(SystemMessageId.S1_IS_BUSY_TRY_LATER);
		    sm.addString(leader.getName());
		    _activeChar.sendPacket(sm);
		    return;
		}
		
		leader.setTransactionRequester(player);
		_activeChar.setTransactionRequester(leader);
		leader.sendPacket(new SurrenderPledgeWar(_clan.getName(),_activeChar.getName()));*/
	}
}
