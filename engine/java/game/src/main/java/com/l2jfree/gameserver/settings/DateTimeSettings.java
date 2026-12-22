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

import com.l2jfree.config.L2Properties;

/** The settings of {@code datetime.properties}. A missing key has the default of {@link #from}. */
public record DateTimeSettings(
		boolean saveDate,
		int sunSet,
		int sunRise,
		int timeMulti,
		int moveDelay)
{
	public static DateTimeSettings from(L2Properties properties)
	{
		return new DateTimeSettings(
				Boolean.parseBoolean(properties.getProperty("SaveDate", "false")),
				Integer.parseInt(properties.getProperty("SunSet", "24")),
				Integer.parseInt(properties.getProperty("SunRise", "6")),
				Integer.parseInt(properties.getProperty("TimeMulti", "6")),
				Integer.parseInt(properties.getProperty("MoveDelay", "2")));
	}
}
