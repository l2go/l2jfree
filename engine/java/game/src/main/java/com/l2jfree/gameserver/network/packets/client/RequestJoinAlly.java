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

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.AskJoinAlly;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * This class represents a packet sent by the client when a player requests alliance with
 * another clan.
 * 
 */
public record RequestJoinAlly(int objectId)
{
	public static RequestJoinAlly read(PacketReader in)
	{
		int objectId = in.readD();
		return new RequestJoinAlly(objectId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (activeChar.getClan() == null)
		{
			session.fail(SystemMessageId.FEATURE_ONLY_FOR_ALLIANCE_LEADER);
			return;
		}
		
		L2Object obj = null;
		// Get object from target
		if (activeChar.getTargetId() == objectId)
			obj = activeChar.getTarget();
		// Try to get object from world
		if (obj == null)
			obj = L2World.getInstance().getPlayer(objectId);
		
		if (!(obj instanceof L2Player))
		{
			session.fail(SystemMessageId.YOU_HAVE_INVITED_THE_WRONG_TARGET);
			return;
		}
		
		L2Player target = (L2Player)obj;
		if (!L2Clan.checkAllyJoinCondition(activeChar, target) || !activeChar.getRequest().setRequest(target, this))
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		SystemMessage sm = new SystemMessage(SystemMessageId.S2_ALLIANCE_LEADER_OF_S1_REQUESTED_ALLIANCE);
		sm.addString(activeChar.getClan().getAllyName());
		sm.addString(activeChar.getName());
		target.sendPacket(sm);
		target.sendPacket(new AskJoinAlly(activeChar.getObjectId(), activeChar.getClan().getAllyName()));
		session.send(SystemMessageId.YOU_INVITED_FOR_ALLIANCE);
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
