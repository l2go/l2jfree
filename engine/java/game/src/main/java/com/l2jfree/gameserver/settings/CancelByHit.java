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

/** What a hit cancels: {@code bow}, {@code cast}, {@code all} or nothing. */
public record CancelByHit(boolean bow, boolean cast)
{
	public static CancelByHit parse(String value)
	{
		String what = value.trim();
		boolean all = what.equalsIgnoreCase("all");
		return new CancelByHit(all || what.equalsIgnoreCase("bow"), all || what.equalsIgnoreCase("cast"));
	}
}
