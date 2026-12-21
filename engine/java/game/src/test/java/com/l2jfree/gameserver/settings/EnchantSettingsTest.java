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

class EnchantSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnchantChanceWeapon", "1001");
		properties.setProperty("EnchantChanceArmor", "1002");
		properties.setProperty("EnchantChanceJewelry", "1003");
		properties.setProperty("EnchantChanceWeaponCrystal", "1005");
		properties.setProperty("EnchantChanceArmorCrystal", "1006");
		properties.setProperty("EnchantChanceJewelryCrystal", "1007");
		properties.setProperty("EnchantChanceWeaponBlessed", "1008");
		properties.setProperty("EnchantChanceArmorBlessed", "1009");
		properties.setProperty("EnchantChanceJewelryBlessed", "1010");
		properties.setProperty("EnchantChanceElement", "1011");
		properties.setProperty("EnchantMaxWeapon", "1014");
		properties.setProperty("EnchantMaxArmor", "1015");
		properties.setProperty("EnchantMaxJewelry", "1016");
		properties.setProperty("EnchantSafeMax", "1017");
		properties.setProperty("EnchantSafeMaxFull", "1018");
		properties.setProperty("EnchantDwarf1Enchantlevel", "1019");
		properties.setProperty("EnchantDwarf2Enchantlevel", "1020");
		properties.setProperty("EnchantDwarf3Enchantlevel", "1021");
		properties.setProperty("EnchantDwarf1Chance", "1022");
		properties.setProperty("EnchantDwarf2Chance", "1023");
		properties.setProperty("EnchantDwarf3Chance", "1024");
		properties.setProperty("AugmentationNGSkillChance", "1026");
		properties.setProperty("AugmentationNGGlowChance", "1027");
		properties.setProperty("AugmentationMidSkillChance", "1028");
		properties.setProperty("AugmentationMidGlowChance", "1029");
		properties.setProperty("AugmentationHighSkillChance", "1030");
		properties.setProperty("AugmentationHighGlowChance", "1031");
		properties.setProperty("AugmentationTopSkillChance", "1032");
		properties.setProperty("AugmentationTopGlowChance", "1033");
		properties.setProperty("AugmentationBaseStatChance", "1034");
		properties.setProperty("AugmentationAccSkillChance", "1035");
		EnchantSettings settings = EnchantSettings.from(properties);
		assertThat(settings.enchantChanceWeapon()).isEqualTo(1001);
		assertThat(settings.enchantChanceArmor()).isEqualTo(1002);
		assertThat(settings.enchantChanceJewelry()).isEqualTo(1003);
		assertThat(settings.enchantChanceWeaponCrystal()).isEqualTo(1005);
		assertThat(settings.enchantChanceArmorCrystal()).isEqualTo(1006);
		assertThat(settings.enchantChanceJewelryCrystal()).isEqualTo(1007);
		assertThat(settings.enchantChanceWeaponBlessed()).isEqualTo(1008);
		assertThat(settings.enchantChanceArmorBlessed()).isEqualTo(1009);
		assertThat(settings.enchantChanceJewelryBlessed()).isEqualTo(1010);
		assertThat(settings.enchantChanceElement()).isEqualTo(1011);
		assertThat(settings.enchantMaxWeapon()).isEqualTo(1014);
		assertThat(settings.enchantMaxArmor()).isEqualTo(1015);
		assertThat(settings.enchantMaxJewelry()).isEqualTo(1016);
		assertThat(settings.enchantSafeMax()).isEqualTo(1017);
		assertThat(settings.enchantSafeMaxFull()).isEqualTo(1018);
		assertThat(settings.enchantDwarf1Enchantlevel()).isEqualTo(1019);
		assertThat(settings.enchantDwarf2Enchantlevel()).isEqualTo(1020);
		assertThat(settings.enchantDwarf3Enchantlevel()).isEqualTo(1021);
		assertThat(settings.enchantDwarf1Chance()).isEqualTo(1022);
		assertThat(settings.enchantDwarf2Chance()).isEqualTo(1023);
		assertThat(settings.enchantDwarf3Chance()).isEqualTo(1024);
		assertThat(settings.augmentationNGSkillChance()).isEqualTo(1026);
		assertThat(settings.augmentationNGGlowChance()).isEqualTo(1027);
		assertThat(settings.augmentationMidSkillChance()).isEqualTo(1028);
		assertThat(settings.augmentationMidGlowChance()).isEqualTo(1029);
		assertThat(settings.augmentationHighSkillChance()).isEqualTo(1030);
		assertThat(settings.augmentationHighGlowChance()).isEqualTo(1031);
		assertThat(settings.augmentationTopSkillChance()).isEqualTo(1032);
		assertThat(settings.augmentationTopGlowChance()).isEqualTo(1033);
		assertThat(settings.augmentationBaseStatChance()).isEqualTo(1034);
		assertThat(settings.augmentationAccSkillChance()).isEqualTo(1035);
	}

	@Test
	@DisplayName("AllowCrystalScroll is read, and only AllowCrystalScroll")
	void readsAllowCrystalScroll()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowCrystalScroll", "True");
		EnchantSettings expected = EnchantSettings.from(new L2Properties().setLog(false));
		EnchantSettings actual = EnchantSettings.from(properties);
		assertThat(actual.allowCrystalScroll()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnchantHeroWeapons is read, and only EnchantHeroWeapons")
	void readsEnchantHeroWeapons()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnchantHeroWeapons", "True");
		EnchantSettings expected = EnchantSettings.from(new L2Properties().setLog(false));
		EnchantSettings actual = EnchantSettings.from(properties);
		assertThat(actual.enchantHeroWeapons()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnchantDwarfSystem is read, and only EnchantDwarfSystem")
	void readsEnchantDwarfSystem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnchantDwarfSystem", "True");
		EnchantSettings expected = EnchantSettings.from(new L2Properties().setLog(false));
		EnchantSettings actual = EnchantSettings.from(properties);
		assertThat(actual.enchantDwarfSystem()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AugmentExcludeNotdone is read, and only AugmentExcludeNotdone")
	void readsAugmentExcludeNotdone()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AugmentExcludeNotdone", "True");
		EnchantSettings expected = EnchantSettings.from(new L2Properties().setLog(false));
		EnchantSettings actual = EnchantSettings.from(properties);
		assertThat(actual.augmentExcludeNotdone()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
