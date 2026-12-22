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

class OtherSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GreatWolfMountLevel", "1004");
		properties.setProperty("MaximumSlotsForNoDwarf", "1006");
		properties.setProperty("MaximumSlotsForDwarf", "1007");
		properties.setProperty("MaximumSlotsForGMPlayer", "1008");
		properties.setProperty("MaximumWarehouseSlotsForNoDwarf", "1010");
		properties.setProperty("MaximumWarehouseSlotsForDwarf", "1011");
		properties.setProperty("MaximumWarehouseSlotsForClan", "1012");
		properties.setProperty("MaximumFreightSlots", "1013");
		properties.setProperty("RaidMinionRespawnTime", "1023");
		properties.setProperty("RaidMinRespawnMultiplier", "1024");
		properties.setProperty("RaidMaxRespawnMultiplier", "1025");
		properties.setProperty("StartingAdena", "1026");
		properties.setProperty("StartingSP", "1028");
		properties.setProperty("UnstuckInterval", "1029");
		properties.setProperty("TeleportWatchdogTimeout", "1030");
		properties.setProperty("PlayerSpawnProtection", "1031");
		properties.setProperty("PlayerFakeDeathUpProtection", "1032");
		properties.setProperty("PartyXpCutoffPercent", "1034");
		properties.setProperty("PartyXpCutoffLevel", "1035");
		properties.setProperty("PartyMaxLevelDifference", "1036");
		properties.setProperty("RespawnRandomMaxOffset", "1041");
		properties.setProperty("MaxPvtStoreSellSlotsDwarf", "1042");
		properties.setProperty("MaxPvtStoreSellSlotsOther", "1043");
		properties.setProperty("MaxPvtStoreBuySlotsDwarf", "1044");
		properties.setProperty("MaxPvtStoreBuySlotsOther", "1045");
		properties.setProperty("SendNOTDONESkills", "1048");
		properties.setProperty("MaxPetitionsPerPlayer", "1052");
		properties.setProperty("MaxPetitionsPending", "1053");
		properties.setProperty("DeathPenaltyChance", "1056");
		properties.setProperty("BankingGoldbarCount", "1058");
		properties.setProperty("BankingAdenaCount", "1059");
		OtherSettings settings = OtherSettings.from(properties);
		assertThat(settings.greatWolfMountLevel()).isEqualTo(1004);
		assertThat(settings.maximumSlotsForNoDwarf()).isEqualTo(1006);
		assertThat(settings.maximumSlotsForDwarf()).isEqualTo(1007);
		assertThat(settings.maximumSlotsForGMPlayer()).isEqualTo(1008);
		assertThat(settings.maximumWarehouseSlotsForNoDwarf()).isEqualTo(1010);
		assertThat(settings.maximumWarehouseSlotsForDwarf()).isEqualTo(1011);
		assertThat(settings.maximumWarehouseSlotsForClan()).isEqualTo(1012);
		assertThat(settings.maximumFreightSlots()).isEqualTo(1013);
		assertThat(settings.raidMinionRespawnTime()).isEqualTo(1023d);
		assertThat(settings.raidMinRespawnMultiplier()).isEqualTo(1024f);
		assertThat(settings.raidMaxRespawnMultiplier()).isEqualTo(1025f);
		assertThat(settings.startingAdena()).isEqualTo(1026L);
		assertThat(settings.startingSP()).isEqualTo(1028);
		assertThat(settings.unstuckInterval()).isEqualTo(1029);
		assertThat(settings.teleportWatchdogTimeout()).isEqualTo(1030);
		assertThat(settings.playerSpawnProtection()).isEqualTo(1031);
		assertThat(settings.playerFakeDeathUpProtection()).isEqualTo(1032);
		assertThat(settings.partyXpCutoffPercent()).isEqualTo(1034d);
		assertThat(settings.partyXpCutoffLevel()).isEqualTo(1035);
		assertThat(settings.partyMaxLevelDifference()).isEqualTo(1036);
		assertThat(settings.respawnRandomMaxOffset()).isEqualTo(1041);
		assertThat(settings.maxPvtStoreSellSlotsDwarf()).isEqualTo(1042);
		assertThat(settings.maxPvtStoreSellSlotsOther()).isEqualTo(1043);
		assertThat(settings.maxPvtStoreBuySlotsDwarf()).isEqualTo(1044);
		assertThat(settings.maxPvtStoreBuySlotsOther()).isEqualTo(1045);
		assertThat(settings.sendNOTDONESkills()).isEqualTo(1048);
		assertThat(settings.maxPetitionsPerPlayer()).isEqualTo(1052);
		assertThat(settings.maxPetitionsPending()).isEqualTo(1053);
		assertThat(settings.deathPenaltyChance()).isEqualTo(1056);
		assertThat(settings.bankingGoldbarCount()).isEqualTo(1058);
		assertThat(settings.bankingAdenaCount()).isEqualTo(1059);
	}

	@Test
	@DisplayName("UseDeepBlueDropRules is read, and only UseDeepBlueDropRules")
	void readsUseDeepBlueDropRules()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("UseDeepBlueDropRules", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.useDeepBlueDropRules()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("UseDeepBlueDropRulesRaid is read, and only UseDeepBlueDropRulesRaid")
	void readsUseDeepBlueDropRulesRaid()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("UseDeepBlueDropRulesRaid", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.useDeepBlueDropRulesRaid()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CancelLesserEffect is read, and only CancelLesserEffect")
	void readsCancelLesserEffect()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CancelLesserEffect", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.cancelLesserEffect()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowWyvernUpgrader is read, and only AllowWyvernUpgrader")
	void readsAllowWyvernUpgrader()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowWyvernUpgrader", "True");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.allowWyvernUpgrader()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("IncreaseWeightLimitByLevel is read, and only IncreaseWeightLimitByLevel")
	void readsIncreaseWeightLimitByLevel()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("IncreaseWeightLimitByLevel", "True");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.increaseWeightLimitByLevel()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("RespawnRandomInTown is read, and only RespawnRandomInTown")
	void readsRespawnRandomInTown()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RespawnRandomInTown", "True");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.respawnRandomInTown()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("StoreSkillCooltime is read, and only StoreSkillCooltime")
	void readsStoreSkillCooltime()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("StoreSkillCooltime", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.storeSkillCooltime()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SubclassStoreSkillCooltime is read, and only SubclassStoreSkillCooltime")
	void readsSubclassStoreSkillCooltime()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SubclassStoreSkillCooltime", "True");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.subclassStoreSkillCooltime()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AnnounceMammonSpawn is read, and only AnnounceMammonSpawn")
	void readsAnnounceMammonSpawn()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AnnounceMammonSpawn", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.announceMammonSpawn()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("PetitioningAllowed is read, and only PetitioningAllowed")
	void readsPetitioningAllowed()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("PetitioningAllowed", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.petitioningAllowed()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("JailIsPvp is read, and only JailIsPvp")
	void readsJailIsPvp()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("JailIsPvp", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.jailIsPvp()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("JailDisableChat is read, and only JailDisableChat")
	void readsJailDisableChat()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("JailDisableChat", "False");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.jailDisableChat()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("BankingEnabled is read, and only BankingEnabled")
	void readsBankingEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("BankingEnabled", "True");
		OtherSettings expected = OtherSettings.from(new L2Properties().setLog(false));
		OtherSettings actual = OtherSettings.from(properties);
		assertThat(actual.bankingEnabled()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
