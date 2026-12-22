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

/** The access levels of game masters that may not trade, drop or store items; {@code False} bans none. */
public record TransactionBan(boolean enabled, int min, int max)
{
	public static TransactionBan parse(String value)
	{
		String levels = value.trim();
		if (levels.equalsIgnoreCase("false"))
			return new TransactionBan(false, 0, 0);
		String[] range = levels.split(",");
		return new TransactionBan(true, Integer.parseInt(range[0].trim()), Integer.parseInt(range[1].trim()));
	}
	
	public boolean forbids(int accessLevel)
	{
		return enabled && accessLevel >= min && accessLevel <= max;
	}
}
