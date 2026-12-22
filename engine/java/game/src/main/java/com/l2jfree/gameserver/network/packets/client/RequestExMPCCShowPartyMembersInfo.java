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
import com.l2jfree.gameserver.model.party.L2Party;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ExMPCCShowPartyMemberInfo;

/**
 * Format:(ch) d
 * @author  Crion/kombat
 */
public record RequestExMPCCShowPartyMembersInfo(int leaderId)
{
	private static final String _C__D0_26_REQUESTMPCCSHOWPARTYMEMBERINFO =
			"[C] D0:26 RequestExMPCCShowPartyMembersInfo";
	
	public static RequestExMPCCShowPartyMembersInfo read(PacketReader in)
	{
		int leaderId = in.readD();
		return new RequestExMPCCShowPartyMembersInfo(leaderId);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		if (player.getParty() == null || player.getParty().getCommandChannel() == null)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		for (L2Party party : player.getParty().getCommandChannel().getPartys())
		{
			if (party.getLeader().getObjectId() == leaderId)
			{
				session.send(new ExMPCCShowPartyMemberInfo(party));
				break;
			}
		}
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
