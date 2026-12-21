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

/** The settings of {@code rates.properties}. A missing key has the default of {@link #from}. */
public record RatesSettings(
		float rateXp,
		float rateSp,
		float ratePartyXp,
		float ratePartySp,
		float rateQuestsRewardExpSp,
		float rateQuestsRewardAdena,
		float rateQuestsRewardItems,
		float rateDropSealStone,
		float rateDropAdena,
		float rateDropAdenaRaid,
		float rateDropAdenaGrandBoss,
		float rateConsumableCost,
		float rateCraftCost,
		int rateMasterwork,
		int rateCriticalCraftChance,
		int rateCriticalCraftMutliplier,
		float rateDropItems,
		float rateDropItemsRaid,
		float rateDropItemsGrandBoss,
		float rateDropItemsJewel,
		float rateDropSpoil,
		float rateDropSpoilRaid,
		float rateDropSpoilGrandBoss,
		int rateDropManor,
		float rateDropQuest,
		int rateExtractFish,
		float rateRunSpeed,
		float rateKarmaExpLost,
		float rateSiegeGuardsPrice,
		float rateCommonHerbs,
		float rateHpMpHerbs,
		float rateGreaterHerbs,
		float rateSuperiorHerbs,
		float rateSpecialHerbs,
		int playerDropLimit,
		int playerRateDrop,
		int playerRateDropItem,
		int playerRateDropEquip,
		int playerRateDropEquipWeapon,
		float petXpRate,
		float petFoodRate,
		float sinEaterXpRate,
		int karmaDropLimit,
		int karmaRateDrop,
		int karmaRateDropItem,
		int karmaRateDropEquip,
		int karmaRateDropEquipWeapon,
		ExperienceLoss playerXPPercentLost,
		boolean adenaInsteadOfMoreItems)
{
	public static RatesSettings from(L2Properties properties)
	{
		return new RatesSettings(
				Float.parseFloat(properties.getProperty("RateXp", "1.")),
				Float.parseFloat(properties.getProperty("RateSp", "1.")),
				Float.parseFloat(properties.getProperty("RatePartyXp", "1.")),
				Float.parseFloat(properties.getProperty("RatePartySp", "1.")),
				Float.parseFloat(properties.getProperty("RateQuestsRewardExpSp", "1.")),
				Float.parseFloat(properties.getProperty("RateQuestsRewardAdena", "1.")),
				Float.parseFloat(properties.getProperty("RateQuestsRewardItems", "1.")),
				Float.parseFloat(properties.getProperty("RateDropSealStone", "1.")),
				Float.parseFloat(properties.getProperty("RateDropAdena", "1.")),
				Float.parseFloat(properties.getProperty("RateDropAdenaRaid", "1.")),
				Float.parseFloat(properties.getProperty("RateDropAdenaGrandBoss", "1.")),
				Float.parseFloat(properties.getProperty("RateConsumableCost", "1.")),
				Float.parseFloat(properties.getProperty("RateCraftCost", "1.")),
				Integer.parseInt(properties.getProperty("RateMasterwork", "20")),
				Integer.parseInt(properties.getProperty("RateCriticalCraftChance", "5")),
				Integer.parseInt(properties.getProperty("RateCriticalCraftMutliplier", "2")),
				Float.parseFloat(properties.getProperty("RateDropItems", "1.")),
				Float.parseFloat(properties.getProperty("RateDropItemsRaid", "1.")),
				Float.parseFloat(properties.getProperty("RateDropItemsGrandBoss", "1.")),
				Float.parseFloat(properties.getProperty("RateDropItemsJewel", "1.")),
				Float.parseFloat(properties.getProperty("RateDropSpoil", "1.")),
				Float.parseFloat(properties.getProperty("RateDropSpoilRaid", "1.")),
				Float.parseFloat(properties.getProperty("RateDropSpoilGrandBoss", "1.")),
				Integer.parseInt(properties.getProperty("RateDropManor", "1")),
				Float.parseFloat(properties.getProperty("RateDropQuest", "1.")),
				Integer.parseInt(properties.getProperty("RateExtractFish", "1")),
				Float.parseFloat(properties.getProperty("RateRunSpeed", "1.")),
				Float.parseFloat(properties.getProperty("RateKarmaExpLost", "1.")),
				Float.parseFloat(properties.getProperty("RateSiegeGuardsPrice", "1.")),
				Float.parseFloat(properties.getProperty("RateCommonHerbs", "15.")),
				Float.parseFloat(properties.getProperty("RateHpMpHerbs", "10.")),
				Float.parseFloat(properties.getProperty("RateGreaterHerbs", "4.")),
				Float.parseFloat(properties.getProperty("RateSuperiorHerbs", "0.8")) * 10,
				Float.parseFloat(properties.getProperty("RateSpecialHerbs", "0.2")) * 10,
				Integer.parseInt(properties.getProperty("PlayerDropLimit", "3")),
				Integer.parseInt(properties.getProperty("PlayerRateDrop", "5")),
				Integer.parseInt(properties.getProperty("PlayerRateDropItem", "70")),
				Integer.parseInt(properties.getProperty("PlayerRateDropEquip", "25")),
				Integer.parseInt(properties.getProperty("PlayerRateDropEquipWeapon", "5")),
				Float.parseFloat(properties.getProperty("PetXpRate", "1.")),
				Float.parseFloat(properties.getProperty("PetFoodRate", "1")),
				Float.parseFloat(properties.getProperty("SinEaterXpRate", "1.")),
				Integer.parseInt(properties.getProperty("KarmaDropLimit", "10")),
				Integer.parseInt(properties.getProperty("KarmaRateDrop", "70")),
				Integer.parseInt(properties.getProperty("KarmaRateDropItem", "50")),
				Integer.parseInt(properties.getProperty("KarmaRateDropEquip", "40")),
				Integer.parseInt(properties.getProperty("KarmaRateDropEquipWeapon", "10")),
				ExperienceLoss.parse(properties.getProperty("PlayerXPPercentLost", "0,39-7.0;40,75-4.0;76,76-2.5;77,77-2.0;78,78-1.5")),
				Boolean.parseBoolean(properties.getProperty("AdenaInsteadOfMoreItems", "False")));
	}

	public RatesSettings withRateXp(float value)
	{
		return new RatesSettings(value, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateSp(float value)
	{
		return new RatesSettings(rateXp, value, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRatePartyXp(float value)
	{
		return new RatesSettings(rateXp, rateSp, value, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRatePartySp(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, value, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateQuestsRewardExpSp(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, value, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateQuestsRewardAdena(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, value, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateQuestsRewardItems(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, value, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateDropAdena(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, value, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateConsumableCost(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, value, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateDropItems(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, value, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateDropSpoil(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, value, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateDropManor(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, value, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateDropQuest(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, value, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateKarmaExpLost(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, value, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withRateSiegeGuardsPrice(float value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, value, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withPlayerDropLimit(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, value, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withPlayerRateDrop(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, value, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withPlayerRateDropItem(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, value, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withPlayerRateDropEquip(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, value, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withPlayerRateDropEquipWeapon(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, value, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withKarmaDropLimit(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, value, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withKarmaRateDrop(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, value, karmaRateDropItem, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withKarmaRateDropItem(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, value, karmaRateDropEquip, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withKarmaRateDropEquip(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, value, karmaRateDropEquipWeapon, playerXPPercentLost, adenaInsteadOfMoreItems);
	}

	public RatesSettings withKarmaRateDropEquipWeapon(int value)
	{
		return new RatesSettings(rateXp, rateSp, ratePartyXp, ratePartySp, rateQuestsRewardExpSp, rateQuestsRewardAdena, rateQuestsRewardItems, rateDropSealStone, rateDropAdena, rateDropAdenaRaid, rateDropAdenaGrandBoss, rateConsumableCost, rateCraftCost, rateMasterwork, rateCriticalCraftChance, rateCriticalCraftMutliplier, rateDropItems, rateDropItemsRaid, rateDropItemsGrandBoss, rateDropItemsJewel, rateDropSpoil, rateDropSpoilRaid, rateDropSpoilGrandBoss, rateDropManor, rateDropQuest, rateExtractFish, rateRunSpeed, rateKarmaExpLost, rateSiegeGuardsPrice, rateCommonHerbs, rateHpMpHerbs, rateGreaterHerbs, rateSuperiorHerbs, rateSpecialHerbs, playerDropLimit, playerRateDrop, playerRateDropItem, playerRateDropEquip, playerRateDropEquipWeapon, petXpRate, petFoodRate, sinEaterXpRate, karmaDropLimit, karmaRateDrop, karmaRateDropItem, karmaRateDropEquip, value, playerXPPercentLost, adenaInsteadOfMoreItems);
	}
}
