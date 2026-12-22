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
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet that is sent when an object is "selected"/targeted and
 * <LI>Target is auto-attackable (sword icon when hovering)</LI>
 * <LI>Target is attackable and CTRL key is hold</LI><BR>
 * and a player clicks on that object or uses the attack action.<BR><BR>
 * The coordinates sent are used to check Geodata, but to avoid any exploits
 * the check is done using server-side character's coordinates.
 * 
 */
public record AttackRequest(int objectId)
{
	public static AttackRequest read(PacketReader in)
	{
		int objectId = in.readD();
		/*_originX	= */in.readD();
		/*_originY	= */in.readD();
		/*_originZ	= */in.readD();
		/*_shift	= (in.readC() == 1);*/in.readC();
		return new AttackRequest(objectId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		// prevent target jumping
		if (activeChar.getLastTargetId() == objectId
				&& activeChar.getLastTargetTime() > (System.currentTimeMillis() - Settings.current().options().cannotRetargetFor()))
		{
			session.actionFailed();
			return;
		}
		
		// removes spawn protection
		activeChar.onActionRequest();
		
		final L2Object target;
		if (activeChar.getTargetId() == objectId)
			target = activeChar.getTarget();
		else
			target = L2World.getInstance().findObject(objectId);
		
		if (target == null)
		{
			session.actionFailed();
			return;
		}
		else if (target instanceof L2Player)
		{
			L2Player tgt = (L2Player)target;
			if (tgt.getAppearance().isInvisible() && !activeChar.isGM())
			{
				session.actionFailed();
				return;
			}
		}
		
		if (!activeChar.isSameInstance(target))
		{
			session.actionFailed();
			return;
		}
		
		if (activeChar.getTarget() != target)
			target.onAction(activeChar);
		else if ((target.getObjectId() != activeChar.getObjectId()) && activeChar.getPrivateStoreType() == 0
				&& activeChar.getActiveRequester() == null)
			target.onForcedAttack(activeChar);
		
		// actually AF is sent after moving to target, just before auto attack starts
		session.actionFailed();
	}
}
