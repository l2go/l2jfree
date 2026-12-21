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

/** The settings of {@code vitality.properties}. A missing key has the default of {@link #from}. */
public record VitalitySettings(
		boolean enableVitality,
		boolean recoverVitalityOnReconnect,
		boolean enableVitalityHerbs,
		float rateVitalityLevel1,
		float rateVitalityLevel2,
		float rateVitalityLevel3,
		float rateVitalityLevel4,
		float rateVitalityHerbs,
		float rateRecoveryPeaceZone,
		float rateVitalityLost,
		float rateVitalityGain,
		float rateRecoveryOnReconnect)
{
	public static VitalitySettings from(L2Properties properties)
	{
		return new VitalitySettings(
				Boolean.parseBoolean(properties.getProperty("EnableVitality", "False")),
				Boolean.parseBoolean(properties.getProperty("RecoverVitalityOnReconnect", "True")),
				Boolean.parseBoolean(properties.getProperty("EnableVitalityHerbs", "True")),
				Float.parseFloat(properties.getProperty("RateVitalityLevel1", "1.5")),
				Float.parseFloat(properties.getProperty("RateVitalityLevel2", "2.")),
				Float.parseFloat(properties.getProperty("RateVitalityLevel3", "2.5")),
				Float.parseFloat(properties.getProperty("RateVitalityLevel4", "3.")),
				Float.parseFloat(properties.getProperty("RateVitalityHerbs", "2.")),
				Float.parseFloat(properties.getProperty("RateRecoveryPeaceZone", "1.")),
				Float.parseFloat(properties.getProperty("RateVitalityLost", "1.")),
				Float.parseFloat(properties.getProperty("RateVitalityGain", "1.")),
				Float.parseFloat(properties.getProperty("RateRecoveryOnReconnect", "4.")));
	}
}
