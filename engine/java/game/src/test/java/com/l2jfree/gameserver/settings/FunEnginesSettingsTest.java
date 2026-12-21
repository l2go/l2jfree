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

class FunEnginesSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ArenaInterval", "1002");
		properties.setProperty("ArenaRewardId", "1003");
		properties.setProperty("ArenaRewardCount", "1004");
		properties.setProperty("FishermanInterval", "1006");
		properties.setProperty("FishermanRewardId", "1007");
		properties.setProperty("FishermanRewardCount", "1008");
		FunEnginesSettings settings = FunEnginesSettings.from(properties);
		assertThat(settings.arenaInterval()).isEqualTo(1002);
		assertThat(settings.arenaRewardId()).isEqualTo(1003);
		assertThat(settings.arenaRewardCount()).isEqualTo(1004);
		assertThat(settings.fishermanInterval()).isEqualTo(1006);
		assertThat(settings.fishermanRewardId()).isEqualTo(1007);
		assertThat(settings.fishermanRewardCount()).isEqualTo(1008);
	}

	@Test
	@DisplayName("ArenaEnabled is read, and only ArenaEnabled")
	void readsArenaEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ArenaEnabled", "True");
		FunEnginesSettings expected = FunEnginesSettings.from(new L2Properties().setLog(false));
		FunEnginesSettings actual = FunEnginesSettings.from(properties);
		assertThat(actual.arenaEnabled()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("FishermanEnabled is read, and only FishermanEnabled")
	void readsFishermanEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("FishermanEnabled", "True");
		FunEnginesSettings expected = FunEnginesSettings.from(new L2Properties().setLog(false));
		FunEnginesSettings actual = FunEnginesSettings.from(properties);
		assertThat(actual.fishermanEnabled()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
