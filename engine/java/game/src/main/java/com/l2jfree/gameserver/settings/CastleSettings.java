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

/** The settings of {@code castle.properties}. A missing key has the default of {@link #from}. */
public record CastleSettings(
		long teleportFunctionFeeRatio,
		int teleportFunctionFeeLvl1,
		int teleportFunctionFeeLvl2,
		long supportFunctionFeeRatio,
		int supportFeeLvl1,
		int supportFeeLvl2,
		int supportFeeLvl3,
		int supportFeeLvl4,
		long mpRegenerationFunctionFeeRatio,
		int mpRegenerationFeeLvl1,
		int mpRegenerationFeeLvl2,
		int mpRegenerationFeeLvl3,
		int mpRegenerationFeeLvl4,
		long hpRegenerationFunctionFeeRatio,
		int hpRegenerationFeeLvl1,
		int hpRegenerationFeeLvl2,
		int hpRegenerationFeeLvl3,
		int hpRegenerationFeeLvl4,
		int hpRegenerationFeeLvl5,
		long expRegenerationFunctionFeeRatio,
		int expRegenerationFeeLvl1,
		int expRegenerationFeeLvl2,
		int expRegenerationFeeLvl3,
		int expRegenerationFeeLvl4,
		int trapFeeLvl1,
		int trapFeeLvl2,
		int trapFeeLvl3,
		int trapFeeLvl4,
		int reinforceOuterFeeLvl1,
		int reinforceOuterFeeLvl2,
		int reinforceOuterFeeLvl3,
		int reinforceInnerFeeLvl1,
		int reinforceInnerFeeLvl2,
		int reinforceInnerFeeLvl3,
		int reinforceWallsFeeLvl1,
		int reinforceWallsFeeLvl2,
		int reinforceWallsFeeLvl3,
		long securityFunctionFeeRatio,
		int securityFeeLvl1,
		int securityFeeLvl2,
		int securityFeeLvl3)
{
	public static CastleSettings from(L2Properties properties)
	{
		return new CastleSettings(
				Long.parseLong(properties.getProperty("CastleTeleportFunctionFeeRatio", "604800000")),
				Integer.parseInt(properties.getProperty("CastleTeleportFunctionFeeLvl1", "7000")),
				Integer.parseInt(properties.getProperty("CastleTeleportFunctionFeeLvl2", "14000")),
				Long.parseLong(properties.getProperty("CastleSupportFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("CastleSupportFeeLvl1", "7000")),
				Integer.parseInt(properties.getProperty("CastleSupportFeeLvl2", "21000")),
				Integer.parseInt(properties.getProperty("CastleSupportFeeLvl3", "37000")),
				Integer.parseInt(properties.getProperty("CastleSupportFeeLvl4", "52000")),
				Long.parseLong(properties.getProperty("CastleMpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("CastleMpRegenerationFeeLvl1", "2000")),
				Integer.parseInt(properties.getProperty("CastleMpRegenerationFeeLvl2", "6500")),
				Integer.parseInt(properties.getProperty("CastleMpRegenerationFeeLvl3", "13750")),
				Integer.parseInt(properties.getProperty("CastleMpRegenerationFeeLvl4", "20000")),
				Long.parseLong(properties.getProperty("CastleHpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("CastleHpRegenerationFeeLvl1", "1000")),
				Integer.parseInt(properties.getProperty("CastleHpRegenerationFeeLvl2", "1500")),
				Integer.parseInt(properties.getProperty("CastleHpRegenerationFeeLvl3", "2250")),
				Integer.parseInt(properties.getProperty("CastleHpRegenerationFeeLvl4", "3270")),
				Integer.parseInt(properties.getProperty("CastleHpRegenerationFeeLvl5", "5166")),
				Long.parseLong(properties.getProperty("CastleExpRegenerationFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("CastleExpRegenerationFeeLvl1", "9000")),
				Integer.parseInt(properties.getProperty("CastleExpRegenerationFeeLvl2", "15000")),
				Integer.parseInt(properties.getProperty("CastleExpRegenerationFeeLvl3", "21000")),
				Integer.parseInt(properties.getProperty("CastleExpRegenerationFeeLvl4", "30000")),
				Integer.parseInt(properties.getProperty("CastleTrapFeeLvl1", "3000000")),
				Integer.parseInt(properties.getProperty("CastleTrapFeeLvl2", "6000000")),
				Integer.parseInt(properties.getProperty("CastleTrapFeeLvl3", "9000000")),
				Integer.parseInt(properties.getProperty("CastleTrapFeeLvl4", "12000000")),
				Integer.parseInt(properties.getProperty("CastleReinforceOuterFeeLvl1", "750000")),
				Integer.parseInt(properties.getProperty("CastleReinforceOuterFeeLvl2", "4000000")),
				Integer.parseInt(properties.getProperty("CastleReinforceOuterFeeLvl3", "5000000")),
				Integer.parseInt(properties.getProperty("CastleReinforceInnerFeeLvl1", "1600000")),
				Integer.parseInt(properties.getProperty("CastleReinforceInnerFeeLvl2", "1800000")),
				Integer.parseInt(properties.getProperty("CastleReinforceInnerFeeLvl3", "3000000")),
				Integer.parseInt(properties.getProperty("CastleReinforceWallsFeeLvl1", "1600000")),
				Integer.parseInt(properties.getProperty("CastleReinforceWallsFeeLvl2", "1800000")),
				Integer.parseInt(properties.getProperty("CastleReinforceWallsFeeLvl3", "3000000")),
				Long.parseLong(properties.getProperty("CastleSecurityFunctionFeeRatio", "86400000")),
				Integer.parseInt(properties.getProperty("CastleSecurityFeeLvl1", "1000000")),
				Integer.parseInt(properties.getProperty("CastleSecurityFeeLvl2", "1000000")),
				Integer.parseInt(properties.getProperty("CastleSecurityFeeLvl3", "1000000")));
	}
}
