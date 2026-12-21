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

/** The settings of {@code fun_engines.properties}. A missing key has the default of {@link #from}. */
public record FunEnginesSettings(
		boolean arenaEnabled,
		int arenaInterval,
		int arenaRewardId,
		int arenaRewardCount,
		boolean fishermanEnabled,
		int fishermanInterval,
		int fishermanRewardId,
		int fishermanRewardCount)
{
	public static FunEnginesSettings from(L2Properties properties)
	{
		return new FunEnginesSettings(
				Boolean.parseBoolean(properties.getProperty("ArenaEnabled", "false")),
				Integer.parseInt(properties.getProperty("ArenaInterval", "60")),
				Integer.parseInt(properties.getProperty("ArenaRewardId", "57")),
				Integer.parseInt(properties.getProperty("ArenaRewardCount", "100")),
				Boolean.parseBoolean(properties.getProperty("FishermanEnabled", "false")),
				Integer.parseInt(properties.getProperty("FishermanInterval", "60")),
				Integer.parseInt(properties.getProperty("FishermanRewardId", "57")),
				Integer.parseInt(properties.getProperty("FishermanRewardCount", "100")));
	}
}
