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
package com.l2jfree.gameserver.settings;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** A comma-separated list of item or NPC ids of a settings file, as the set that the game asks for membership. */
public final class ItemIds
{
	private ItemIds()
	{
	}
	
	/** The ids in any order; spaces and empty entries are skipped, anything else stops the load. */
	public static Set<Integer> parse(String list)
	{
		return Arrays.stream(list.split(",")).map(String::trim).filter(id -> !id.isEmpty()).map(Integer::valueOf)
				.collect(Collectors.toUnmodifiableSet());
	}
}
