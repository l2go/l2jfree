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

class CastleSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CastleTeleportFunctionFeeRatio", "1001");
		properties.setProperty("CastleTeleportFunctionFeeLvl1", "1002");
		properties.setProperty("CastleTeleportFunctionFeeLvl2", "1003");
		properties.setProperty("CastleSupportFunctionFeeRatio", "1004");
		properties.setProperty("CastleSupportFeeLvl1", "1005");
		properties.setProperty("CastleSupportFeeLvl2", "1006");
		properties.setProperty("CastleSupportFeeLvl3", "1007");
		properties.setProperty("CastleSupportFeeLvl4", "1008");
		properties.setProperty("CastleMpRegenerationFunctionFeeRatio", "1009");
		properties.setProperty("CastleMpRegenerationFeeLvl1", "1010");
		properties.setProperty("CastleMpRegenerationFeeLvl2", "1011");
		properties.setProperty("CastleMpRegenerationFeeLvl3", "1012");
		properties.setProperty("CastleMpRegenerationFeeLvl4", "1013");
		properties.setProperty("CastleHpRegenerationFunctionFeeRatio", "1014");
		properties.setProperty("CastleHpRegenerationFeeLvl1", "1015");
		properties.setProperty("CastleHpRegenerationFeeLvl2", "1016");
		properties.setProperty("CastleHpRegenerationFeeLvl3", "1017");
		properties.setProperty("CastleHpRegenerationFeeLvl4", "1018");
		properties.setProperty("CastleHpRegenerationFeeLvl5", "1019");
		properties.setProperty("CastleExpRegenerationFunctionFeeRatio", "1020");
		properties.setProperty("CastleExpRegenerationFeeLvl1", "1021");
		properties.setProperty("CastleExpRegenerationFeeLvl2", "1022");
		properties.setProperty("CastleExpRegenerationFeeLvl3", "1023");
		properties.setProperty("CastleExpRegenerationFeeLvl4", "1024");
		properties.setProperty("CastleTrapFeeLvl1", "1025");
		properties.setProperty("CastleTrapFeeLvl2", "1026");
		properties.setProperty("CastleTrapFeeLvl3", "1027");
		properties.setProperty("CastleTrapFeeLvl4", "1028");
		properties.setProperty("CastleReinforceOuterFeeLvl1", "1029");
		properties.setProperty("CastleReinforceOuterFeeLvl2", "1030");
		properties.setProperty("CastleReinforceOuterFeeLvl3", "1031");
		properties.setProperty("CastleReinforceInnerFeeLvl1", "1032");
		properties.setProperty("CastleReinforceInnerFeeLvl2", "1033");
		properties.setProperty("CastleReinforceInnerFeeLvl3", "1034");
		properties.setProperty("CastleReinforceWallsFeeLvl1", "1035");
		properties.setProperty("CastleReinforceWallsFeeLvl2", "1036");
		properties.setProperty("CastleReinforceWallsFeeLvl3", "1037");
		properties.setProperty("CastleSecurityFunctionFeeRatio", "1038");
		properties.setProperty("CastleSecurityFeeLvl1", "1039");
		properties.setProperty("CastleSecurityFeeLvl2", "1040");
		properties.setProperty("CastleSecurityFeeLvl3", "1041");
		CastleSettings settings = CastleSettings.from(properties);
		assertThat(settings.teleportFunctionFeeRatio()).isEqualTo(1001L);
		assertThat(settings.teleportFunctionFeeLvl1()).isEqualTo(1002);
		assertThat(settings.teleportFunctionFeeLvl2()).isEqualTo(1003);
		assertThat(settings.supportFunctionFeeRatio()).isEqualTo(1004L);
		assertThat(settings.supportFeeLvl1()).isEqualTo(1005);
		assertThat(settings.supportFeeLvl2()).isEqualTo(1006);
		assertThat(settings.supportFeeLvl3()).isEqualTo(1007);
		assertThat(settings.supportFeeLvl4()).isEqualTo(1008);
		assertThat(settings.mpRegenerationFunctionFeeRatio()).isEqualTo(1009L);
		assertThat(settings.mpRegenerationFeeLvl1()).isEqualTo(1010);
		assertThat(settings.mpRegenerationFeeLvl2()).isEqualTo(1011);
		assertThat(settings.mpRegenerationFeeLvl3()).isEqualTo(1012);
		assertThat(settings.mpRegenerationFeeLvl4()).isEqualTo(1013);
		assertThat(settings.hpRegenerationFunctionFeeRatio()).isEqualTo(1014L);
		assertThat(settings.hpRegenerationFeeLvl1()).isEqualTo(1015);
		assertThat(settings.hpRegenerationFeeLvl2()).isEqualTo(1016);
		assertThat(settings.hpRegenerationFeeLvl3()).isEqualTo(1017);
		assertThat(settings.hpRegenerationFeeLvl4()).isEqualTo(1018);
		assertThat(settings.hpRegenerationFeeLvl5()).isEqualTo(1019);
		assertThat(settings.expRegenerationFunctionFeeRatio()).isEqualTo(1020L);
		assertThat(settings.expRegenerationFeeLvl1()).isEqualTo(1021);
		assertThat(settings.expRegenerationFeeLvl2()).isEqualTo(1022);
		assertThat(settings.expRegenerationFeeLvl3()).isEqualTo(1023);
		assertThat(settings.expRegenerationFeeLvl4()).isEqualTo(1024);
		assertThat(settings.trapFeeLvl1()).isEqualTo(1025);
		assertThat(settings.trapFeeLvl2()).isEqualTo(1026);
		assertThat(settings.trapFeeLvl3()).isEqualTo(1027);
		assertThat(settings.trapFeeLvl4()).isEqualTo(1028);
		assertThat(settings.reinforceOuterFeeLvl1()).isEqualTo(1029);
		assertThat(settings.reinforceOuterFeeLvl2()).isEqualTo(1030);
		assertThat(settings.reinforceOuterFeeLvl3()).isEqualTo(1031);
		assertThat(settings.reinforceInnerFeeLvl1()).isEqualTo(1032);
		assertThat(settings.reinforceInnerFeeLvl2()).isEqualTo(1033);
		assertThat(settings.reinforceInnerFeeLvl3()).isEqualTo(1034);
		assertThat(settings.reinforceWallsFeeLvl1()).isEqualTo(1035);
		assertThat(settings.reinforceWallsFeeLvl2()).isEqualTo(1036);
		assertThat(settings.reinforceWallsFeeLvl3()).isEqualTo(1037);
		assertThat(settings.securityFunctionFeeRatio()).isEqualTo(1038L);
		assertThat(settings.securityFeeLvl1()).isEqualTo(1039);
		assertThat(settings.securityFeeLvl2()).isEqualTo(1040);
		assertThat(settings.securityFeeLvl3()).isEqualTo(1041);
	}
}
