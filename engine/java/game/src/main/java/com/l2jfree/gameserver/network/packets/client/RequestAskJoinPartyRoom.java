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

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.party.L2PartyRoom;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExAskJoinPartyRoom;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * Format: (ch) S
 * @author -Wooden- (format)
 * @author Myzreal (implementation)
 */
public record RequestAskJoinPartyRoom(String name)
{
	public static RequestAskJoinPartyRoom read(PacketReader in)
	{
		String name = in.readS();
		return new RequestAskJoinPartyRoom(name);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.PC_ITERACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		L2PartyRoom room = activeChar.getPartyRoom();
		L2Player target = L2World.getInstance().getPlayer(name);
		if (target == null || target == activeChar || room == null)
		{
			session.actionFailed();
			return;
		}
		else if (target.getPartyRoom() != null)
		{
			session.fail(new SystemMessage(SystemMessageId.C1_NOT_MEET_CONDITIONS_FOR_PARTY_ROOM).addString(name));
			return;
		}
		else if (activeChar != room.getLeader())
		{
			session.fail(SystemMessageId.ONLY_ROOM_LEADER_CAN_INVITE);
			return;
		}
		else if (room.getMemberCount() >= room.getMaxMembers())
		{
			session.fail(SystemMessageId.PARTY_ROOM_FULL);
			return;
		}
		else if (activeChar.isProcessingRequest())
		{
			session.fail(SystemMessageId.WAITING_FOR_ANOTHER_REPLY);
			return;
		}
		else if (target.isProcessingRequest())
		{
			session.fail(new SystemMessage(SystemMessageId.C1_IS_BUSY_TRY_LATER).addString(name));
			return;
		}
		
		activeChar.onTransactionRequest(target);
		target.sendPacket(new SystemMessage(SystemMessageId.C1_INVITED_YOU_TO_PARTY_ROOM).addPcName(activeChar));
		target.sendPacket(new ExAskJoinPartyRoom(activeChar.getName()));
		
		session.actionFailed();
	}
}
