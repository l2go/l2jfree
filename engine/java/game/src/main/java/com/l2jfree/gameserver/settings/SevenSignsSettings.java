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

/** The settings of {@code sevensigns.properties}. A missing key has the default of {@link #from}. */
public record SevenSignsSettings(
		boolean castleForDawn,
		boolean castleForDusk,
		int festivalMinPlayer,
		long maxPlayerContrib,
		long festivalManagerStart,
		long festivalLength,
		long festivalCycleLength,
		long festivalFirstSpawn,
		long festivalFirstSwarm,
		long festivalSecondSpawn,
		long festivalSecondSwarm,
		long festivalChestSpawn,
		int festivalArcherAggro,
		int festivalChestAggro,
		int festivalMonsterAggro,
		long joinDawnCost,
		double dawnGatesPdefMult,
		double duskGatesPdefMult,
		double dawnGatesMdefMult,
		double duskGatesMdefMult)
{
	public static SevenSignsSettings from(L2Properties properties)
	{
		return new SevenSignsSettings(
				Boolean.parseBoolean(properties.getProperty("AltCastleForDawn", "True")),
				Boolean.parseBoolean(properties.getProperty("AltCastleForDusk", "True")),
				Integer.parseInt(properties.getProperty("AltFestivalMinPlayer", "5")),
				Long.parseLong(properties.getProperty("AltMaxPlayerContrib", "1000000")),
				Long.parseLong(properties.getProperty("AltFestivalManagerStart", "120000")),
				Long.parseLong(properties.getProperty("AltFestivalLength", "1080000")),
				Long.parseLong(properties.getProperty("AltFestivalCycleLength", "2280000")),
				Long.parseLong(properties.getProperty("AltFestivalFirstSpawn", "120000")),
				Long.parseLong(properties.getProperty("AltFestivalFirstSwarm", "300000")),
				Long.parseLong(properties.getProperty("AltFestivalSecondSpawn", "540000")),
				Long.parseLong(properties.getProperty("AltFestivalSecondSwarm", "720000")),
				Long.parseLong(properties.getProperty("AltFestivalChestSpawn", "900000")),
				Integer.parseInt(properties.getProperty("AltFestivalArcherAggro", "200")),
				Integer.parseInt(properties.getProperty("AltFestivalChestAggro", "0")),
				Integer.parseInt(properties.getProperty("AltFestivalMonsterAggro", "200")),
				Long.parseLong(properties.getProperty("AltJoinDawnCost", "50000")),
				Double.parseDouble(properties.getProperty("AltDawnGatesPdefMult", "1.1")),
				Double.parseDouble(properties.getProperty("AltDuskGatesPdefMult", "0.8")),
				Double.parseDouble(properties.getProperty("AltDawnGatesMdefMult", "1.1")),
				Double.parseDouble(properties.getProperty("AltDuskGatesMdefMult", "0.8")));
	}

	public SevenSignsSettings withCastleForDawn(boolean value)
	{
		return new SevenSignsSettings(value, castleForDusk, festivalMinPlayer, maxPlayerContrib, festivalManagerStart, festivalLength, festivalCycleLength, festivalFirstSpawn, festivalFirstSwarm, festivalSecondSpawn, festivalSecondSwarm, festivalChestSpawn, festivalArcherAggro, festivalChestAggro, festivalMonsterAggro, joinDawnCost, dawnGatesPdefMult, duskGatesPdefMult, dawnGatesMdefMult, duskGatesMdefMult);
	}

	public SevenSignsSettings withCastleForDusk(boolean value)
	{
		return new SevenSignsSettings(castleForDawn, value, festivalMinPlayer, maxPlayerContrib, festivalManagerStart, festivalLength, festivalCycleLength, festivalFirstSpawn, festivalFirstSwarm, festivalSecondSpawn, festivalSecondSwarm, festivalChestSpawn, festivalArcherAggro, festivalChestAggro, festivalMonsterAggro, joinDawnCost, dawnGatesPdefMult, duskGatesPdefMult, dawnGatesMdefMult, duskGatesMdefMult);
	}
}
