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
import com.l2jfree.gameserver.instancemanager.CastleManager;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.entity.Castle;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.SiegeDefenderList;

/**
 * This class represents a packet sent by the client when a player clicks the "Approve"
 * button in the siege defender list
 * 
 */
public record RequestConfirmSiegeWaitingList(int approved, int castleId, int clanId)
{
	public static RequestConfirmSiegeWaitingList read(PacketReader in)
	{
		int castleId = in.readD();
		int clanId = in.readD();
		int approved = in.readD();
		return new RequestConfirmSiegeWaitingList(approved, castleId, clanId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Clan clan = ClanTable.getInstance().getClan(clanId);
		// Check if the player has a clan
		if (clan == null || !L2Clan.checkPrivileges(activeChar, L2Clan.CP_CS_MANAGE_SIEGE))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		Castle castle = CastleManager.getInstance().getCastleById(castleId);
		if (castle == null)
		{
			session.fail(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
			return;
		}
		// Check if leader of the clan who owns the castle?
		else if (castle.getOwnerId() != activeChar.getClanId())
		{
			session.actionFailed();
			return;
		}
		
		if (!castle.getSiege().getIsRegistrationOver())
		{
			if (approved == 1)
			{
				if (!castle.getSiege().checkIsDefenderWaiting(clan))
				{
					session.send(ActionFailed.STATIC_PACKET);
					return;
				}
				else
					castle.getSiege().approveSiegeDefenderClan(clanId);
			}
			else
			{
				if ((castle.getSiege().checkIsDefenderWaiting(clan)) || (castle.getSiege().checkIsDefender(clan)))
					castle.getSiege().removeSiegeClan(clanId);
			}
		}
		else
		{
			session.fail(SystemMessageId.NOT_SIEGE_REGISTRATION_TIME1);
			return;
		}
		
		//Update the defender list
		session.send(new SiegeDefenderList(castle));
		session.actionFailed();
	}
}
