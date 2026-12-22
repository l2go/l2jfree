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
package com.l2jfree.gameserver.scripting.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.DimensionalMerchantsSettings;
import com.l2jfree.gameserver.settings.LastImperialTombSettings;
import com.l2jfree.gameserver.settings.OtherSettings;
import com.l2jfree.gameserver.settings.Settings;

class ScriptSettingsTest
{
	@Test
	@DisplayName("a script reads each setting from its own key of the settings in force")
	void ownKeys()
	{
		Settings before = Settings.current();
		L2Properties operator = new L2Properties().setLog(false);
		operator.setProperty("RaidMinRespawnMultiplier", "2");
		operator.setProperty("RaidMaxRespawnMultiplier", "3");
		operator.setProperty("RegistrationMode", "2");
		operator.setProperty("AltEnableDimensionalMerchants", "false");
		try
		{
			WorldServices.publish(settings -> settings.withOther(OtherSettings.from(operator))
					.withLastImperialTomb(LastImperialTombSettings.from(operator))
					.withDimensionalMerchants(DimensionalMerchantsSettings.from(operator)));
			
			assertThat(RaidBosses.minRespawnMultiplier()).isEqualTo(2);
			assertThat(RaidBosses.maxRespawnMultiplier()).isEqualTo(3);
			assertThat(LastImperialTomb.registrationMode()).isEqualTo(2);
			assertThat(DimensionalMerchants.enabled()).isFalse();
		}
		finally
		{
			WorldServices.publish(settings -> before);
		}
	}
}
