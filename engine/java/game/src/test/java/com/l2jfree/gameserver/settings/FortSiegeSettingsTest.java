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

class FortSiegeSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AttackerMaxClans", "1001");
		properties.setProperty("MaxFlags", "1002");
		properties.setProperty("SiegeClanMinLevel", "1003");
		properties.setProperty("SiegeLength", "1004");
		properties.setProperty("FortressTeleportFunctionFeeRatio", "1007");
		properties.setProperty("FortressTeleportFunctionFeeLvl1", "1008");
		properties.setProperty("FortressTeleportFunctionFeeLvl2", "1009");
		properties.setProperty("FortressSupportFunctionFeeRatio", "1010");
		properties.setProperty("FortressSupportFeeLvl1", "1011");
		properties.setProperty("FortressSupportFeeLvl2", "1012");
		properties.setProperty("FortressMpRegenerationFunctionFeeRatio", "1013");
		properties.setProperty("FortressMpRegenerationFeeLvl1", "1014");
		properties.setProperty("FortressMpRegenerationFeeLvl2", "1015");
		properties.setProperty("FortressHpRegenerationFunctionFeeRatio", "1016");
		properties.setProperty("FortressHpRegenerationFeeLvl1", "1017");
		properties.setProperty("FortressHpRegenerationFeeLvl2", "1018");
		properties.setProperty("FortressExpRegenerationFunctionFeeRatio", "1019");
		properties.setProperty("FortressExpRegenerationFeeLvl1", "1020");
		properties.setProperty("FortressExpRegenerationFeeLvl2", "1021");
		properties.setProperty("FortressBloodOathCount", "1022");
		properties.setProperty("FortressBloodOathFrequency", "1023");
		FortSiegeSettings settings = FortSiegeSettings.from(properties);
		assertThat(settings.attackerMaxClans()).isEqualTo(1001);
		assertThat(settings.maxFlags()).isEqualTo(1002);
		assertThat(settings.siegeClanMinLevel()).isEqualTo(1003);
		assertThat(settings.siegeLength()).isEqualTo(1004);
		assertThat(settings.fortressTeleportFunctionFeeRatio()).isEqualTo(1007L);
		assertThat(settings.fortressTeleportFunctionFeeLvl1()).isEqualTo(1008);
		assertThat(settings.fortressTeleportFunctionFeeLvl2()).isEqualTo(1009);
		assertThat(settings.fortressSupportFunctionFeeRatio()).isEqualTo(1010L);
		assertThat(settings.fortressSupportFeeLvl1()).isEqualTo(1011);
		assertThat(settings.fortressSupportFeeLvl2()).isEqualTo(1012);
		assertThat(settings.fortressMpRegenerationFunctionFeeRatio()).isEqualTo(1013L);
		assertThat(settings.fortressMpRegenerationFeeLvl1()).isEqualTo(1014);
		assertThat(settings.fortressMpRegenerationFeeLvl2()).isEqualTo(1015);
		assertThat(settings.fortressHpRegenerationFunctionFeeRatio()).isEqualTo(1016L);
		assertThat(settings.fortressHpRegenerationFeeLvl1()).isEqualTo(1017);
		assertThat(settings.fortressHpRegenerationFeeLvl2()).isEqualTo(1018);
		assertThat(settings.fortressExpRegenerationFunctionFeeRatio()).isEqualTo(1019L);
		assertThat(settings.fortressExpRegenerationFeeLvl1()).isEqualTo(1020);
		assertThat(settings.fortressExpRegenerationFeeLvl2()).isEqualTo(1021);
		assertThat(settings.fortressBloodOathCount()).isEqualTo(1022);
		assertThat(settings.fortressBloodOathFrequency()).isEqualTo(1023);
	}
}
