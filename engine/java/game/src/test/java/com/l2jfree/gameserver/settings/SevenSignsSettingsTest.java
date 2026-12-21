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

class SevenSignsSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltFestivalMinPlayer", "1003");
		properties.setProperty("AltMaxPlayerContrib", "1004");
		properties.setProperty("AltFestivalManagerStart", "1005");
		properties.setProperty("AltFestivalLength", "1006");
		properties.setProperty("AltFestivalCycleLength", "1007");
		properties.setProperty("AltFestivalFirstSpawn", "1008");
		properties.setProperty("AltFestivalFirstSwarm", "1009");
		properties.setProperty("AltFestivalSecondSpawn", "1010");
		properties.setProperty("AltFestivalSecondSwarm", "1011");
		properties.setProperty("AltFestivalChestSpawn", "1012");
		properties.setProperty("AltFestivalArcherAggro", "1013");
		properties.setProperty("AltFestivalChestAggro", "1014");
		properties.setProperty("AltFestivalMonsterAggro", "1015");
		properties.setProperty("AltJoinDawnCost", "1016");
		properties.setProperty("AltDawnGatesPdefMult", "1017");
		properties.setProperty("AltDuskGatesPdefMult", "1018");
		properties.setProperty("AltDawnGatesMdefMult", "1019");
		properties.setProperty("AltDuskGatesMdefMult", "1020");
		SevenSignsSettings settings = SevenSignsSettings.from(properties);
		assertThat(settings.festivalMinPlayer()).isEqualTo(1003);
		assertThat(settings.maxPlayerContrib()).isEqualTo(1004L);
		assertThat(settings.festivalManagerStart()).isEqualTo(1005L);
		assertThat(settings.festivalLength()).isEqualTo(1006L);
		assertThat(settings.festivalCycleLength()).isEqualTo(1007L);
		assertThat(settings.festivalFirstSpawn()).isEqualTo(1008L);
		assertThat(settings.festivalFirstSwarm()).isEqualTo(1009L);
		assertThat(settings.festivalSecondSpawn()).isEqualTo(1010L);
		assertThat(settings.festivalSecondSwarm()).isEqualTo(1011L);
		assertThat(settings.festivalChestSpawn()).isEqualTo(1012L);
		assertThat(settings.festivalArcherAggro()).isEqualTo(1013);
		assertThat(settings.festivalChestAggro()).isEqualTo(1014);
		assertThat(settings.festivalMonsterAggro()).isEqualTo(1015);
		assertThat(settings.joinDawnCost()).isEqualTo(1016L);
		assertThat(settings.dawnGatesPdefMult()).isEqualTo(1017d);
		assertThat(settings.duskGatesPdefMult()).isEqualTo(1018d);
		assertThat(settings.dawnGatesMdefMult()).isEqualTo(1019d);
		assertThat(settings.duskGatesMdefMult()).isEqualTo(1020d);
	}

	@Test
	@DisplayName("AltCastleForDawn is read, and only AltCastleForDawn")
	void readsAltCastleForDawn()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltCastleForDawn", "False");
		SevenSignsSettings expected = SevenSignsSettings.from(new L2Properties().setLog(false));
		SevenSignsSettings actual = SevenSignsSettings.from(properties);
		assertThat(actual.castleForDawn()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltCastleForDusk is read, and only AltCastleForDusk")
	void readsAltCastleForDusk()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltCastleForDusk", "False");
		SevenSignsSettings expected = SevenSignsSettings.from(new L2Properties().setLog(false));
		SevenSignsSettings actual = SevenSignsSettings.from(properties);
		assertThat(actual.castleForDusk()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}
}
