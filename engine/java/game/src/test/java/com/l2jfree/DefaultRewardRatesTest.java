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
package com.l2jfree;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.settings.Settings;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.gameobjects.HuntTestPlayers;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.stat.NpcStat;
import com.l2jfree.gameserver.gameobjects.stat.PlayerStat;
import com.l2jfree.gameserver.gameobjects.templates.L2NpcTemplate;
import com.l2jfree.gameserver.model.skills.Stats;

class DefaultRewardRatesTest
{
	private static final int SAMPLE_XP = 100;
	private static final int SAMPLE_SP = 10;

	private final Map<Field, Object> saved = new LinkedHashMap<>();
	private Settings savedSettings;

	@BeforeEach
	void loadShippedRewardDefaults() throws Exception
	{
		// The loaders write legacy static fields. Restore every mutable field so
		// this test cannot change the economy seen by another test in the JVM.
		for (Field field : Config.class.getFields())
			if (Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()))
				saved.put(field, field.get(null));
		savedSettings = Settings.current();
		load("RatesConfig", properties("rates.properties"));
		load("VitalityConfig", properties("vitality.properties"));
	}

	@AfterEach
	void restoreRewardSettings() throws Exception
	{
		for (Map.Entry<Field, Object> entry : saved.entrySet())
			entry.getKey().set(null, entry.getValue());
		WorldServices.publish(settings -> savedSettings);
	}

	@Test
	void shippedDefaultsKeepRewardMultipliersAtOne() throws Exception
	{
		assertThat(Settings.current().vitality().enableVitality()).isFalse();
		for (String name : new String[] {
				"rateXp", "rateSp", "ratePartyXp", "ratePartySp",
				"rateQuestsRewardExpSp", "rateQuestsRewardAdena", "rateQuestsRewardItems",
				"rateDropSealStone", "rateDropAdena", "rateDropAdenaRaid", "rateDropAdenaGrandBoss",
				"rateDropItems", "rateDropItemsRaid", "rateDropItemsGrandBoss", "rateDropItemsJewel",
				"rateDropSpoil", "rateDropSpoilRaid", "rateDropSpoilGrandBoss", "rateDropManor", "rateDropQuest" })
			assertThat(((Number)RatesSettings.class.getMethod(name).invoke(Settings.current().rates())).doubleValue())
					.as(name).isEqualTo(1.0);
	}

	@Test
	void missingVitalityKeyKeepsTheDefaultOff() throws Exception
	{
		load("VitalityConfig", new L2Properties().setLog(false));
		assertThat(Settings.current().vitality().enableVitality()).isFalse();
	}

	@Test
	void fullVitalityDoesNotMultiplyANewPlayersKillReward() throws Exception
	{
		L2Npc mob = mob(SAMPLE_XP, SAMPLE_SP);
		assertThat(mob.getExpReward()).isEqualTo(SAMPLE_XP);
		assertThat(mob.getSpReward()).isEqualTo(SAMPLE_SP);
		PlayerStat player = fullVitality();
		player.addExpAndSp(mob.getExpReward(), mob.getSpReward(), true);
		verify(player).addExpAndSp(SAMPLE_XP, SAMPLE_SP);
	}

	@Test
	void operatorCanEnableTheExistingVitalityMechanic() throws Exception
	{
		L2Properties operator = properties("vitality.properties");
		operator.setProperty("EnableVitality", "True");
		load("VitalityConfig", operator);
		assertThat(Settings.current().vitality().enableVitality()).isTrue();
		PlayerStat player = fullVitality();
		player.addExpAndSp(SAMPLE_XP, SAMPLE_SP, true);
		verify(player).addExpAndSp(SAMPLE_XP * 3, SAMPLE_SP * 3);
	}

	private static L2Properties properties(String file) throws Exception
	{
		return new L2Properties(Files.newInputStream(Path.of("config", file)));
	}

	private static void load(String name, L2Properties properties) throws Exception
	{
		// Exercise the actual loaders without booting a server or changing their visibility.
		Class<?> type = Class.forName(Config.class.getName() + "$" + name);
		var constructor = type.getDeclaredConstructor();
		constructor.setAccessible(true);
		var method = type.getDeclaredMethod("loadImpl", L2Properties.class);
		method.setAccessible(true);
		method.invoke(constructor.newInstance(), properties);
	}

	private static PlayerStat fullVitality()
	{
		PlayerStat player = spy(new PlayerStat(HuntTestPlayers.mockPlayer()));
		player.setVitalityPoints(PlayerStat.MAX_VITALITY_POINTS, true);
		// Observe the actual three-argument multiplier, without level-up, packets or persistence.
		doReturn(true).when(player).addExpAndSp(anyLong(), anyInt());
		return player;
	}

	private static L2Npc mob(int exp, int sp)
	{
		L2NpcTemplate template = mock(L2NpcTemplate.class);
		when(template.getRewardExp()).thenReturn(exp);
		when(template.getRewardSp()).thenReturn(sp);
		L2Npc mob = mock(L2Npc.class);
		NpcStat stat = mock(NpcStat.class);
		when(mob.getTemplate()).thenReturn(template);
		when(mob.getStat()).thenReturn(stat);
		when(stat.calcStat(Stats.MAX_HP, 1, mob, null)).thenReturn(1.0);
		doCallRealMethod().when(mob).getExpReward();
		doCallRealMethod().when(mob).getSpReward();
		return mob;
	}
}
