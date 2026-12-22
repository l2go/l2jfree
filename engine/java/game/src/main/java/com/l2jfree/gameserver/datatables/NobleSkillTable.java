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
package com.l2jfree.gameserver.datatables;

import com.l2jfree.gameserver.WorldServices;
import java.util.ArrayList;

import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * @author -Nemesiss-
 */
public final class NobleSkillTable
{
	private static final Logger _log = LoggerFactory.getLogger(NobleSkillTable.class);
	
	private static final int[] NOBLE_SKILL_IDS = { 325, 326, 327, 1323, 1324, 1325, 1326, 1327 };
	
	/** What one world holds of this class. */
	static final class PerWorld
	{
		final ArrayList<L2Skill> _nobleSkills = new ArrayList<L2Skill>();
		
		PerWorld()
		{
			for (int skillId : NOBLE_SKILL_IDS)
				_nobleSkills.add(SkillTable.getInstance().getInfo(skillId, 1));
			
			_log.info("NobleSkillTable: Initialized.");
		}
	}
	
	/** Fills the table of this world. */
	public static void load()
	{
		worldState();
	}
	
	static PerWorld worldState()
	{
		return WorldServices.current().get(PerWorld.class, PerWorld::new);
	}
	
	public static Iterable<L2Skill> getNobleSkills()
	{
		return worldState()._nobleSkills;
	}
	
	public static boolean isNobleSkill(int skillId)
	{
		return ArrayUtils.contains(NOBLE_SKILL_IDS, skillId);
	}
}
