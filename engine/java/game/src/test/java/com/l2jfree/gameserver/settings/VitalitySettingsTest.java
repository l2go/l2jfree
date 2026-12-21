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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class VitalitySettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RateVitalityLevel1", "1004");
		properties.setProperty("RateVitalityLevel2", "1005");
		properties.setProperty("RateVitalityLevel3", "1006");
		properties.setProperty("RateVitalityLevel4", "1007");
		properties.setProperty("RateVitalityHerbs", "1008");
		properties.setProperty("RateRecoveryPeaceZone", "1009");
		properties.setProperty("RateVitalityLost", "1010");
		properties.setProperty("RateVitalityGain", "1011");
		properties.setProperty("RateRecoveryOnReconnect", "1012");
		VitalitySettings settings = VitalitySettings.from(properties);
		assertThat(settings.rateVitalityLevel1()).isEqualTo(1004f);
		assertThat(settings.rateVitalityLevel2()).isEqualTo(1005f);
		assertThat(settings.rateVitalityLevel3()).isEqualTo(1006f);
		assertThat(settings.rateVitalityLevel4()).isEqualTo(1007f);
		assertThat(settings.rateVitalityHerbs()).isEqualTo(1008f);
		assertThat(settings.rateRecoveryPeaceZone()).isEqualTo(1009f);
		assertThat(settings.rateVitalityLost()).isEqualTo(1010f);
		assertThat(settings.rateVitalityGain()).isEqualTo(1011f);
		assertThat(settings.rateRecoveryOnReconnect()).isEqualTo(1012f);
	}

	@Test
	@DisplayName("EnableVitality is read, and only EnableVitality")
	void readsEnableVitality()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableVitality", "True");
		VitalitySettings expected = VitalitySettings.from(new L2Properties().setLog(false));
		VitalitySettings actual = VitalitySettings.from(properties);
		assertThat(actual.enableVitality()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("RecoverVitalityOnReconnect is read, and only RecoverVitalityOnReconnect")
	void readsRecoverVitalityOnReconnect()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RecoverVitalityOnReconnect", "False");
		VitalitySettings expected = VitalitySettings.from(new L2Properties().setLog(false));
		VitalitySettings actual = VitalitySettings.from(properties);
		assertThat(actual.recoverVitalityOnReconnect()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableVitalityHerbs is read, and only EnableVitalityHerbs")
	void readsEnableVitalityHerbs()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableVitalityHerbs", "False");
		VitalitySettings expected = VitalitySettings.from(new L2Properties().setLog(false));
		VitalitySettings actual = VitalitySettings.from(properties);
		assertThat(actual.enableVitalityHerbs()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}
}
