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

class SiegeSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AttackerMaxClans", "1001");
		properties.setProperty("DefenderMaxClans", "1002");
		properties.setProperty("AttackerRespawn", "1003");
		properties.setProperty("DefenderRespawn", "1004");
		properties.setProperty("CTLossPenalty", "1005");
		properties.setProperty("MaxFlags", "1006");
		properties.setProperty("SiegeClanMinLevel", "1007");
		properties.setProperty("SiegeLength", "1008");
		properties.setProperty("GludioMaxMercenaries", "1012");
		properties.setProperty("DionMaxMercenaries", "1013");
		properties.setProperty("GiranMaxMercenaries", "1014");
		properties.setProperty("OrenMaxMercenaries", "1015");
		properties.setProperty("AdenMaxMercenaries", "1016");
		properties.setProperty("InnadrilMaxMercenaries", "1017");
		properties.setProperty("GoddardMaxMercenaries", "1018");
		properties.setProperty("RuneMaxMercenaries", "1019");
		properties.setProperty("SchuttgartMaxMercenaries", "1020");
		SiegeSettings settings = SiegeSettings.from(properties);
		assertThat(settings.attackerMaxClans()).isEqualTo(1001);
		assertThat(settings.defenderMaxClans()).isEqualTo(1002);
		assertThat(settings.attackerRespawn()).isEqualTo(1003);
		assertThat(settings.defenderRespawn()).isEqualTo(1004);
		assertThat(settings.cTLossPenalty()).isEqualTo(1005);
		assertThat(settings.maxFlags()).isEqualTo(1006);
		assertThat(settings.siegeClanMinLevel()).isEqualTo(1007);
		assertThat(settings.siegeLength()).isEqualTo(1008);
		assertThat(settings.gludioMaxMercenaries()).isEqualTo(1012);
		assertThat(settings.dionMaxMercenaries()).isEqualTo(1013);
		assertThat(settings.giranMaxMercenaries()).isEqualTo(1014);
		assertThat(settings.orenMaxMercenaries()).isEqualTo(1015);
		assertThat(settings.adenMaxMercenaries()).isEqualTo(1016);
		assertThat(settings.innadrilMaxMercenaries()).isEqualTo(1017);
		assertThat(settings.goddardMaxMercenaries()).isEqualTo(1018);
		assertThat(settings.runeMaxMercenaries()).isEqualTo(1019);
		assertThat(settings.schuttgartMaxMercenaries()).isEqualTo(1020);
	}

	@Test
	@DisplayName("OnlyRegistered is read, and only OnlyRegistered")
	void readsOnlyRegistered()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("OnlyRegistered", "False");
		SiegeSettings expected = SiegeSettings.from(new L2Properties().setLog(false));
		SiegeSettings actual = SiegeSettings.from(properties);
		assertThat(actual.onlyRegistered()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowGateControl is read, and only AllowGateControl")
	void readsAllowGateControl()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowGateControl", "True");
		SiegeSettings expected = SiegeSettings.from(new L2Properties().setLog(false));
		SiegeSettings actual = SiegeSettings.from(properties);
		assertThat(actual.allowGateControl()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ClanHallSiegeSysMsgs is read, and only ClanHallSiegeSysMsgs")
	void readsClanHallSiegeSysMsgs()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClanHallSiegeSysMsgs", "True");
		SiegeSettings expected = SiegeSettings.from(new L2Properties().setLog(false));
		SiegeSettings actual = SiegeSettings.from(properties);
		assertThat(actual.clanHallSiegeSysMsgs()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
