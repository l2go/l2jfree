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
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.model.L2CharPosition;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.IllegalPlayerAction;
import com.l2jfree.gameserver.util.Util;

/** [C] 01 MoveBackwardToLoc */
public record MoveBackwardToLocation(int targetX, int targetY, int targetZ, int moveMovement)
{
	public static MoveBackwardToLocation read(PacketReader in)
	{
		int targetX = in.readD();
		int targetY = in.readD();
		int targetZ = in.readD();
		/*_originX = */in.readD();
		/*_originY = */in.readD();
		/*_originZ = */in.readD();
		
		// is 0 if cursor keys are used, 1 if mouse is used, -1 if the client did not say
		int moveMovement = in.getAvaliableBytes() < 4 ? -1 : in.readD();
		return new MoveBackwardToLocation(targetX, targetY, targetZ, moveMovement);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		// removes spawn protection
		activeChar.onActionRequest();
		
		int movement = moveMovement;
		if (movement == -1)
		{
			if (Settings.current().options().autoBanClientEmulators())
			{
				Util.handleIllegalPlayerAction(activeChar, "Bot usage for movement! " + activeChar,
						IllegalPlayerAction.PUNISH_KICKBAN);
				session.actionFailed();
				return;
			}
			else
				movement = 1;
		}
		
		// Correcting targetZ from floor level to head level (?)
		// Client is giving floor level as targetZ but that floor level doesn't
		// match our current geodata and teleport coords as good as head level!
		// L2J uses floor, not head level as char coordinates. This is some
		// sort of incompatibility fix.
		// Validate position packets sends head level.
		final int destinationZ = (int)(targetZ + activeChar.getTemplate().getCollisionHeight());
		
		int curX = activeChar.getX();
		int curY = activeChar.getY();
		//int curZ = activeChar.getZ();
		
		
		if (activeChar.getTeleMode() > 0)
		{
			if (activeChar.getTeleMode() == 1)
				activeChar.setTeleMode(0);
			session.actionFailed();
			activeChar.teleToLocation(targetX, targetY, destinationZ, false);
			return;
		}
		
		if (activeChar.isAlikeDead())
		{
			session.actionFailed();
			return;
		}
		
		if (movement == 0 && Settings.current().geodata().geoData() == 0) // cursor movement without geodata movement check is disabled
		{
			session.actionFailed();
		}
		else
		{
			double dx = targetX - curX;
			double dy = targetY - curY;
			
			// Can't move if character is confused, or trying to move a huge distance
			if (activeChar.isOutOfControl() || ((dx * dx + dy * dy) > 98010000)) // 9900*9900
			{
				session.actionFailed();
				return;
			}
			
			activeChar.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO,
					new L2CharPosition(targetX, targetY, destinationZ, 0));
			session.actionFailed();
		}
	}
}
