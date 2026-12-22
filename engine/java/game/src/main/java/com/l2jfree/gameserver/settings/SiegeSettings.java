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

/** The settings of {@code siege.properties}. A missing key has the default of {@link #from}. */
public record SiegeSettings(
		int attackerMaxClans,
		int defenderMaxClans,
		int attackerRespawn,
		int defenderRespawn,
		int cTLossPenalty,
		int maxFlags,
		int siegeClanMinLevel,
		int siegeLength,
		boolean onlyRegistered,
		boolean allowGateControl,
		boolean clanHallSiegeSysMsgs,
		int gludioMaxMercenaries,
		int dionMaxMercenaries,
		int giranMaxMercenaries,
		int orenMaxMercenaries,
		int adenMaxMercenaries,
		int innadrilMaxMercenaries,
		int goddardMaxMercenaries,
		int runeMaxMercenaries,
		int schuttgartMaxMercenaries,
		SiegeTimes siegeTimes)
{
	public static SiegeSettings from(L2Properties properties)
	{
		return new SiegeSettings(
				Integer.parseInt(properties.getProperty("AttackerMaxClans", "500")),
				Integer.parseInt(properties.getProperty("DefenderMaxClans", "500")),
				Integer.parseInt(properties.getProperty("AttackerRespawn", "0")),
				Integer.parseInt(properties.getProperty("DefenderRespawn", "30000")),
				Integer.parseInt(properties.getProperty("CTLossPenalty", "60000")),
				Integer.parseInt(properties.getProperty("MaxFlags", "1")),
				Integer.parseInt(properties.getProperty("SiegeClanMinLevel", "5")),
				Integer.parseInt(properties.getProperty("SiegeLength", "120")),
				Boolean.parseBoolean(properties.getProperty("OnlyRegistered", "true")),
				Boolean.parseBoolean(properties.getProperty("AllowGateControl", "false")),
				Boolean.parseBoolean(properties.getProperty("ClanHallSiegeSysMsgs", "false")),
				Integer.parseInt(properties.getProperty("GludioMaxMercenaries", "100")),
				Integer.parseInt(properties.getProperty("DionMaxMercenaries", "150")),
				Integer.parseInt(properties.getProperty("GiranMaxMercenaries", "200")),
				Integer.parseInt(properties.getProperty("OrenMaxMercenaries", "300")),
				Integer.parseInt(properties.getProperty("AdenMaxMercenaries", "400")),
				Integer.parseInt(properties.getProperty("InnadrilMaxMercenaries", "400")),
				Integer.parseInt(properties.getProperty("GoddardMaxMercenaries", "400")),
				Integer.parseInt(properties.getProperty("RuneMaxMercenaries", "400")),
				Integer.parseInt(properties.getProperty("SchuttgartMaxMercenaries", "400")),
				SiegeTimes.parse(properties.getProperty("CLSetSiegeTimeList", ""), properties.getProperty("SiegeHourList", "")));
	}

	public SiegeSettings withAttackerMaxClans(int value)
	{
		return new SiegeSettings(value, defenderMaxClans, attackerRespawn, defenderRespawn, cTLossPenalty, maxFlags, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withDefenderMaxClans(int value)
	{
		return new SiegeSettings(attackerMaxClans, value, attackerRespawn, defenderRespawn, cTLossPenalty, maxFlags, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withAttackerRespawn(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, value, defenderRespawn, cTLossPenalty, maxFlags, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withDefenderRespawn(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, attackerRespawn, value, cTLossPenalty, maxFlags, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withCTLossPenalty(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, attackerRespawn, defenderRespawn, value, maxFlags, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withMaxFlags(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, attackerRespawn, defenderRespawn, cTLossPenalty, value, siegeClanMinLevel, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withSiegeClanMinLevel(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, attackerRespawn, defenderRespawn, cTLossPenalty, maxFlags, value, siegeLength, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}

	public SiegeSettings withSiegeLength(int value)
	{
		return new SiegeSettings(attackerMaxClans, defenderMaxClans, attackerRespawn, defenderRespawn, cTLossPenalty, maxFlags, siegeClanMinLevel, value, onlyRegistered, allowGateControl, clanHallSiegeSysMsgs, gludioMaxMercenaries, dionMaxMercenaries, giranMaxMercenaries, orenMaxMercenaries, adenMaxMercenaries, innadrilMaxMercenaries, goddardMaxMercenaries, runeMaxMercenaries, schuttgartMaxMercenaries, siegeTimes);
	}
}
