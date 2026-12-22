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

class AltSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDefaultRestartTown", "1001");
		properties.setProperty("AltGameCreationSpeed", "1004");
		properties.setProperty("AltGameCreationXpRate", "1005");
		properties.setProperty("AltGameCreationRareXpSpRate", "1006");
		properties.setProperty("AltGameCreationSpRate", "1007");
		properties.setProperty("AltWeightLimit", "1008");
		properties.setProperty("AltMinimumFallHeight", "1010");
		properties.setProperty("MaxBuffAmount", "1011");
		properties.setProperty("MaxDanceSongAmount", "1012");
		properties.setProperty("AltPerfectShieldBlockRate", "1017");
		properties.setProperty("InstantKillEffect2", "1023");
		properties.setProperty("AltCancelRate", "1025");
		properties.setProperty("AltFailRate", "1026");
		properties.setProperty("AltSuccessRateBehind", "1027");
		properties.setProperty("AltSuccessRateFront", "1028");
		properties.setProperty("AltAttackDelay", "1029");
		properties.setProperty("AltGameExponentXp", "1030");
		properties.setProperty("AltGameExponentSp", "1031");
		properties.setProperty("ManagerCrystalCount", "1033");
		properties.setProperty("AltGameFreightPrice", "1041");
		properties.setProperty("AltPartyRange", "1044");
		properties.setProperty("AltPartyRange2", "1045");
		properties.setProperty("ChanceToBreak", "1046");
		properties.setProperty("ChanceToLevel", "1047");
		properties.setProperty("AltPlayerProtectionLevel", "1065");
		properties.setProperty("MaxSubclass", "1070");
		properties.setProperty("DwarfRecipeLimit", "1080");
		properties.setProperty("CommonRecipeLimit", "1081");
		properties.setProperty("AltBuffTime", "1084");
		properties.setProperty("AltDanceTime", "1085");
		properties.setProperty("MaxPAtkSpeed", "1090");
		properties.setProperty("MaxMAtkSpeed", "1091");
		properties.setProperty("AltPDamageMages", "1092");
		properties.setProperty("AltMDamageMages", "1093");
		properties.setProperty("AltPDamageFighters", "1094");
		properties.setProperty("AltMDamageFighters", "1095");
		properties.setProperty("AltPDamagePets", "1096");
		properties.setProperty("AltMDamagePets", "1097");
		properties.setProperty("AltPDamageNpc", "1098");
		properties.setProperty("AltMDamageNpc", "1099");
		properties.setProperty("BufferHate", "1100");
		properties.setProperty("UrnTempFail", "1102");
		properties.setProperty("AltPCriticalCap", "1104");
		properties.setProperty("AltMCriticalCap", "1105");
		properties.setProperty("MaxEvasion", "1106");
		properties.setProperty("MaxRunSpeed", "1107");
		properties.setProperty("AltMCritRate", "1108");
		properties.setProperty("AltMCritPvpRate", "1109");
		properties.setProperty("AltPolearmDamageMulti", "1110");
		properties.setProperty("AltPolearmVampiricMulti", "1111");
		properties.setProperty("AltOlyStartTime", "1112");
		properties.setProperty("AltOlyMin", "1113");
		properties.setProperty("AltOlyCPeriod", "1114");
		properties.setProperty("AltOlyBattle", "1115");
		properties.setProperty("AltOlyWperiod", "1116");
		properties.setProperty("AltOlyVperiod", "1117");
		properties.setProperty("AltOlyClassedParticipants", "1119");
		properties.setProperty("AltOlyNonClassedParticipants", "1120");
		properties.setProperty("AltOlyBattleRewItem", "1122");
		properties.setProperty("AltOlyClassedRewItemCount", "1123");
		properties.setProperty("AltOlyNonClassedRewItemCount", "1124");
		properties.setProperty("AltOlyRegistrationDisplayNumber", "1125");
		properties.setProperty("AltOlyGPPerPoint", "1126");
		properties.setProperty("AltOlyHeroPoints", "1127");
		properties.setProperty("AltOlyRank1Points", "1128");
		properties.setProperty("AltOlyRank2Points", "1129");
		properties.setProperty("AltOlyRank3Points", "1130");
		properties.setProperty("AltOlyRank4Points", "1131");
		properties.setProperty("AltOlyRank5Points", "1132");
		properties.setProperty("AltOlyMaxPoints", "1133");
		properties.setProperty("AltOlyEnchantLimit", "1138");
		properties.setProperty("AltManorRefreshTime", "1139");
		properties.setProperty("AltManorRefreshMin", "1140");
		properties.setProperty("AltManorApproveTime", "1141");
		properties.setProperty("AltManorApproveMin", "1142");
		properties.setProperty("AltManorMaintenancePeriod", "1143");
		properties.setProperty("AltManorSavePeriodRate", "1145");
		properties.setProperty("CraftManagerPriceMultiplier", "1149");
		properties.setProperty("CraftManagerDefaultPrice", "1150");
		properties.setProperty("TimeInADayOfOpenADoor", "1151");
		properties.setProperty("TimeOfOpeningADoor", "1152");
		properties.setProperty("TimeLimitOfInvade", "1153");
		properties.setProperty("AltSummonPenaltyRate", "1154");
		properties.setProperty("RiftMinPartySize", "1155");
		properties.setProperty("MaxRiftJumps", "1156");
		properties.setProperty("RiftSpawnDelay", "1157");
		properties.setProperty("AutoJumpsDelayMin", "1158");
		properties.setProperty("AutoJumpsDelayMax", "1159");
		properties.setProperty("RecruitCost", "1160");
		properties.setProperty("SoldierCost", "1161");
		properties.setProperty("OfficerCost", "1162");
		properties.setProperty("CaptainCost", "1163");
		properties.setProperty("CommanderCost", "1164");
		properties.setProperty("HeroCost", "1165");
		properties.setProperty("BossRoomTimeMultiply", "1166");
		properties.setProperty("TimeOfWarmUp", "1170");
		properties.setProperty("NumberOfNecessaryPartyMembers", "1171");
		properties.setProperty("AutoChatDelay", "1173");
		properties.setProperty("MaximumSlotsForPet", "1175");
		properties.setProperty("MaxPersonalFamePoints", "1176");
		properties.setProperty("FortressZoneFameTaskFrequency", "1177");
		properties.setProperty("FortressZoneFameAquirePoints", "1178");
		properties.setProperty("CastleZoneFameTaskFrequency", "1179");
		properties.setProperty("CastleZoneFameAquirePoints", "1180");
		properties.setProperty("AltNaiaRoomDuration", "1189");
		AltSettings settings = AltSettings.from(properties);
		assertThat(settings.defaultRestartTown()).isEqualTo(1001);
		assertThat(settings.gameCreationSpeed()).isEqualTo(1004d);
		assertThat(settings.gameCreationXpRate()).isEqualTo(1005d);
		assertThat(settings.gameCreationRareXpSpRate()).isEqualTo(1006d);
		assertThat(settings.gameCreationSpRate()).isEqualTo(1007d);
		assertThat(settings.weightLimit()).isEqualTo(1008d);
		assertThat(settings.minimumFallHeight()).isEqualTo(1010);
		assertThat(settings.maxBuffAmount()).isEqualTo(1011);
		assertThat(settings.maxDanceSongAmount()).isEqualTo(1012);
		assertThat(settings.perfectShieldBlockRate()).isEqualTo(1017);
		assertThat(settings.instantKillEffect2()).isEqualTo(1023f);
		assertThat(settings.cancelRate()).isEqualTo(1025);
		assertThat(settings.failRate()).isEqualTo(1026);
		assertThat(settings.successRateBehind()).isEqualTo(1027);
		assertThat(settings.successRateFront()).isEqualTo(1028);
		assertThat(settings.attackDelay()).isEqualTo(1029f);
		assertThat(settings.gameExponentXp()).isEqualTo(1030f);
		assertThat(settings.gameExponentSp()).isEqualTo(1031f);
		assertThat(settings.managerCrystalCount()).isEqualTo(1033);
		assertThat(settings.gameFreightPrice()).isEqualTo(1041);
		assertThat(settings.partyRange()).isEqualTo(1044);
		assertThat(settings.partyRange2()).isEqualTo(1045);
		assertThat(settings.chanceToBreak()).isEqualTo(1046);
		assertThat(settings.chanceToLevel()).isEqualTo(1047);
		assertThat(settings.playerProtectionLevel()).isEqualTo(1065);
		assertThat(settings.maxSubclass()).isEqualTo(1070);
		assertThat(settings.dwarfRecipeLimit()).isEqualTo(1080);
		assertThat(settings.commonRecipeLimit()).isEqualTo(1081);
		assertThat(settings.buffTime()).isEqualTo(1084);
		assertThat(settings.danceTime()).isEqualTo(1085);
		assertThat(settings.maxPAtkSpeed()).isEqualTo(1090);
		assertThat(settings.maxMAtkSpeed()).isEqualTo(1091);
		assertThat(settings.pDamageMages()).isEqualTo(1092f);
		assertThat(settings.mDamageMages()).isEqualTo(1093f);
		assertThat(settings.pDamageFighters()).isEqualTo(1094f);
		assertThat(settings.mDamageFighters()).isEqualTo(1095f);
		assertThat(settings.pDamagePets()).isEqualTo(1096f);
		assertThat(settings.mDamagePets()).isEqualTo(1097f);
		assertThat(settings.pDamageNpc()).isEqualTo(1098f);
		assertThat(settings.mDamageNpc()).isEqualTo(1099f);
		assertThat(settings.bufferHate()).isEqualTo(1100);
		assertThat(settings.urnTempFail()).isEqualTo(1102);
		assertThat(settings.pCriticalCap()).isEqualTo(1104);
		assertThat(settings.mCriticalCap()).isEqualTo(1105);
		assertThat(settings.maxEvasion()).isEqualTo(1106);
		assertThat(settings.maxRunSpeed()).isEqualTo(1107);
		assertThat(settings.mCritRate()).isEqualTo(1108f);
		assertThat(settings.mCritPvpRate()).isEqualTo(1109f);
		assertThat(settings.polearmDamageMulti()).isEqualTo(1110d);
		assertThat(settings.polearmVampiricMulti()).isEqualTo(1111d);
		assertThat(settings.olyStartTime()).isEqualTo(1112);
		assertThat(settings.olyMin()).isEqualTo(1113);
		assertThat(settings.olyCPeriod()).isEqualTo(1114);
		assertThat(settings.olyBattle()).isEqualTo(1115);
		assertThat(settings.olyWperiod()).isEqualTo(1116);
		assertThat(settings.olyVperiod()).isEqualTo(1117);
		assertThat(settings.olyClassedParticipants()).isEqualTo(1119);
		assertThat(settings.olyNonClassedParticipants()).isEqualTo(1120);
		assertThat(settings.olyBattleRewItem()).isEqualTo(1122);
		assertThat(settings.olyClassedRewItemCount()).isEqualTo(1123);
		assertThat(settings.olyNonClassedRewItemCount()).isEqualTo(1124);
		assertThat(settings.olyRegistrationDisplayNumber()).isEqualTo(1125);
		assertThat(settings.olyGPPerPoint()).isEqualTo(1126);
		assertThat(settings.olyHeroPoints()).isEqualTo(1127);
		assertThat(settings.olyRank1Points()).isEqualTo(1128);
		assertThat(settings.olyRank2Points()).isEqualTo(1129);
		assertThat(settings.olyRank3Points()).isEqualTo(1130);
		assertThat(settings.olyRank4Points()).isEqualTo(1131);
		assertThat(settings.olyRank5Points()).isEqualTo(1132);
		assertThat(settings.olyMaxPoints()).isEqualTo(1133);
		assertThat(settings.olyEnchantLimit()).isEqualTo(1138);
		assertThat(settings.manorRefreshTime()).isEqualTo(1139);
		assertThat(settings.manorRefreshMin()).isEqualTo(1140);
		assertThat(settings.manorApproveTime()).isEqualTo(1141);
		assertThat(settings.manorApproveMin()).isEqualTo(1142);
		assertThat(settings.manorMaintenancePeriod()).isEqualTo(1143);
		assertThat(settings.manorSavePeriodRate()).isEqualTo(1145);
		assertThat(settings.craftManagerPriceMultiplier()).isEqualTo(1149d);
		assertThat(settings.craftManagerDefaultPrice()).isEqualTo(1150);
		assertThat(settings.timeInADayOfOpenADoor()).isEqualTo(1151);
		assertThat(settings.timeOfOpeningADoor()).isEqualTo(1152);
		assertThat(settings.timeLimitOfInvade()).isEqualTo(1153);
		assertThat(settings.summonPenaltyRate()).isEqualTo(1154f);
		assertThat(settings.riftMinPartySize()).isEqualTo(1155);
		assertThat(settings.maxRiftJumps()).isEqualTo(1156);
		assertThat(settings.riftSpawnDelay()).isEqualTo(1157);
		assertThat(settings.autoJumpsDelayMin()).isEqualTo(1158);
		assertThat(settings.autoJumpsDelayMax()).isEqualTo(1159);
		assertThat(settings.recruitCost()).isEqualTo(1160);
		assertThat(settings.soldierCost()).isEqualTo(1161);
		assertThat(settings.officerCost()).isEqualTo(1162);
		assertThat(settings.captainCost()).isEqualTo(1163);
		assertThat(settings.commanderCost()).isEqualTo(1164);
		assertThat(settings.heroCost()).isEqualTo(1165);
		assertThat(settings.bossRoomTimeMultiply()).isEqualTo(1166f);
		assertThat(settings.timeOfWarmUp()).isEqualTo(1170);
		assertThat(settings.numberOfNecessaryPartyMembers()).isEqualTo(1171);
		assertThat(settings.autoChatDelay()).isEqualTo(1173);
		assertThat(settings.maximumSlotsForPet()).isEqualTo(1175);
		assertThat(settings.maxPersonalFamePoints()).isEqualTo(1176);
		assertThat(settings.fortressZoneFameTaskFrequency()).isEqualTo(1177);
		assertThat(settings.fortressZoneFameAquirePoints()).isEqualTo(1178);
		assertThat(settings.castleZoneFameTaskFrequency()).isEqualTo(1179);
		assertThat(settings.castleZoneFameAquirePoints()).isEqualTo(1180);
		assertThat(settings.naiaRoomDuration()).isEqualTo(1189);
	}

	@Test
	@DisplayName("AltGameTiredness is read, and only AltGameTiredness")
	void readsAltGameTiredness()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameTiredness", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameTiredness()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltGameCreation is read, and only AltGameCreation")
	void readsAltGameCreation()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameCreation", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameCreation()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltBlacksmithUseRecipes is read, and only AltBlacksmithUseRecipes")
	void readsAltBlacksmithUseRecipes()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltBlacksmithUseRecipes", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.blacksmithUseRecipes()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DanceCancelBuff is read, and only DanceCancelBuff")
	void readsDanceCancelBuff()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DanceCancelBuff", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.danceCancelBuff()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltGameSkillLearn is read, and only AltGameSkillLearn")
	void readsAltGameSkillLearn()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameSkillLearn", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameSkillLearn()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltShieldBlocks is read, and only AltShieldBlocks")
	void readsAltShieldBlocks()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltShieldBlocks", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.shieldBlocks()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltItemSkillsNotInfluenced is read, and only AltItemSkillsNotInfluenced")
	void readsAltItemSkillsNotInfluenced()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltItemSkillsNotInfluenced", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.itemSkillsNotInfluenced()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("Delevel is read, and only Delevel")
	void readsDelevel()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("Delevel", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.delevel()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("MagicFailures is read, and only MagicFailures")
	void readsMagicFailures()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("MagicFailures", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.magicFailures()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltMobAgroInPeaceZone is read, and only AltMobAgroInPeaceZone")
	void readsAltMobAgroInPeaceZone()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltMobAgroInPeaceZone", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.mobAgroInPeaceZone()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltAttackableNpcs is read, and only AltAttackableNpcs")
	void readsAltAttackableNpcs()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltAttackableNpcs", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.attackableNpcs()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltGameDaggerFormula is read, and only AltGameDaggerFormula")
	void readsAltGameDaggerFormula()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameDaggerFormula", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameDaggerFormula()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SpawnWyvernManager is read, and only SpawnWyvernManager")
	void readsSpawnWyvernManager()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SpawnWyvernManager", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.spawnWyvernManager()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SpawnClassMaster is read, and only SpawnClassMaster")
	void readsSpawnClassMaster()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SpawnClassMaster", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.spawnClassMaster()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ClassMasterUpdateStrider is read, and only ClassMasterUpdateStrider")
	void readsClassMasterUpdateStrider()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClassMasterUpdateStrider", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.classMasterUpdateStrider()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("L2JClassMaster is read, and only L2JClassMaster")
	void readsL2JClassMaster()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("L2JClassMaster", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.l2JClassMaster()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ClassMasterEntireTree is read, and only ClassMasterEntireTree")
	void readsClassMasterEntireTree()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClassMasterEntireTree", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.classMasterEntireTree()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltClassMaster is read, and only AltClassMaster")
	void readsAltClassMaster()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltClassMaster", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.classMaster()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltGameFreights is read, and only AltGameFreights")
	void readsAltGameFreights()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameFreights", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameFreights()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("RemoveCastleCirclets is read, and only RemoveCastleCirclets")
	void readsRemoveCastleCirclets()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RemoveCastleCirclets", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.removeCastleCirclets()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltOnlyClanleaderCanSitOnThrone is read, and only AltOnlyClanleaderCanSitOnThrone")
	void readsAltOnlyClanleaderCanSitOnThrone()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltOnlyClanleaderCanSitOnThrone", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.onlyClanleaderCanSitOnThrone()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CraftingEnabled is read, and only CraftingEnabled")
	void readsCraftingEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CraftingEnabled", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.craftingEnabled()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("FameForDeadPlayers is read, and only FameForDeadPlayers")
	void readsFameForDeadPlayers()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("FameForDeadPlayers", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.fameForDeadPlayers()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltFlyingWyvernInSiege is read, and only AltFlyingWyvernInSiege")
	void readsAltFlyingWyvernInSiege()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltFlyingWyvernInSiege", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.flyingWyvernInSiege()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SpBookNeeded is read, and only SpBookNeeded")
	void readsSpBookNeeded()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SpBookNeeded", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.spBookNeeded()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("LifeCrystalNeeded is read, and only LifeCrystalNeeded")
	void readsLifeCrystalNeeded()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("LifeCrystalNeeded", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.lifeCrystalNeeded()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnchantSkillSpBookNeeded is read, and only EnchantSkillSpBookNeeded")
	void readsEnchantSkillSpBookNeeded()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnchantSkillSpBookNeeded", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.enchantSkillSpBookNeeded()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DivineInspirationSpBookNeeded is read, and only DivineInspirationSpBookNeeded")
	void readsDivineInspirationSpBookNeeded()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DivineInspirationSpBookNeeded", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.divineInspirationSpBookNeeded()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLoot is read, and only AutoLoot")
	void readsAutoLoot()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLoot", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLoot()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLootRaid is read, and only AutoLootRaid")
	void readsAutoLootRaid()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLootRaid", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLootRaid()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLootAdena is read, and only AutoLootAdena")
	void readsAutoLootAdena()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLootAdena", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLootAdena()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLootHerbs is read, and only AutoLootHerbs")
	void readsAutoLootHerbs()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLootHerbs", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLootHerbs()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanBeKilledInPeaceZone is read, and only AltKarmaPlayerCanBeKilledInPeaceZone")
	void readsAltKarmaPlayerCanBeKilledInPeaceZone()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanBeKilledInPeaceZone", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanBeKilledInPeaceZone()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanShop is read, and only AltKarmaPlayerCanShop")
	void readsAltKarmaPlayerCanShop()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanShop", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanShop()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanUseGK is read, and only AltKarmaPlayerCanUseGK")
	void readsAltKarmaPlayerCanUseGK()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanUseGK", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanUseGK()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanTeleport is read, and only AltKarmaPlayerCanTeleport")
	void readsAltKarmaPlayerCanTeleport()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanTeleport", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanTeleport()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanTrade is read, and only AltKarmaPlayerCanTrade")
	void readsAltKarmaPlayerCanTrade()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanTrade", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanTrade()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKarmaPlayerCanUseWareHouse is read, and only AltKarmaPlayerCanUseWareHouse")
	void readsAltKarmaPlayerCanUseWareHouse()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKarmaPlayerCanUseWareHouse", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.karmaPlayerCanUseWareHouse()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltFreeTeleporting is read, and only AltFreeTeleporting")
	void readsAltFreeTeleporting()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltFreeTeleporting", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.freeTeleporting()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltRecommend is read, and only AltRecommend")
	void readsAltRecommend()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltRecommend", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.recommend()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltSubClassWithoutQuests is read, and only AltSubClassWithoutQuests")
	void readsAltSubClassWithoutQuests()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltSubClassWithoutQuests", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.subClassWithoutQuests()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltSubclassEverywhere is read, and only AltSubclassEverywhere")
	void readsAltSubclassEverywhere()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltSubclassEverywhere", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.subclassEverywhere()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltGameViewNpc is read, and only AltGameViewNpc")
	void readsAltGameViewNpc()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltGameViewNpc", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gameViewNpc()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltMembersCanWithdrawFromClanWH is read, and only AltMembersCanWithdrawFromClanWH")
	void readsAltMembersCanWithdrawFromClanWH()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltMembersCanWithdrawFromClanWH", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.membersCanWithdrawFromClanWH()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CastleShieldRestriction is read, and only CastleShieldRestriction")
	void readsCastleShieldRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CastleShieldRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.castleShieldRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ClanHallShieldRestriction is read, and only ClanHallShieldRestriction")
	void readsClanHallShieldRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClanHallShieldRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.clanHallShieldRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ApellaArmorsRestriction is read, and only ApellaArmorsRestriction")
	void readsApellaArmorsRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ApellaArmorsRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.apellaArmorsRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("OathArmorsRestriction is read, and only OathArmorsRestriction")
	void readsOathArmorsRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("OathArmorsRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.oathArmorsRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CastleLordsCrownRestriction is read, and only CastleLordsCrownRestriction")
	void readsCastleLordsCrownRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CastleLordsCrownRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.castleLordsCrownRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CastleCircletsRestriction is read, and only CastleCircletsRestriction")
	void readsCastleCircletsRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CastleCircletsRestriction", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.castleCircletsRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("StrictHeroSystem is read, and only StrictHeroSystem")
	void readsStrictHeroSystem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("StrictHeroSystem", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.strictHeroSystem()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("StrictSevenSigns is read, and only StrictSevenSigns")
	void readsStrictSevenSigns()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("StrictSevenSigns", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.strictSevenSigns()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltDanceMpConsume is read, and only AltDanceMpConsume")
	void readsAltDanceMpConsume()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDanceMpConsume", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.danceMpConsume()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SpawnSiegeGuard is read, and only SpawnSiegeGuard")
	void readsSpawnSiegeGuard()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SpawnSiegeGuard", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.spawnSiegeGuard()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLearnSkills is read, and only AutoLearnSkills")
	void readsAutoLearnSkills()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLearnSkills", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLearnSkills()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoLearnDivineInspiration is read, and only AutoLearnDivineInspiration")
	void readsAutoLearnDivineInspiration()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoLearnDivineInspiration", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.autoLearnDivineInspiration()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GradePenalty is read, and only GradePenalty")
	void readsGradePenalty()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GradePenalty", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.gradePenalty()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DisableRaidBossPetrification is read, and only DisableRaidBossPetrification")
	void readsDisableRaidBossPetrification()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DisableRaidBossPetrification", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.disableRaidBossPetrification()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltOlySameIp is read, and only AltOlySameIp")
	void readsAltOlySameIp()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltOlySameIp", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.olySameIp()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltOlyRemoveCubics is read, and only AltOlyRemoveCubics")
	void readsAltOlyRemoveCubics()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltOlyRemoveCubics", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.olyRemoveCubics()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AlyOlyLogFights is read, and only AlyOlyLogFights")
	void readsAlyOlyLogFights()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AlyOlyLogFights", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.alyOlyLogFights()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltOlyShowMonthlyWinners is read, and only AltOlyShowMonthlyWinners")
	void readsAltOlyShowMonthlyWinners()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltOlyShowMonthlyWinners", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.olyShowMonthlyWinners()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltOlyAnnounceGames is read, and only AltOlyAnnounceGames")
	void readsAltOlyAnnounceGames()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltOlyAnnounceGames", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.olyAnnounceGames()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltManorSaveAllActions is read, and only AltManorSaveAllActions")
	void readsAltManorSaveAllActions()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltManorSaveAllActions", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.manorSaveAllActions()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CraftManagerDwarvenCraft is read, and only CraftManagerDwarvenCraft")
	void readsCraftManagerDwarvenCraft()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CraftManagerDwarvenCraft", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.craftManagerDwarvenCraft()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CraftManagerCommonCraft is read, and only CraftManagerCommonCraft")
	void readsCraftManagerCommonCraft()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CraftManagerCommonCraft", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.craftManagerCommonCraft()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CraftManagerCrystallize is read, and only CraftManagerCrystallize")
	void readsCraftManagerCrystallize()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CraftManagerCrystallize", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.craftManagerCrystallize()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowManaPotions is read, and only AllowManaPotions")
	void readsAllowManaPotions()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowManaPotions", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.allowManaPotions()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EverybodyCanUseSpecPets is read, and only EverybodyCanUseSpecPets")
	void readsEverybodyCanUseSpecPets()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EverybodyCanUseSpecPets", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.everybodyCanUseSpecPets()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CastleTaxChangeDelayed is read, and only CastleTaxChangeDelayed")
	void readsCastleTaxChangeDelayed()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CastleTaxChangeDelayed", "False");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.castleTaxChangeDelayed()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltClanHallSiegeReputation is read, and only AltClanHallSiegeReputation")
	void readsAltClanHallSiegeReputation()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltClanHallSiegeReputation", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.clanHallSiegeReputation()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltShowFullHennaList is read, and only AltShowFullHennaList")
	void readsAltShowFullHennaList()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltShowFullHennaList", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.showFullHennaList()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltShowRestartTown is read, and only AltShowRestartTown")
	void readsAltShowRestartTown()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltShowRestartTown", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.showRestartTown()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltAllowAutoFishShot is read, and only AltAllowAutoFishShot")
	void readsAltAllowAutoFishShot()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltAllowAutoFishShot", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.allowAutoFishShot()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltEnableEnchantedWeaponOnMonsters is read, and only AltEnableEnchantedWeaponOnMonsters")
	void readsAltEnableEnchantedWeaponOnMonsters()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltEnableEnchantedWeaponOnMonsters", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.enableEnchantedWeaponOnMonsters()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltKeepItemBuffs is read, and only AltKeepItemBuffs")
	void readsAltKeepItemBuffs()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltKeepItemBuffs", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.keepItemBuffs()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowNaiaMultiPartyInvasion is read, and only AllowNaiaMultiPartyInvasion")
	void readsAllowNaiaMultiPartyInvasion()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowNaiaMultiPartyInvasion", "True");
		AltSettings expected = AltSettings.from(new L2Properties().setLog(false));
		AltSettings actual = AltSettings.from(properties);
		assertThat(actual.allowNaiaMultiPartyInvasion()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
