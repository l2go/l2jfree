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

/** The settings of {@code enchant.properties}. A missing key has the default of {@link #from}. */
public record EnchantSettings(
		int enchantChanceWeapon,
		int enchantChanceArmor,
		int enchantChanceJewelry,
		boolean allowCrystalScroll,
		int enchantChanceWeaponCrystal,
		int enchantChanceArmorCrystal,
		int enchantChanceJewelryCrystal,
		int enchantChanceWeaponBlessed,
		int enchantChanceArmorBlessed,
		int enchantChanceJewelryBlessed,
		int enchantChanceElement,
		boolean enchantHeroWeapons,
		boolean enchantDwarfSystem,
		int enchantMaxWeapon,
		int enchantMaxArmor,
		int enchantMaxJewelry,
		int enchantSafeMax,
		int enchantSafeMaxFull,
		int enchantDwarf1Enchantlevel,
		int enchantDwarf2Enchantlevel,
		int enchantDwarf3Enchantlevel,
		int enchantDwarf1Chance,
		int enchantDwarf2Chance,
		int enchantDwarf3Chance,
		boolean augmentExcludeNotdone,
		int augmentationNGSkillChance,
		int augmentationNGGlowChance,
		int augmentationMidSkillChance,
		int augmentationMidGlowChance,
		int augmentationHighSkillChance,
		int augmentationHighGlowChance,
		int augmentationTopSkillChance,
		int augmentationTopGlowChance,
		int augmentationBaseStatChance,
		int augmentationAccSkillChance,
		Set<Integer> augmentationBlackList)
{
	public static EnchantSettings from(L2Properties properties)
	{
		return new EnchantSettings(
				Integer.parseInt(properties.getProperty("EnchantChanceWeapon", "65")),
				Integer.parseInt(properties.getProperty("EnchantChanceArmor", "65")),
				Integer.parseInt(properties.getProperty("EnchantChanceJewelry", "65")),
				Boolean.parseBoolean(properties.getProperty("AllowCrystalScroll", "False")),
				Integer.parseInt(properties.getProperty("EnchantChanceWeaponCrystal", "75")),
				Integer.parseInt(properties.getProperty("EnchantChanceArmorCrystal", "75")),
				Integer.parseInt(properties.getProperty("EnchantChanceJewelryCrystal", "75")),
				Integer.parseInt(properties.getProperty("EnchantChanceWeaponBlessed", "65")),
				Integer.parseInt(properties.getProperty("EnchantChanceArmorBlessed", "65")),
				Integer.parseInt(properties.getProperty("EnchantChanceJewelryBlessed", "65")),
				Integer.parseInt(properties.getProperty("EnchantChanceElement", "50")),
				Boolean.parseBoolean(properties.getProperty("EnchantHeroWeapons", "False")),
				Boolean.parseBoolean(properties.getProperty("EnchantDwarfSystem", "False")),
				Integer.parseInt(properties.getProperty("EnchantMaxWeapon", "255")),
				Integer.parseInt(properties.getProperty("EnchantMaxArmor", "255")),
				Integer.parseInt(properties.getProperty("EnchantMaxJewelry", "255")),
				Integer.parseInt(properties.getProperty("EnchantSafeMax", "3")),
				Integer.parseInt(properties.getProperty("EnchantSafeMaxFull", "4")),
				Integer.parseInt(properties.getProperty("EnchantDwarf1Enchantlevel", "8")),
				Integer.parseInt(properties.getProperty("EnchantDwarf2Enchantlevel", "10")),
				Integer.parseInt(properties.getProperty("EnchantDwarf3Enchantlevel", "12")),
				Integer.parseInt(properties.getProperty("EnchantDwarf1Chance", "15")),
				Integer.parseInt(properties.getProperty("EnchantDwarf2Chance", "15")),
				Integer.parseInt(properties.getProperty("EnchantDwarf3Chance", "15")),
				Boolean.parseBoolean(properties.getProperty("AugmentExcludeNotdone", "False")),
				Integer.parseInt(properties.getProperty("AugmentationNGSkillChance", "15")),
				Integer.parseInt(properties.getProperty("AugmentationNGGlowChance", "0")),
				Integer.parseInt(properties.getProperty("AugmentationMidSkillChance", "30")),
				Integer.parseInt(properties.getProperty("AugmentationMidGlowChance", "40")),
				Integer.parseInt(properties.getProperty("AugmentationHighSkillChance", "45")),
				Integer.parseInt(properties.getProperty("AugmentationHighGlowChance", "70")),
				Integer.parseInt(properties.getProperty("AugmentationTopSkillChance", "60")),
				Integer.parseInt(properties.getProperty("AugmentationTopGlowChance", "100")),
				Integer.parseInt(properties.getProperty("AugmentationBaseStatChance", "1")),
				Integer.parseInt(properties.getProperty("AugmentationAccSkillChance", "0")),
				ItemIds.parse(properties.getProperty("AugmentationBlackList", "6656,6657,6658,6659,6660,6661,6662,8191,10170,10314")));
	}

	public EnchantSettings withEnchantChanceWeapon(int value)
	{
		return new EnchantSettings(value, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceArmor(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, value, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAllowCrystalScroll(boolean value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, value, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceWeaponCrystal(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, value, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceArmorCrystal(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, value, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceWeaponBlessed(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, value, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceArmorBlessed(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, value, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceJewelryBlessed(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, value, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantChanceElement(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, value, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantMaxWeapon(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, value, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantMaxArmor(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, value, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantSafeMax(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, value, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantSafeMaxFull(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, value, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf1Enchantlevel(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, value, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf2Enchantlevel(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, value, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf3Enchantlevel(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, value, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf1Chance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, value, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf2Chance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, value, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withEnchantDwarf3Chance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, value, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationNGSkillChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, value, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationNGGlowChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, value, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationMidSkillChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, value, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationMidGlowChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, value, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationHighSkillChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, value, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationHighGlowChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, value, augmentationTopSkillChance, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationTopSkillChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, value, augmentationTopGlowChance, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationTopGlowChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, value, augmentationBaseStatChance, augmentationAccSkillChance, augmentationBlackList);
	}

	public EnchantSettings withAugmentationBaseStatChance(int value)
	{
		return new EnchantSettings(enchantChanceWeapon, enchantChanceArmor, enchantChanceJewelry, allowCrystalScroll, enchantChanceWeaponCrystal, enchantChanceArmorCrystal, enchantChanceJewelryCrystal, enchantChanceWeaponBlessed, enchantChanceArmorBlessed, enchantChanceJewelryBlessed, enchantChanceElement, enchantHeroWeapons, enchantDwarfSystem, enchantMaxWeapon, enchantMaxArmor, enchantMaxJewelry, enchantSafeMax, enchantSafeMaxFull, enchantDwarf1Enchantlevel, enchantDwarf2Enchantlevel, enchantDwarf3Enchantlevel, enchantDwarf1Chance, enchantDwarf2Chance, enchantDwarf3Chance, augmentExcludeNotdone, augmentationNGSkillChance, augmentationNGGlowChance, augmentationMidSkillChance, augmentationMidGlowChance, augmentationHighSkillChance, augmentationHighGlowChance, augmentationTopSkillChance, augmentationTopGlowChance, value, augmentationAccSkillChance, augmentationBlackList);
	}
}
