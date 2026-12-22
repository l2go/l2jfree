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

import com.l2jfree.gameserver.datatables.SkillTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.restriction.AvailableRestriction;
import com.l2jfree.gameserver.model.restriction.ObjectRestrictions;
import com.l2jfree.gameserver.model.skills.L2Skill;
import com.l2jfree.gameserver.model.skills.SkillUsageRequest;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.tools.geometry.Point3D;

/**
 * @author -Wooden-
 */
public record RequestExMagicSkillUseGround(int x, int y, int z, int skillId, boolean ctrlPressed, boolean shiftPressed)
{
	public static RequestExMagicSkillUseGround read(PacketReader in)
	{
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		int skillId = in.readD();
		boolean ctrlPressed = in.readD() != 0;
		boolean shiftPressed = in.readC() != 0;
		return new RequestExMagicSkillUseGround(x, y, z, skillId, ctrlPressed, shiftPressed);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		// removes spawn protection
		activeChar.onActionRequest();
		
		if (ObjectRestrictions.getInstance().checkRestriction(activeChar, AvailableRestriction.PlayerCast))
		{
			activeChar.sendMessage("You cannot cast a skill due to a restriction.");
			return;
		}
		
		// Get the level of the used skill
		int level = activeChar.getSkillLevel(skillId);
		if (level <= 0)
		{
			session.actionFailed();
			return;
		}
		
		// Get the L2Skill template corresponding to the skillID received from the client
		L2Skill skill = SkillTable.getInstance().getInfo(skillId, level);
		
		// Check the validity of the skill
		if (activeChar.canUseMagic(skill))
		{
			activeChar.useMagic(new SkillUsageRequest(skill, ctrlPressed, shiftPressed, new Point3D(x, y, z)));
		}
		else
		{
			session.actionFailed();
		}
	}
}
