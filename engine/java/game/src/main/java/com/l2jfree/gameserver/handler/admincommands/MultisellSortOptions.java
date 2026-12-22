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

import com.l2jfree.gameserver.WorldServices;

/** How the next multisell lists of one world are generated. */
final class MultisellSortOptions
{
	boolean MULTISELL_GENERATE_OUTPUT_TEXT = true;
	boolean MULTISELL_BREAK_PROCESS = false;
	boolean PROCESS_IS_RUNNING = false;
	boolean MULTISELL_GENERATE_JUNKLIST = false;
	boolean MULTISELL_GENERATE_MERCENARYLIST = false;
	boolean MULTISELL_GENERATE_MONSTERONLY = false;
	boolean MULTISELL_GENERATE_CLEAN_DIRECTORY = false;
	int DEFAULT_GM_SHOP_PRICE_MULTIPLIER = 2;
	boolean MULTISELL_GENERATE_UNKNOWN = true;
	boolean MULTISELL_ID_SORT = false;
	boolean MULTISELL_GENERATE_SPECIAL_GEAR_LIST = false;
	boolean MULTISELL_GENERATE_SEEDLIST = false;
	boolean MULTISELL_GENERATE_HERBLIST = false;
	boolean MULTISELL_GENERATE_FISHLIST = false;
	int DEFAULT_SPACES_BETWEEN_MULTISELL_LIST_ITEMS = 10;
	
	static MultisellSortOptions current()
	{
		return WorldServices.current().get(MultisellSortOptions.class, MultisellSortOptions::new);
	}
}
