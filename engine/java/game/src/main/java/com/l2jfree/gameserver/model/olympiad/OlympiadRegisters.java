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
package com.l2jfree.gameserver.model.olympiad;

import java.util.List;
import java.util.Map;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.templates.StatsSet;

/** Who of one world is a noble and who waits for a match. */
final class OlympiadRegisters
{
	Map<Integer, StatsSet> _nobles;
	List<L2Player> _nonClassBasedRegisters;
	Map<Integer, List<L2Player>> _classBasedRegisters;
	
	static OlympiadRegisters current()
	{
		return WorldServices.current().get(OlympiadRegisters.class, OlympiadRegisters::new);
	}
}
