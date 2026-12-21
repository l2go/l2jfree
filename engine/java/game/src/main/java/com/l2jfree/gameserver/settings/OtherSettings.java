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

import com.l2jfree.config.L2Properties;
import java.util.Set;

/** The settings of {@code other.properties}. A missing key has the default of {@link #from}. */
public record OtherSettings(
		boolean useDeepBlueDropRules,
		boolean useDeepBlueDropRulesRaid,
		boolean cancelLesserEffect,
		int greatWolfMountLevel,
		boolean allowWyvernUpgrader,
		int maximumSlotsForNoDwarf,
		int maximumSlotsForDwarf,
		int maximumSlotsForGMPlayer,
		boolean increaseWeightLimitByLevel,
		int maximumWarehouseSlotsForNoDwarf,
		int maximumWarehouseSlotsForDwarf,
		int maximumWarehouseSlotsForClan,
		int maximumFreightSlots,
		double nPCHpRegenMultiplier,
		double nPCMpRegenMultiplier,
		double playerHpRegenMultiplier,
		double playerMpRegenMultiplier,
		double playerCpRegenMultiplier,
		double raidHpRegenMultiplier,
		double raidMpRegenMultiplier,
		double raidPDefenceMultiplier,
		double raidMDefenceMultiplier,
		double raidMinionRespawnTime,
		float raidMinRespawnMultiplier,
		float raidMaxRespawnMultiplier,
		long startingAdena,
		byte startingLevel,
		int startingSP,
		int unstuckInterval,
		int teleportWatchdogTimeout,
		int playerSpawnProtection,
		int playerFakeDeathUpProtection,
		String partyXpCutoffMethod,
		double partyXpCutoffPercent,
		int partyXpCutoffLevel,
		int partyMaxLevelDifference,
		double respawnRestoreCP,
		double respawnRestoreHP,
		double respawnRestoreMP,
		boolean respawnRandomInTown,
		int respawnRandomMaxOffset,
		int maxPvtStoreSellSlotsDwarf,
		int maxPvtStoreSellSlotsOther,
		int maxPvtStoreBuySlotsDwarf,
		int maxPvtStoreBuySlotsOther,
		boolean storeSkillCooltime,
		boolean subclassStoreSkillCooltime,
		int sendNOTDONESkills,
		Set<Integer> listPetRentNpc,
		boolean announceMammonSpawn,
		boolean petitioningAllowed,
		int maxPetitionsPerPlayer,
		int maxPetitionsPending,
		boolean jailIsPvp,
		boolean jailDisableChat,
		int deathPenaltyChance,
		boolean bankingEnabled,
		int bankingGoldbarCount,
		int bankingAdenaCount)
{
	public static OtherSettings from(L2Properties properties)
	{
		return new OtherSettings(
				Boolean.parseBoolean(properties.getProperty("UseDeepBlueDropRules", "True")),
				Boolean.parseBoolean(properties.getProperty("UseDeepBlueDropRulesRaid", "True")),
				Boolean.parseBoolean(properties.getProperty("CancelLesserEffect", "True")),
				Integer.parseInt(properties.getProperty("GreatWolfMountLevel", "70")),
				Boolean.parseBoolean(properties.getProperty("AllowWyvernUpgrader", "False")),
				Integer.parseInt(properties.getProperty("MaximumSlotsForNoDwarf", "80")),
				Integer.parseInt(properties.getProperty("MaximumSlotsForDwarf", "100")),
				Integer.parseInt(properties.getProperty("MaximumSlotsForGMPlayer", "250")),
				Boolean.parseBoolean(properties.getProperty("IncreaseWeightLimitByLevel", "false")),
				Integer.parseInt(properties.getProperty("MaximumWarehouseSlotsForNoDwarf", "100")),
				Integer.parseInt(properties.getProperty("MaximumWarehouseSlotsForDwarf", "120")),
				Integer.parseInt(properties.getProperty("MaximumWarehouseSlotsForClan", "150")),
				Integer.parseInt(properties.getProperty("MaximumFreightSlots", "20")),
				Double.parseDouble(properties.getProperty("NPCHpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("NPCMpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("PlayerHpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("PlayerMpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("PlayerCpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("RaidHpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("RaidMpRegenMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("RaidPDefenceMultiplier", "100")) / 100,
				Double.parseDouble(properties.getProperty("RaidMDefenceMultiplier", "100")) / 100,
				Integer.parseInt(properties.getProperty("RaidMinionRespawnTime", "300000")),
				Float.parseFloat(properties.getProperty("RaidMinRespawnMultiplier", "1.0")),
				Float.parseFloat(properties.getProperty("RaidMaxRespawnMultiplier", "1.0")),
				Long.parseLong(properties.getProperty("StartingAdena", "100")),
				Byte.parseByte(properties.getProperty("StartingLevel", "1")),
				Integer.parseInt(properties.getProperty("StartingSP", "0")),
				Integer.parseInt(properties.getProperty("UnstuckInterval", "300")),
				Integer.parseInt(properties.getProperty("TeleportWatchdogTimeout", "0")),
				Integer.parseInt(properties.getProperty("PlayerSpawnProtection", "0")),
				Integer.parseInt(properties.getProperty("PlayerFakeDeathUpProtection", "0")),
				properties.getProperty("PartyXpCutoffMethod", "percentage"),
				Double.parseDouble(properties.getProperty("PartyXpCutoffPercent", "3.")),
				Integer.parseInt(properties.getProperty("PartyXpCutoffLevel", "30")),
				Integer.parseInt(properties.getProperty("PartyMaxLevelDifference", "20")),
				Double.parseDouble(properties.getProperty("RespawnRestoreCP", "0")) / 100,
				Double.parseDouble(properties.getProperty("RespawnRestoreHP", "70")) / 100,
				Double.parseDouble(properties.getProperty("RespawnRestoreMP", "70")) / 100,
				Boolean.parseBoolean(properties.getProperty("RespawnRandomInTown", "False")),
				Integer.parseInt(properties.getProperty("RespawnRandomMaxOffset", "50")),
				Integer.parseInt(properties.getProperty("MaxPvtStoreSellSlotsDwarf", "4")),
				Integer.parseInt(properties.getProperty("MaxPvtStoreSellSlotsOther", "3")),
				Integer.parseInt(properties.getProperty("MaxPvtStoreBuySlotsDwarf", "5")),
				Integer.parseInt(properties.getProperty("MaxPvtStoreBuySlotsOther", "4")),
				Boolean.parseBoolean(properties.getProperty("StoreSkillCooltime", "true")),
				Boolean.parseBoolean(properties.getProperty("SubclassStoreSkillCooltime", "false")),
				Integer.parseInt(properties.getProperty("SendNOTDONESkills", "2")),
				ItemIds.parse(properties.getProperty("ListPetRentNpc", "30827")),
				Boolean.parseBoolean(properties.getProperty("AnnounceMammonSpawn", "True")),
				Boolean.parseBoolean(properties.getProperty("PetitioningAllowed", "True")),
				Integer.parseInt(properties.getProperty("MaxPetitionsPerPlayer", "5")),
				Integer.parseInt(properties.getProperty("MaxPetitionsPending", "25")),
				Boolean.parseBoolean(properties.getProperty("JailIsPvp", "True")),
				Boolean.parseBoolean(properties.getProperty("JailDisableChat", "True")),
				Integer.parseInt(properties.getProperty("DeathPenaltyChance", "20")),
				Boolean.parseBoolean(properties.getProperty("BankingEnabled", "false")),
				Integer.parseInt(properties.getProperty("BankingGoldbarCount", "1")),
				Integer.parseInt(properties.getProperty("BankingAdenaCount", "500000000")));
	}

	public OtherSettings withUseDeepBlueDropRules(boolean value)
	{
		return new OtherSettings(value, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withUseDeepBlueDropRulesRaid(boolean value)
	{
		return new OtherSettings(useDeepBlueDropRules, value, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withCancelLesserEffect(boolean value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, value, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumSlotsForNoDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, value, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumSlotsForDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, value, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumSlotsForGMPlayer(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, value, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumWarehouseSlotsForNoDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, value, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumWarehouseSlotsForDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, value, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumWarehouseSlotsForClan(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, value, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaximumFreightSlots(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, value, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withNPCHpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, value, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withNPCMpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, value, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPlayerHpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, value, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPlayerMpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, value, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPlayerCpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, value, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRaidHpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, value, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRaidMpRegenMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, value, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRaidPDefenceMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, value, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRaidMDefenceMultiplier(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, value, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRaidMinionRespawnTime(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, value, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withStartingAdena(long value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, value, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withStartingLevel(byte value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, value, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withStartingSP(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, value, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withUnstuckInterval(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, value, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withTeleportWatchdogTimeout(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, value, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPlayerSpawnProtection(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, value, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPlayerFakeDeathUpProtection(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, value, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPartyXpCutoffMethod(String value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, value, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPartyXpCutoffPercent(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, value, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withPartyXpCutoffLevel(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, value, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRespawnRestoreCP(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, value, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRespawnRestoreHP(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, value, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withRespawnRestoreMP(double value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, value, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaxPvtStoreSellSlotsDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, value, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaxPvtStoreSellSlotsOther(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, value, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaxPvtStoreBuySlotsDwarf(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, value, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withMaxPvtStoreBuySlotsOther(int value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, value, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withStoreSkillCooltime(boolean value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, value, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, announceMammonSpawn, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}

	public OtherSettings withAnnounceMammonSpawn(boolean value)
	{
		return new OtherSettings(useDeepBlueDropRules, useDeepBlueDropRulesRaid, cancelLesserEffect, greatWolfMountLevel, allowWyvernUpgrader, maximumSlotsForNoDwarf, maximumSlotsForDwarf, maximumSlotsForGMPlayer, increaseWeightLimitByLevel, maximumWarehouseSlotsForNoDwarf, maximumWarehouseSlotsForDwarf, maximumWarehouseSlotsForClan, maximumFreightSlots, nPCHpRegenMultiplier, nPCMpRegenMultiplier, playerHpRegenMultiplier, playerMpRegenMultiplier, playerCpRegenMultiplier, raidHpRegenMultiplier, raidMpRegenMultiplier, raidPDefenceMultiplier, raidMDefenceMultiplier, raidMinionRespawnTime, raidMinRespawnMultiplier, raidMaxRespawnMultiplier, startingAdena, startingLevel, startingSP, unstuckInterval, teleportWatchdogTimeout, playerSpawnProtection, playerFakeDeathUpProtection, partyXpCutoffMethod, partyXpCutoffPercent, partyXpCutoffLevel, partyMaxLevelDifference, respawnRestoreCP, respawnRestoreHP, respawnRestoreMP, respawnRandomInTown, respawnRandomMaxOffset, maxPvtStoreSellSlotsDwarf, maxPvtStoreSellSlotsOther, maxPvtStoreBuySlotsDwarf, maxPvtStoreBuySlotsOther, storeSkillCooltime, subclassStoreSkillCooltime, sendNOTDONESkills, listPetRentNpc, value, petitioningAllowed, maxPetitionsPerPlayer, maxPetitionsPending, jailIsPvp, jailDisableChat, deathPenaltyChance, bankingEnabled, bankingGoldbarCount, bankingAdenaCount);
	}
	
	/** The longest list of items that a client packet may carry: the largest inventory of any kind of player. */
	public int maxItemInPacket()
	{
		return Math.max(maximumSlotsForNoDwarf(), Math.max(maximumSlotsForDwarf(), maximumSlotsForGMPlayer()));
	}
}
