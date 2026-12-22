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
import com.l2jfree.gameserver.instancemanager.CastleManager;
import com.l2jfree.gameserver.instancemanager.ClanHallManager;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.entity.Castle;
import com.l2jfree.gameserver.model.entity.ClanHall;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SiegeAttackerList;
import com.l2jfree.gameserver.network.packets.server.SiegeDefenderList;

/** [C] a4 RequestJoinSiege */
public record RequestJoinSiege(int siegeableID, int isAttacker, int isJoining)
{
	public static RequestJoinSiege read(PacketReader in)
	{
		int siegeableID = in.readD();
		int isAttacker = in.readD();
		int isJoining = in.readD();
		return new RequestJoinSiege(siegeableID, isAttacker, isJoining);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Clan clan = activeChar.getClan();
		if (clan == null || !L2Clan.checkPrivileges(activeChar, L2Clan.CP_CS_MANAGE_SIEGE))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		ClanHall hideout = null;
		Castle castle = CastleManager.getInstance().getCastleById(siegeableID);
		if (castle == null)
			hideout = ClanHallManager.getInstance().getClanHallById(siegeableID);
		
		if (isJoining == 1 && System.currentTimeMillis() < clan.getDissolvingExpiryTime())
		{
			session.fail(SystemMessageId.CANT_PARTICIPATE_IN_SIEGE_WHILE_DISSOLUTION_IN_PROGRESS);
			return;
		}
		
		if (castle != null)
		{
			if (castle.getSiege().getIsInProgress())
			{
				session.fail(SystemMessageId.NOT_SIEGE_REGISTRATION_TIME2);
				return;
			}
			if (isJoining == 1)
			{
				if (isAttacker == 1)
					castle.getSiege().registerAttacker(activeChar);
				else
					castle.getSiege().registerDefender(activeChar);
			}
			else
				castle.getSiege().removeSiegeClan(activeChar);
			if (isAttacker == 1)
				session.send(new SiegeAttackerList(castle));
			else
				session.send(new SiegeDefenderList(castle));
		}
		else if (hideout != null)
		{
			if (hideout.getSiege().getIsInProgress())
			{
				session.fail(SystemMessageId.NOT_SIEGE_REGISTRATION_TIME2);
				return;
			}
			if (isJoining == 1)
			{
				if (isAttacker == 1)
					hideout.getSiege().registerAttacker(activeChar, false);
				else
					session.send(SystemMessageId.DEFENDER_SIDE_FULL);
			}
			else
				hideout.getSiege().removeSiegeClan(activeChar);
			if (isAttacker == 1)
				session.send(new SiegeAttackerList(hideout));
			else
				session.send(new SiegeDefenderList(hideout));
		}
		
		session.actionFailed();
	}
}
