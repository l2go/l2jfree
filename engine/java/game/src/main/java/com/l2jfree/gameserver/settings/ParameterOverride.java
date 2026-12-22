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

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.network.SystemChatChannelId.ChatMode;

/** The settings a GM can change by name while the world runs. */
public final class ParameterOverride
{
	private ParameterOverride()
	{
	}
	
	/** Returns false for a name that cannot be changed. */
	public static boolean apply(String pName, String pValue)
	{
		// Server settings
		if (pName.equalsIgnoreCase("RateXp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateSp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateSp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RatePartyXp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRatePartyXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RatePartySp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRatePartySp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardExpSp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardExpSp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardAdena"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardAdena(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardItems"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardItems(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropAdena"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropAdena(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateConsumableCost"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateConsumableCost(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropItems"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropItems(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropSpoil"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropSpoil(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropManor"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropManor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RateDropQuest"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropQuest(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateKarmaExpLost"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateKarmaExpLost(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateSiegeGuardsPrice"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateSiegeGuardsPrice(Float.parseFloat(pValue))));
		
		else if (pName.equalsIgnoreCase("PlayerDropLimit"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerDropLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDrop"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDrop(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropItem"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropItem(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropEquip"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropEquip(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropEquipWeapon"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropEquipWeapon(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("KarmaDropLimit"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaDropLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDrop"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDrop(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropItem"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropItem(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropEquip"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropEquip(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropEquipWeapon"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropEquipWeapon(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("AutoDestroyDroppedItemAfter"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAutoDestroyDroppedItemAfter(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SaveDroppedItem"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withSaveDroppedItem(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CoordSynchronize"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withCoordSynchronize(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DeleteCharAfterDays"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withDeleteCharAfterDays(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("ChanceToBreak"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withChanceToBreak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ChanceToLevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withChanceToLevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowDiscardItem"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowDiscardItem(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AllowFreight"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowFreight(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowWarehouse"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWarehouse(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowWear"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWear(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("WearDelay"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withWearDelay(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("WearPrice"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withWearPrice(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowWater"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWater(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowRentPet"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowRentPet(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowBoat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowBoat(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowCursedWeapons"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowCursedWeapons(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowManor"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowManor(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowPetWalkers"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowPetWalkers(Boolean.parseBoolean(pValue))));
		
		
		else if (pName.equalsIgnoreCase("ShowNpcLevel"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withShowNpcLevel(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("ForceInventoryUpdate"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withForceInventoryUpdate(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AutoDeleteInvalidQuestData"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAutoDeleteInvalidQuestData(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumOnlineUsers"))
			WorldServices.publish(settings -> settings.withServer(settings.server().withMaximumOnlineUsers(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("ZoneTown"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withZoneTown(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("ShowGMLogin"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withShowGMLogin(Boolean.parseBoolean(pValue))));
		
		// Other settings
		else if (pName.equalsIgnoreCase("UseDeepBlueDropRules"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUseDeepBlueDropRules(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("UseDeepBlueDropRulesRaid"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUseDeepBlueDropRulesRaid(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CancelLesserEffect"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withCancelLesserEffect(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumSlotsForNoDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForNoDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumSlotsForDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumSlotsForGMPlayer"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForGMPlayer(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForNoDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForNoDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForClan"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForClan(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumFreightSlots"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumFreightSlots(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("EnchantChanceWeapon"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeapon(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmor"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowCrystalScroll"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAllowCrystalScroll(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceWeaponCrystal"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeaponCrystal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmorCrystal"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmorCrystal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceWeaponBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeaponBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmorBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmorBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceJewelryBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceJewelryBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceElement"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceElement(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantMaxWeapon"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantMaxWeapon(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantMaxArmor"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantMaxArmor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSafeMax"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantSafeMax(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSafeMaxFull"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantSafeMaxFull(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf1Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf1Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf2Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf2Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf3Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf3Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf1Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf1Chance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf2Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf2Chance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf3Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf3Chance(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("AugmentationNGSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationNGSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationNGGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationNGGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationMidSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationMidSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationMidGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationMidGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationHighSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationHighSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationHighGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationHighGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationTopSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationTopSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationTopGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationTopGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationBaseStatChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationBaseStatChance(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("NPCHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withNPCHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("NPCMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withNPCMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerCpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerCpRegenMultiplier(Double.parseDouble(pValue))));
		
		else if (pName.equalsIgnoreCase("RaidHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("RaidMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("RaidPDefenceMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidPDefenceMultiplier(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RaidMDefenceMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMDefenceMultiplier(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RaidMinionRespawnTime"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMinionRespawnTime(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("StartingAdena"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingAdena(Long.parseLong(pValue))));
		else if (pName.equalsIgnoreCase("StartingLevel"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingLevel(Byte.parseByte(pValue))));
		else if (pName.equalsIgnoreCase("StartingSP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingSP(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("UnstuckInterval"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUnstuckInterval(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TeleportWatchdogTimeout"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withTeleportWatchdogTimeout(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("PlayerSpawnProtection"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerSpawnProtection(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerFakeDeathUpProtection"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerFakeDeathUpProtection(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("PartyXpCutoffMethod"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffMethod(pValue)));
		else if (pName.equalsIgnoreCase("PartyXpCutoffPercent"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffPercent(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PartyXpCutoffLevel"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffLevel(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("RespawnRestoreCP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreCP(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RespawnRestoreHP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreHP(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RespawnRestoreMP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreMP(Double.parseDouble(pValue) / 100)));
		
		else if (pName.equalsIgnoreCase("MaxPvtStoreSellSlotsDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreSellSlotsDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreSellSlotsOther"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreSellSlotsOther(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreBuySlotsDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreBuySlotsDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreBuySlotsOther"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreBuySlotsOther(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("StoreSkillCooltime"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStoreSkillCooltime(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AnnounceMammonSpawn"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withAnnounceMammonSpawn(Boolean.parseBoolean(pValue))));
		
		// Alternative settings
		else if (pName.equalsIgnoreCase("AltGameTiredness"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameTiredness(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreation"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreation(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationSpeed(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationXpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationXpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationRareXpSpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationRareXpSpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationSpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationSpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltWeightLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withWeightLimit(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltBlacksmithUseRecipes"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withBlacksmithUseRecipes(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameSkillLearn"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameSkillLearn(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltMinimumFallHeight"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMinimumFallHeight(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltNbCumulatedBuff"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxBuffAmount(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltBuffTime"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withBuffTime(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltSuccessRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCancelRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("InstantKillEffect2"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withInstantKillEffect2(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltAttackDelay"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAttackDelay(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltFailRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFailRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltBehindRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSuccessRateBehind(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltFrontRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSuccessRateFront(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltDanceTime"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDanceTime(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPAtkSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxPAtkSpeed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxMAtkSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxMAtkSpeed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("GradePenalty"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGradePenalty(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("RemoveCastleCirclets"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withRemoveCastleCirclets(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCancelByHit"))
		{
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCancelByHit(CancelByHit.parse(pValue))));
		}
		
		else if (pName.equalsIgnoreCase("AltShieldBlocks"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withShieldBlocks(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltPerfectShieldBlockRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPerfectShieldBlockRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("Delevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDelevel(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MagicFailures"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMagicFailures(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltMobAgroInPeaceZone"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMobAgroInPeaceZone(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltAttackableNpcs"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAttackableNpcs(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AltGameExponentXp"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameExponentXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltGameExponentSp"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameExponentSp(Float.parseFloat(pValue))));
		
		else if (pName.equalsIgnoreCase("AltGameFreights"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameFreights(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameFreightPrice"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameFreightPrice(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltPartyRange"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPartyRange(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltPartyRange2"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPartyRange2(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("CraftingEnabled"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCraftingEnabled(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ManagerCrystalCount"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withManagerCrystalCount(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SpBookNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSpBookNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LifeCrystalNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withLifeCrystalNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSkillSpBookNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withEnchantSkillSpBookNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLoot"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLoot(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootRaid"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootRaid(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootAdena"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootAdena(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootHerbs"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootHerbs(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanBeKilledInPeaceZone"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanBeKilledInPeaceZone(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanShop"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanShop(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanUseGK"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanUseGK(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanTeleport"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanTeleport(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanTrade"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanTrade(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanUseWareHouse"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanUseWareHouse(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltCastleForDawn"))
			WorldServices.publish(settings -> settings.withSevenSigns(settings.sevenSigns().withCastleForDawn(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltCastleForDusk"))
			WorldServices.publish(settings -> settings.withSevenSigns(settings.sevenSigns().withCastleForDusk(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltFreeTeleporting"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFreeTeleporting(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltSubClassWithoutQuests"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSubClassWithoutQuests(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltSubclassEverywhere"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSubclassEverywhere(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MaxSubclass"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxSubclass(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxSubclassLevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxSubclassLevel(Byte.parseByte(pValue))));
		else if (pName.equalsIgnoreCase("DwarfRecipeLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDwarfRecipeLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CommonRecipeLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCommonRecipeLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleShieldRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleShieldRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ClanHallShieldRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withClanHallShieldRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ApellaArmorsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withApellaArmorsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("OathArmorsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withOathArmorsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CastleLordsCrownRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleLordsCrownRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CastleCircletsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleCircletsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowManaPotions"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAllowManaPotions(Boolean.parseBoolean(pValue))));
		
		// PvP settings
		else if (pName.equalsIgnoreCase("MinKarma"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMinKarma(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxKarma"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMaxKarma(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("XPDivider"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withXPDivider(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("BaseKarmaLost"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withBaseKarmaLost(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("CanGMDropEquipment"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withCanGMDropEquipment(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AwardPKKillPVPPoint"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withAwardPKKillPVPPoint(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MinimumPKRequiredToDrop"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMinimumPKRequiredToDrop(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("GlobalChat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withGlobalChat(ChatMode.valueOf(pValue.toUpperCase()))));
		else if (pName.equalsIgnoreCase("TradeChat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withTradeChat(ChatMode.valueOf(pValue.toUpperCase()))));
		else if (pName.equalsIgnoreCase("GMAdminMenuStyle"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withAdminMenuStyle(pValue)));
		
		
		
		
		
		else if (pName.equalsIgnoreCase("AltFlyingWyvernInSiege"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFlyingWyvernInSiege(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("TimeInADayOfOpenADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeInADayOfOpenADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TimeOfOpeningADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeOfOpeningADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("NurseAntRespawnDelay"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withNurseAntRespawnDelay(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TimeLimitOfInvade"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeLimitOfInvade(Integer.parseInt(pValue))));
		
		// JP fight with Antharas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AppTimeOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withAppTimeOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("OldAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withOldAntharas(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LimitOfWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitOfWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("LimitOfNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitOfNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnStrong"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnStrong(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnStrong"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnStrong(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		
		// JP fight with Baium Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LimitUntilSleep"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitUntilSleep(Integer.parseInt(pValue))));
		
		// fight with Frintezza Custom Setting
		else if (pName.equalsIgnoreCase("IntervalOfFrintezzaSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfFrintezzaSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfNextMonsterFrintezza"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfNextMonsterFrintezza(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobsFrintezza"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfMobsFrintezza(Integer.parseInt(pValue))));
		
		// JP fight with Valakas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AppTimeOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withAppTimeOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CapacityOfLairOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withCapacityOfLairOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		
		// JP fight with sailren Custom Setting
		else if (pName.equalsIgnoreCase("EnableSinglePlayer"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withEnableSinglePlayer(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("FixIntervalOfSailrenSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfSailrenSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfSailrenSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfSailrenSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfNextMonster"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfNextMonster(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobs"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfMobs(Integer.parseInt(pValue))));
		
		// Siege settings
		else if (pName.equalsIgnoreCase("AttackerMaxClans"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withAttackerMaxClans(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DefenderMaxClans"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withDefenderMaxClans(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AttackerRespawn"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withAttackerRespawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DefenderRespawn"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withDefenderRespawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CTLossPenalty"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withCTLossPenalty(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxFlags"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withMaxFlags(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SiegeClanMinLevel"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withSiegeClanMinLevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SiegeLength"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withSiegeLength(Integer.parseInt(pValue))));
		
		// GM options
		else if (pName.equalsIgnoreCase("GMShowAnnouncerName"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withShowAnnouncerName(Boolean.parseBoolean(pValue))));
		
		// Options
		else if (pName.equalsIgnoreCase("ShowHTMLGm"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withShowHTMLGm(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaxPersonalFamePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxPersonalFamePoints(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("FortressZoneFameTaskFrequency"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFortressZoneFameTaskFrequency(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("FortressZoneFameAquirePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFortressZoneFameAquirePoints(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleZoneFameTaskFrequency"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleZoneFameTaskFrequency(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleZoneFameAquirePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleZoneFameAquirePoints(Integer.parseInt(pValue))));
		
		else
			return false;
		return true;
	}
}
