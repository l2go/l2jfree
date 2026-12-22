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

/**
 * Packet used to create a party room/update existing room's info.
 * Format:(c) ddddds
 * @author Crion/kombat (format)
 * @author Myzreal (implementation)
 */
public record RequestPartyMatchList(int lootDist, int maxMembers, int minLevel, int maxLevel, int roomId, String roomTitle)
{
	public static RequestPartyMatchList read(PacketReader in)
	{
		int roomId = in.readD();
		int maxMembers = in.readD();
		int minLevel = in.readD();
		int maxLevel = in.readD();
		int lootDist = in.readD();
		String roomTitle = in.readS();
		return new RequestPartyMatchList(lootDist, maxMembers, minLevel, maxLevel, roomId, roomTitle);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		L2Party party = activeChar.getParty();
		if (party != null && !party.isLeader(activeChar))
		{
			session.actionFailed();
			return;
		}
		
		L2PartyRoom room = activeChar.getPartyRoom();
		if (room == null)
		{
			PartyRoomManager.getInstance().createRoom(activeChar, minLevel, maxLevel, maxMembers, lootDist,
					roomTitle);
			session.send(SystemMessageId.PARTY_ROOM_CREATED);
		}
		else if (room.getId() == roomId)
		{
			room.setLootDist(lootDist);
			room.setMaxMembers(maxMembers);
			room.setMinLevel(minLevel);
			room.setMaxLevel(maxLevel);
			room.setTitle(roomTitle);
			room.updateRoomStatus(false);
			room.broadcastPacket(SystemMessageId.PARTY_ROOM_REVISED.getSystemMessage());
		}
		
		session.actionFailed();
	}
}
