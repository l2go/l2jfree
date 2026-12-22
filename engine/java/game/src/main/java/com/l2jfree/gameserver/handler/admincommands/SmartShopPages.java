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
package com.l2jfree.gameserver.handler.admincommands;

import java.util.List;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.model.skills.L2Skill;

/** What the smart shop of one world holds between two commands. */
final class SmartShopPages
{
	List<Integer> smartList;
	List<Boolean> questList;
	List<Integer> gradeList;
	List<L2Skill> skillsWithItems;
	int itemsStart = 0, itemsEnd = -1, weapnStart = -1, weapnEnd = -1, armorStart = -1, armorEnd = -1;
	int _itemsPerView = 9;
	
	static SmartShopPages current()
	{
		return WorldServices.current().get(SmartShopPages.class, SmartShopPages::new);
	}
}
