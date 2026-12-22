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

class BossSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("LimitOfWeak", "1007");
		properties.setProperty("CapacityOfLairOfValakas", "1037");
		properties.setProperty("RegistrationTime", "1047");
		properties.setProperty("MinPartyCount", "1048");
		properties.setProperty("MaxPartyCount", "1049");
		properties.setProperty("MinPlayerCount", "1050");
		properties.setProperty("MaxPlayerCount", "1051");
		properties.setProperty("TimeLimit", "1052");
		BossSettings settings = BossSettings.from(properties);
		assertThat(settings.limitOfWeak()).isEqualTo(1007);
		assertThat(settings.capacityOfLairOfValakas()).isEqualTo(1037);
		assertThat(settings.registrationTime()).isEqualTo(1047);
		assertThat(settings.minPartyCount()).isEqualTo(1048);
		assertThat(settings.maxPartyCount()).isEqualTo(1049);
		assertThat(settings.minPlayerCount()).isEqualTo(1050);
		assertThat(settings.maxPlayerCount()).isEqualTo(1051);
		assertThat(settings.timeLimit()).isEqualTo(1052);
	}

	@Test
	@DisplayName("OldAntharas is read, and only OldAntharas")
	void readsOldAntharas()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("OldAntharas", "True");
		BossSettings expected = BossSettings.from(new L2Properties().setLog(false));
		BossSettings actual = BossSettings.from(properties);
		assertThat(actual.oldAntharas()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("MoveAtRandom is read, and only MoveAtRandom")
	void readsMoveAtRandom()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("MoveAtRandom", "False");
		BossSettings expected = BossSettings.from(new L2Properties().setLog(false));
		BossSettings actual = BossSettings.from(properties);
		assertThat(actual.moveAtRandom()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableSinglePlayerBaylor is read, and only EnableSinglePlayerBaylor")
	void readsEnableSinglePlayerBaylor()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableSinglePlayerBaylor", "True");
		BossSettings expected = BossSettings.from(new L2Properties().setLog(false));
		BossSettings actual = BossSettings.from(properties);
		assertThat(actual.enableSinglePlayerBaylor()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableSinglePlayer is read, and only EnableSinglePlayer")
	void readsEnableSinglePlayer()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableSinglePlayer", "True");
		BossSettings expected = BossSettings.from(new L2Properties().setLog(false));
		BossSettings actual = BossSettings.from(properties);
		assertThat(actual.enableSinglePlayer()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
