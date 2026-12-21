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

class ClanHallSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClanHallTeleportFunctionFeeRatio", "1001");
		properties.setProperty("ClanHallTeleportFunctionFeeLvl1", "1002");
		properties.setProperty("ClanHallTeleportFunctionFeeLvl2", "1003");
		properties.setProperty("ClanHallSupportFunctionFeeRatio", "1004");
		properties.setProperty("ClanHallSupportFeeLvl1", "1005");
		properties.setProperty("ClanHallSupportFeeLvl2", "1006");
		properties.setProperty("ClanHallSupportFeeLvl3", "1007");
		properties.setProperty("ClanHallSupportFeeLvl4", "1008");
		properties.setProperty("ClanHallSupportFeeLvl5", "1009");
		properties.setProperty("ClanHallSupportFeeLvl6", "1010");
		properties.setProperty("ClanHallSupportFeeLvl7", "1011");
		properties.setProperty("ClanHallSupportFeeLvl8", "1012");
		properties.setProperty("ClanHallMpRegenerationFunctionFeeRatio", "1013");
		properties.setProperty("ClanHallMpRegenerationFeeLvl1", "1014");
		properties.setProperty("ClanHallMpRegenerationFeeLvl2", "1015");
		properties.setProperty("ClanHallMpRegenerationFeeLvl3", "1016");
		properties.setProperty("ClanHallMpRegenerationFeeLvl4", "1017");
		properties.setProperty("ClanHallMpRegenerationFeeLvl5", "1018");
		properties.setProperty("ClanHallHpRegenerationFunctionFeeRatio", "1019");
		properties.setProperty("ClanHallHpRegenerationFeeLvl1", "1020");
		properties.setProperty("ClanHallHpRegenerationFeeLvl2", "1021");
		properties.setProperty("ClanHallHpRegenerationFeeLvl3", "1022");
		properties.setProperty("ClanHallHpRegenerationFeeLvl4", "1023");
		properties.setProperty("ClanHallHpRegenerationFeeLvl5", "1024");
		properties.setProperty("ClanHallHpRegenerationFeeLvl6", "1025");
		properties.setProperty("ClanHallHpRegenerationFeeLvl7", "1026");
		properties.setProperty("ClanHallHpRegenerationFeeLvl8", "1027");
		properties.setProperty("ClanHallHpRegenerationFeeLvl9", "1028");
		properties.setProperty("ClanHallHpRegenerationFeeLvl10", "1029");
		properties.setProperty("ClanHallHpRegenerationFeeLvl11", "1030");
		properties.setProperty("ClanHallHpRegenerationFeeLvl12", "1031");
		properties.setProperty("ClanHallHpRegenerationFeeLvl13", "1032");
		properties.setProperty("ClanHallExpRegenerationFunctionFeeRatio", "1033");
		properties.setProperty("ClanHallExpRegenerationFeeLvl1", "1034");
		properties.setProperty("ClanHallExpRegenerationFeeLvl2", "1035");
		properties.setProperty("ClanHallExpRegenerationFeeLvl3", "1036");
		properties.setProperty("ClanHallExpRegenerationFeeLvl4", "1037");
		properties.setProperty("ClanHallExpRegenerationFeeLvl5", "1038");
		properties.setProperty("ClanHallExpRegenerationFeeLvl6", "1039");
		properties.setProperty("ClanHallExpRegenerationFeeLvl7", "1040");
		properties.setProperty("ClanHallItemCreationFunctionFeeRatio", "1041");
		properties.setProperty("ClanHallItemCreationFunctionFeeLvl1", "1042");
		properties.setProperty("ClanHallItemCreationFunctionFeeLvl2", "1043");
		properties.setProperty("ClanHallItemCreationFunctionFeeLvl3", "1044");
		properties.setProperty("ClanHallCurtainFunctionFeeRatio", "1045");
		properties.setProperty("ClanHallCurtainFunctionFeeLvl1", "1046");
		properties.setProperty("ClanHallCurtainFunctionFeeLvl2", "1047");
		properties.setProperty("ClanHallFrontPlatformFunctionFeeRatio", "1048");
		properties.setProperty("ClanHallFrontPlatformFunctionFeeLvl1", "1049");
		properties.setProperty("ClanHallFrontPlatformFunctionFeeLvl2", "1050");
		ClanHallSettings settings = ClanHallSettings.from(properties);
		assertThat(settings.teleportFunctionFeeRatio()).isEqualTo(1001L);
		assertThat(settings.teleportFunctionFeeLvl1()).isEqualTo(1002);
		assertThat(settings.teleportFunctionFeeLvl2()).isEqualTo(1003);
		assertThat(settings.supportFunctionFeeRatio()).isEqualTo(1004L);
		assertThat(settings.supportFeeLvl1()).isEqualTo(1005);
		assertThat(settings.supportFeeLvl2()).isEqualTo(1006);
		assertThat(settings.supportFeeLvl3()).isEqualTo(1007);
		assertThat(settings.supportFeeLvl4()).isEqualTo(1008);
		assertThat(settings.supportFeeLvl5()).isEqualTo(1009);
		assertThat(settings.supportFeeLvl6()).isEqualTo(1010);
		assertThat(settings.supportFeeLvl7()).isEqualTo(1011);
		assertThat(settings.supportFeeLvl8()).isEqualTo(1012);
		assertThat(settings.mpRegenerationFunctionFeeRatio()).isEqualTo(1013L);
		assertThat(settings.mpRegenerationFeeLvl1()).isEqualTo(1014);
		assertThat(settings.mpRegenerationFeeLvl2()).isEqualTo(1015);
		assertThat(settings.mpRegenerationFeeLvl3()).isEqualTo(1016);
		assertThat(settings.mpRegenerationFeeLvl4()).isEqualTo(1017);
		assertThat(settings.mpRegenerationFeeLvl5()).isEqualTo(1018);
		assertThat(settings.hpRegenerationFunctionFeeRatio()).isEqualTo(1019L);
		assertThat(settings.hpRegenerationFeeLvl1()).isEqualTo(1020);
		assertThat(settings.hpRegenerationFeeLvl2()).isEqualTo(1021);
		assertThat(settings.hpRegenerationFeeLvl3()).isEqualTo(1022);
		assertThat(settings.hpRegenerationFeeLvl4()).isEqualTo(1023);
		assertThat(settings.hpRegenerationFeeLvl5()).isEqualTo(1024);
		assertThat(settings.hpRegenerationFeeLvl6()).isEqualTo(1025);
		assertThat(settings.hpRegenerationFeeLvl7()).isEqualTo(1026);
		assertThat(settings.hpRegenerationFeeLvl8()).isEqualTo(1027);
		assertThat(settings.hpRegenerationFeeLvl9()).isEqualTo(1028);
		assertThat(settings.hpRegenerationFeeLvl10()).isEqualTo(1029);
		assertThat(settings.hpRegenerationFeeLvl11()).isEqualTo(1030);
		assertThat(settings.hpRegenerationFeeLvl12()).isEqualTo(1031);
		assertThat(settings.hpRegenerationFeeLvl13()).isEqualTo(1032);
		assertThat(settings.expRegenerationFunctionFeeRatio()).isEqualTo(1033L);
		assertThat(settings.expRegenerationFeeLvl1()).isEqualTo(1034);
		assertThat(settings.expRegenerationFeeLvl2()).isEqualTo(1035);
		assertThat(settings.expRegenerationFeeLvl3()).isEqualTo(1036);
		assertThat(settings.expRegenerationFeeLvl4()).isEqualTo(1037);
		assertThat(settings.expRegenerationFeeLvl5()).isEqualTo(1038);
		assertThat(settings.expRegenerationFeeLvl6()).isEqualTo(1039);
		assertThat(settings.expRegenerationFeeLvl7()).isEqualTo(1040);
		assertThat(settings.itemCreationFunctionFeeRatio()).isEqualTo(1041L);
		assertThat(settings.itemCreationFunctionFeeLvl1()).isEqualTo(1042);
		assertThat(settings.itemCreationFunctionFeeLvl2()).isEqualTo(1043);
		assertThat(settings.itemCreationFunctionFeeLvl3()).isEqualTo(1044);
		assertThat(settings.curtainFunctionFeeRatio()).isEqualTo(1045L);
		assertThat(settings.curtainFunctionFeeLvl1()).isEqualTo(1046);
		assertThat(settings.curtainFunctionFeeLvl2()).isEqualTo(1047);
		assertThat(settings.frontPlatformFunctionFeeRatio()).isEqualTo(1048L);
		assertThat(settings.frontPlatformFunctionFeeLvl1()).isEqualTo(1049);
		assertThat(settings.frontPlatformFunctionFeeLvl2()).isEqualTo(1050);
	}
}
