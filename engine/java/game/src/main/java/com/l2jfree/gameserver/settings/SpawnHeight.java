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

import java.util.Locale;

/** Whose spawn height is taken from the geodata. */
public record SpawnHeight(boolean everyone, boolean townNpcs, boolean monsters)
{
	/** {@code ALL}, {@code TOWN}, {@code MONSTER} or {@code NONE}, in any case. */
	public static SpawnHeight parse(String value)
	{
		return switch (value.toUpperCase(Locale.ROOT))
		{
			case "ALL" -> new SpawnHeight(true, false, false);
			case "TOWN" -> new SpawnHeight(false, true, false);
			case "MONSTER" -> new SpawnHeight(false, false, true);
			case "NONE" -> new SpawnHeight(false, false, false);
			default -> throw new IllegalArgumentException("GeoCorrectZ is not ALL, TOWN, MONSTER or NONE: " + value);
		};
	}
}
