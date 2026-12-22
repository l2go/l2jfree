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

import org.jspecify.annotations.Nullable;

/** A number of a settings file that has to be above zero. */
public final class Positive
{
	private Positive()
	{
	}
	
	/** The number, or the fallback for a missing one and for zero or less. */
	public static int or(@Nullable String value, int fallback)
	{
		int number = value == null ? fallback : Integer.parseInt(value);
		return number > 0 ? number : fallback;
	}
}
