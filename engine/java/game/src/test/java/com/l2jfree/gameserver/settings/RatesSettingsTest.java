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

class RatesSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RateXp", "1001");
		properties.setProperty("RateSp", "1002");
		properties.setProperty("RatePartyXp", "1003");
		properties.setProperty("RatePartySp", "1004");
		properties.setProperty("RateQuestsRewardExpSp", "1005");
		properties.setProperty("RateQuestsRewardAdena", "1006");
		properties.setProperty("RateQuestsRewardItems", "1007");
		properties.setProperty("RateDropSealStone", "1008");
		properties.setProperty("RateDropAdena", "1009");
		properties.setProperty("RateDropAdenaRaid", "1010");
		properties.setProperty("RateDropAdenaGrandBoss", "1011");
		properties.setProperty("RateConsumableCost", "1012");
		properties.setProperty("RateCraftCost", "1013");
		properties.setProperty("RateMasterwork", "1014");
		properties.setProperty("RateCriticalCraftChance", "1015");
		properties.setProperty("RateCriticalCraftMutliplier", "1016");
		properties.setProperty("RateDropItems", "1017");
		properties.setProperty("RateDropItemsRaid", "1018");
		properties.setProperty("RateDropItemsGrandBoss", "1019");
		properties.setProperty("RateDropItemsJewel", "1020");
		properties.setProperty("RateDropSpoil", "1021");
		properties.setProperty("RateDropSpoilRaid", "1022");
		properties.setProperty("RateDropSpoilGrandBoss", "1023");
		properties.setProperty("RateDropManor", "1024");
		properties.setProperty("RateDropQuest", "1025");
		properties.setProperty("RateExtractFish", "1026");
		properties.setProperty("RateRunSpeed", "1027");
		properties.setProperty("RateKarmaExpLost", "1028");
		properties.setProperty("RateSiegeGuardsPrice", "1029");
		properties.setProperty("RateCommonHerbs", "1030");
		properties.setProperty("RateHpMpHerbs", "1031");
		properties.setProperty("RateGreaterHerbs", "1032");
		properties.setProperty("PlayerDropLimit", "1035");
		properties.setProperty("PlayerRateDrop", "1036");
		properties.setProperty("PlayerRateDropItem", "1037");
		properties.setProperty("PlayerRateDropEquip", "1038");
		properties.setProperty("PlayerRateDropEquipWeapon", "1039");
		properties.setProperty("PetXpRate", "1040");
		properties.setProperty("PetFoodRate", "1041");
		properties.setProperty("SinEaterXpRate", "1042");
		properties.setProperty("KarmaDropLimit", "1043");
		properties.setProperty("KarmaRateDrop", "1044");
		properties.setProperty("KarmaRateDropItem", "1045");
		properties.setProperty("KarmaRateDropEquip", "1046");
		properties.setProperty("KarmaRateDropEquipWeapon", "1047");
		RatesSettings settings = RatesSettings.from(properties);
		assertThat(settings.rateXp()).isEqualTo(1001f);
		assertThat(settings.rateSp()).isEqualTo(1002f);
		assertThat(settings.ratePartyXp()).isEqualTo(1003f);
		assertThat(settings.ratePartySp()).isEqualTo(1004f);
		assertThat(settings.rateQuestsRewardExpSp()).isEqualTo(1005f);
		assertThat(settings.rateQuestsRewardAdena()).isEqualTo(1006f);
		assertThat(settings.rateQuestsRewardItems()).isEqualTo(1007f);
		assertThat(settings.rateDropSealStone()).isEqualTo(1008f);
		assertThat(settings.rateDropAdena()).isEqualTo(1009f);
		assertThat(settings.rateDropAdenaRaid()).isEqualTo(1010f);
		assertThat(settings.rateDropAdenaGrandBoss()).isEqualTo(1011f);
		assertThat(settings.rateConsumableCost()).isEqualTo(1012f);
		assertThat(settings.rateCraftCost()).isEqualTo(1013f);
		assertThat(settings.rateMasterwork()).isEqualTo(1014);
		assertThat(settings.rateCriticalCraftChance()).isEqualTo(1015);
		assertThat(settings.rateCriticalCraftMutliplier()).isEqualTo(1016);
		assertThat(settings.rateDropItems()).isEqualTo(1017f);
		assertThat(settings.rateDropItemsRaid()).isEqualTo(1018f);
		assertThat(settings.rateDropItemsGrandBoss()).isEqualTo(1019f);
		assertThat(settings.rateDropItemsJewel()).isEqualTo(1020f);
		assertThat(settings.rateDropSpoil()).isEqualTo(1021f);
		assertThat(settings.rateDropSpoilRaid()).isEqualTo(1022f);
		assertThat(settings.rateDropSpoilGrandBoss()).isEqualTo(1023f);
		assertThat(settings.rateDropManor()).isEqualTo(1024);
		assertThat(settings.rateDropQuest()).isEqualTo(1025f);
		assertThat(settings.rateExtractFish()).isEqualTo(1026);
		assertThat(settings.rateRunSpeed()).isEqualTo(1027f);
		assertThat(settings.rateKarmaExpLost()).isEqualTo(1028f);
		assertThat(settings.rateSiegeGuardsPrice()).isEqualTo(1029f);
		assertThat(settings.rateCommonHerbs()).isEqualTo(1030f);
		assertThat(settings.rateHpMpHerbs()).isEqualTo(1031f);
		assertThat(settings.rateGreaterHerbs()).isEqualTo(1032f);
		assertThat(settings.playerDropLimit()).isEqualTo(1035);
		assertThat(settings.playerRateDrop()).isEqualTo(1036);
		assertThat(settings.playerRateDropItem()).isEqualTo(1037);
		assertThat(settings.playerRateDropEquip()).isEqualTo(1038);
		assertThat(settings.playerRateDropEquipWeapon()).isEqualTo(1039);
		assertThat(settings.petXpRate()).isEqualTo(1040f);
		assertThat(settings.petFoodRate()).isEqualTo(1041f);
		assertThat(settings.sinEaterXpRate()).isEqualTo(1042f);
		assertThat(settings.karmaDropLimit()).isEqualTo(1043);
		assertThat(settings.karmaRateDrop()).isEqualTo(1044);
		assertThat(settings.karmaRateDropItem()).isEqualTo(1045);
		assertThat(settings.karmaRateDropEquip()).isEqualTo(1046);
		assertThat(settings.karmaRateDropEquipWeapon()).isEqualTo(1047);
	}

	@Test
	@DisplayName("AdenaInsteadOfMoreItems is read, and only AdenaInsteadOfMoreItems")
	void readsAdenaInsteadOfMoreItems()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AdenaInsteadOfMoreItems", "True");
		RatesSettings expected = RatesSettings.from(new L2Properties().setLog(false));
		RatesSettings actual = RatesSettings.from(properties);
		assertThat(actual.adenaInsteadOfMoreItems()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
