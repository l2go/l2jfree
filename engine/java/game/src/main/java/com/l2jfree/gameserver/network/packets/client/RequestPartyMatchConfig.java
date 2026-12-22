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
import com.l2jfree.gameserver.instancemanager.PartyRoomManager;
import com.l2jfree.gameserver.model.party.L2Party;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ListPartyWaiting;

/**
 * Sent when a player opens the party matching window.
 * Format:(ch) ddd
 * @author Crion/kombat
 */
public record RequestPartyMatchConfig(int page, int region, boolean allLevels)
{
	public static RequestPartyMatchConfig read(PacketReader in)
	{
		int page = in.readD();
		int region = in.readD(); // 0 to 15, or -1
		boolean allLevels = in.readD() == 1;
		return new RequestPartyMatchConfig(page, region, allLevels);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		L2Party party = player.getParty();
		if (party != null && !party.isLeader(player))
		{
			session.fail(SystemMessageId.CANT_VIEW_PARTY_ROOMS);
			return;
		}
		
		player.setPartyMatchingLevelRestriction(allLevels);
		player.setPartyMatchingRegion(region);
		
		PartyRoomManager.getInstance().addToWaitingList(player);
		session.send(new ListPartyWaiting(player, page));
		
		session.actionFailed();
	}
}
