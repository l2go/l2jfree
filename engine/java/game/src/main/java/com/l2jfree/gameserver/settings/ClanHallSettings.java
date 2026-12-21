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

/** The settings of {@code clanhall.properties}. A missing key has the default of {@link #from}. */
public record ClanHallSettings(
		long teleportFunctionFeeRatio,
		int teleportFunctionFeeLvl1,
		int teleportFunctionFeeLvl2,
		long supportFunctionFeeRatio,
		int supportFeeLvl1,
		int supportFeeLvl2,
		int supportFeeLvl3,
		int supportFeeLvl4,
		int supportFeeLvl5,
		int supportFeeLvl6,
		int supportFeeLvl7,
		int supportFeeLvl8,
		long mpRegenerationFunctionFeeRatio,
		int mpRegenerationFeeLvl1,
		int mpRegenerationFeeLvl2,
		int mpRegenerationFeeLvl3,
		int mpRegenerationFeeLvl4,
		int mpRegenerationFeeLvl5,
		long hpRegenerationFunctionFeeRatio,
		int hpRegenerationFeeLvl1,
		int hpRegenerationFeeLvl2,
		int hpRegenerationFeeLvl3,
		int hpRegenerationFeeLvl4,
		int hpRegenerationFeeLvl5,
		int hpRegenerationFeeLvl6,
		int hpRegenerationFeeLvl7,
		int hpRegenerationFeeLvl8,
		int hpRegenerationFeeLvl9,
		int hpRegenerationFeeLvl10,
		int hpRegenerationFeeLvl11,
		int hpRegenerationFeeLvl12,
		int hpRegenerationFeeLvl13,
		long expRegenerationFunctionFeeRatio,
		int expRegenerationFeeLvl1,
		int expRegenerationFeeLvl2,
		int expRegenerationFeeLvl3,
		int expRegenerationFeeLvl4,
		int expRegenerationFeeLvl5,
		int expRegenerationFeeLvl6,
		int expRegenerationFeeLvl7,
		long itemCreationFunctionFeeRatio,
		int itemCreationFunctionFeeLvl1,
		int itemCreationFunctionFeeLvl2,
		int itemCreationFunctionFeeLvl3,
		long curtainFunctionFeeRatio,
		int curtainFunctionFeeLvl1,
		int curtainFunctionFeeLvl2,
		long frontPlatformFunctionFeeRatio,
		int frontPlatformFunctionFeeLvl1,
		int frontPlatformFunctionFeeLvl2)
{
	public static ClanHallSettings from(L2Properties properties)
	{
		return new ClanHallSettings(
				Long.parseLong(properties.getProperty("ClanHallTeleportFunctionFeeRatio", "604800000")),
				Integer.parseInt(properties.getProperty("ClanHallTeleportFunctionFeeLvl1", "7000")),
				Integer.parseInt(properties.getProperty("ClanHallTeleportFunctionFeeLvl2", "14000")),
				Long.parseLong(properties.getProperty("ClanHallSupportFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl1", "2500")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl2", "5000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl3", "7000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl4", "11000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl5", "21000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl6", "36000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl7", "37000")),
				Integer.parseInt(properties.getProperty("ClanHallSupportFeeLvl8", "52000")),
				Long.parseLong(properties.getProperty("ClanHallMpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallMpRegenerationFeeLvl1", "2000")),
				Integer.parseInt(properties.getProperty("ClanHallMpRegenerationFeeLvl2", "3750")),
				Integer.parseInt(properties.getProperty("ClanHallMpRegenerationFeeLvl3", "6500")),
				Integer.parseInt(properties.getProperty("ClanHallMpRegenerationFeeLvl4", "13750")),
				Integer.parseInt(properties.getProperty("ClanHallMpRegenerationFeeLvl5", "20000")),
				Long.parseLong(properties.getProperty("ClanHallHpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl1", "700")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl2", "800")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl3", "1000")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl4", "1166")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl5", "1500")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl6", "1750")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl7", "2000")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl8", "2250")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl9", "2500")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl10", "3250")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl11", "3270")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl12", "4250")),
				Integer.parseInt(properties.getProperty("ClanHallHpRegenerationFeeLvl13", "5166")),
				Long.parseLong(properties.getProperty("ClanHallExpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl1", "3000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl2", "6000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl3", "9000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl4", "15000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl5", "21000")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl6", "23330")),
				Integer.parseInt(properties.getProperty("ClanHallExpRegenerationFeeLvl7", "30000")),
				Long.parseLong(properties.getProperty("ClanHallItemCreationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallItemCreationFunctionFeeLvl1", "30000")),
				Integer.parseInt(properties.getProperty("ClanHallItemCreationFunctionFeeLvl2", "70000")),
				Integer.parseInt(properties.getProperty("ClanHallItemCreationFunctionFeeLvl3", "140000")),
				Long.parseLong(properties.getProperty("ClanHallCurtainFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("ClanHallCurtainFunctionFeeLvl1", "2000")),
				Integer.parseInt(properties.getProperty("ClanHallCurtainFunctionFeeLvl2", "2500")),
				Long.parseLong(properties.getProperty("ClanHallFrontPlatformFunctionFeeRatio", "259200000")),
				Integer.parseInt(properties.getProperty("ClanHallFrontPlatformFunctionFeeLvl1", "1300")),
				Integer.parseInt(properties.getProperty("ClanHallFrontPlatformFunctionFeeLvl2", "4000")));
	}
}
