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
import com.l2jfree.gameserver.model.party.L2PartyRoom;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] D0:0B RequestWithdrawPartyRoom ch[dd] */
public record RequestWithdrawPartyRoom(int roomId)
{
	//private int					_unk;
	
	public static RequestWithdrawPartyRoom read(PacketReader in)
	{
		int roomId = in.readD();
		/*_unk = */in.readD();
		return new RequestWithdrawPartyRoom(roomId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		L2Party party = activeChar.getParty();
		if (party != null && party.isInDimensionalRift()
				&& !party.getDimensionalRift().getRevivedAtWaitingRoom().contains(activeChar))
		{
			session.fail(SystemMessageId.COULD_NOT_LEAVE_PARTY);
			return;
		}
		
		L2PartyRoom room = activeChar.getPartyRoom();
		if (room != null && room.getId() == roomId)
		{
			if (room.getLeader() == activeChar)
				PartyRoomManager.getInstance().removeRoom(roomId);
			else if (party != null)
				party.removePartyMember(activeChar, false);
			else
				room.removeMember(activeChar, false);
		}
	}
}
