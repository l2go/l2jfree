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

import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * This class represents a packet that is sent by the client clicking an object
 * (also clicking on a "selected"/targeted object).
 * Client also sends this packet after successful /nexttarget.
 */
public record Action(int objectId, boolean shift)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	//	private int					_originX;
	//	private int					_originY;
	//	private int					_originZ;
	
	public static Action read(PacketReader in)
	{
		int objectId = in.readD(); // Target object Identifier
		/*_originX =*/in.readD();
		/*_originY =*/in.readD();
		/*_originZ =*/in.readD();
		boolean shift = (in.readC() == 1);
		return new Action(objectId, shift);
	}
	
	public void handle(Session session)
	{
		if (_log.isDebugEnabled())
		{
			_log.debug("Action shift: " + shift);
			_log.debug("ObjectID: " + objectId);
		}
		
		// Get the current L2Player of the player
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		if (activeChar.inObserverMode())
		{
			session.fail(SystemMessageId.OBSERVERS_CANNOT_PARTICIPATE);
			return;
		}
		
		final L2Object obj;
		// Get object from target
		if (activeChar.getTargetId() == objectId)
		{
			obj = activeChar.getTarget();
			// removes spawn protection
			activeChar.onActionRequest();
		}
		else
			obj = L2World.getInstance().findObject(objectId);
		
		if (obj == null)
		{
			// pressing e.g. pickup many times quickly would get you here
			session.actionFailed();
			return;
		}
		else if (obj instanceof L2Player)
		{
			L2Player target = (L2Player)obj;
			if (target.getAppearance().isInvisible() && !activeChar.isGM())
			{
				session.actionFailed();
				return;
			}
		}
		
		if (!activeChar.isSameInstance(obj))
		{
			session.actionFailed();
			return;
		}
		
		if (activeChar.getActiveRequester() == null)
		{
			L2Creature target = obj.getActingCharacter();
			if (!shift || (target != null && target.isAlikeDead() && !activeChar.isGM()))
				obj.onAction(activeChar);
			else
				obj.onActionShift(activeChar);
		}
		
		session.actionFailed();
	}
}
