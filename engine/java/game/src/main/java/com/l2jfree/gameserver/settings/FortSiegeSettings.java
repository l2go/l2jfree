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

/** The settings of {@code fortsiege.properties}. A missing key has the default of {@link #from}. */
public record FortSiegeSettings(
		int attackerMaxClans,
		int maxFlags,
		int siegeClanMinLevel,
		int siegeLength,
		int countDownLength,
		int suspiciousMerchantRespawnDelay,
		long fortressTeleportFunctionFeeRatio,
		int fortressTeleportFunctionFeeLvl1,
		int fortressTeleportFunctionFeeLvl2,
		long fortressSupportFunctionFeeRatio,
		int fortressSupportFeeLvl1,
		int fortressSupportFeeLvl2,
		long fortressMpRegenerationFunctionFeeRatio,
		int fortressMpRegenerationFeeLvl1,
		int fortressMpRegenerationFeeLvl2,
		long fortressHpRegenerationFunctionFeeRatio,
		int fortressHpRegenerationFeeLvl1,
		int fortressHpRegenerationFeeLvl2,
		long fortressExpRegenerationFunctionFeeRatio,
		int fortressExpRegenerationFeeLvl1,
		int fortressExpRegenerationFeeLvl2,
		int fortressBloodOathCount,
		int fortressBloodOathFrequency)
{
	public static FortSiegeSettings from(L2Properties properties)
	{
		return new FortSiegeSettings(
				Integer.parseInt(properties.getProperty("AttackerMaxClans", "500")),
				Integer.parseInt(properties.getProperty("MaxFlags", "1")),
				Integer.parseInt(properties.getProperty("SiegeClanMinLevel", "4")),
				Integer.parseInt(properties.getProperty("SiegeLength", "60")),
				Integer.decode(properties.getProperty("CountDownLength", "10")),
				Integer.decode(properties.getProperty("SuspiciousMerchantRespawnDelay", "180")),
				Long.parseLong(properties.getProperty("FortressTeleportFunctionFeeRatio", "604800000")),
				Integer.parseInt(properties.getProperty("FortressTeleportFunctionFeeLvl1", "1000")),
				Integer.parseInt(properties.getProperty("FortressTeleportFunctionFeeLvl2", "10000")),
				Long.parseLong(properties.getProperty("FortressSupportFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("FortressSupportFeeLvl1", "7000")),
				Integer.parseInt(properties.getProperty("FortressSupportFeeLvl2", "17000")),
				Long.parseLong(properties.getProperty("FortressMpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("FortressMpRegenerationFeeLvl1", "6500")),
				Integer.parseInt(properties.getProperty("FortressMpRegenerationFeeLvl2", "9300")),
				Long.parseLong(properties.getProperty("FortressHpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("FortressHpRegenerationFeeLvl1", "2000")),
				Integer.parseInt(properties.getProperty("FortressHpRegenerationFeeLvl2", "3500")),
				Long.parseLong(properties.getProperty("FortressExpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("FortressExpRegenerationFeeLvl1", "9000")),
				Integer.parseInt(properties.getProperty("FortressExpRegenerationFeeLvl2", "10000")),
				Integer.parseInt(properties.getProperty("FortressBloodOathCount", "1")),
				Integer.parseInt(properties.getProperty("FortressBloodOathFrequency", "360")));
	}
}
