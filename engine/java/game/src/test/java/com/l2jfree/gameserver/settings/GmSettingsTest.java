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

class GmSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMAccessLevel", "1001");
		properties.setProperty("GMMinLevel", "1002");
		properties.setProperty("GMCanAltG", "1003");
		properties.setProperty("GMCanShop", "1004");
		properties.setProperty("GMCanBuyFree", "1005");
		properties.setProperty("GMViewCharacterInfo", "1006");
		properties.setProperty("GMViewItemList", "1007");
		properties.setProperty("GMViewClanInfo", "1008");
		properties.setProperty("GMViewQuestList", "1009");
		properties.setProperty("GMViewSkillInfo", "1010");
		properties.setProperty("GMViewWarehouseWithdrawList", "1011");
		properties.setProperty("GMFastUnstuck", "1012");
		properties.setProperty("GMResurectFixed", "1013");
		properties.setProperty("GMPeaceAttack", "1014");
		properties.setProperty("StandardRespawnDelay", "1019");
		properties.setProperty("GMCanGiveDamage", "1022");
		properties.setProperty("GMDontTakeAggro", "1023");
		properties.setProperty("GMDontGiveExpSp", "1024");
		GmSettings settings = GmSettings.from(properties);
		assertThat(settings.accessLevel()).isEqualTo(1001);
		assertThat(settings.minLevel()).isEqualTo(1002);
		assertThat(settings.canAltG()).isEqualTo(1003);
		assertThat(settings.canShop()).isEqualTo(1004);
		assertThat(settings.canBuyFree()).isEqualTo(1005);
		assertThat(settings.viewCharacterInfo()).isEqualTo(1006);
		assertThat(settings.viewItemList()).isEqualTo(1007);
		assertThat(settings.viewClanInfo()).isEqualTo(1008);
		assertThat(settings.viewQuestList()).isEqualTo(1009);
		assertThat(settings.viewSkillInfo()).isEqualTo(1010);
		assertThat(settings.viewWarehouseWithdrawList()).isEqualTo(1011);
		assertThat(settings.fastUnstuck()).isEqualTo(1012);
		assertThat(settings.resurectFixed()).isEqualTo(1013);
		assertThat(settings.peaceAttack()).isEqualTo(1014);
		assertThat(settings.standardRespawnDelay()).isEqualTo(1019);
		assertThat(settings.canGiveDamage()).isEqualTo(1022);
		assertThat(settings.dontTakeAggro()).isEqualTo(1023);
		assertThat(settings.dontGiveExpSp()).isEqualTo(1024);
	}

	@Test
	@DisplayName("GMStartupAutoList is read, and only GMStartupAutoList")
	void readsGMStartupAutoList()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMStartupAutoList", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.startupAutoList()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMHeroAura is read, and only GMHeroAura")
	void readsGMHeroAura()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMHeroAura", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.heroAura()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMStartupInvulnerable is read, and only GMStartupInvulnerable")
	void readsGMStartupInvulnerable()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMStartupInvulnerable", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.startupInvulnerable()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMShowAnnouncerName is read, and only GMShowAnnouncerName")
	void readsGMShowAnnouncerName()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMShowAnnouncerName", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.showAnnouncerName()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMNameColorEnabled is read, and only GMNameColorEnabled")
	void readsGMNameColorEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMNameColorEnabled", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.nameColorEnabled()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMTitleColorEnabled is read, and only GMTitleColorEnabled")
	void readsGMTitleColorEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMTitleColorEnabled", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.titleColorEnabled()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowGMLogin is read, and only ShowGMLogin")
	void readsShowGMLogin()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowGMLogin", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.showGMLogin()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMStartupInvisible is read, and only GMStartupInvisible")
	void readsGMStartupInvisible()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMStartupInvisible", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.startupInvisible()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMStartupSilence is read, and only GMStartupSilence")
	void readsGMStartupSilence()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMStartupSilence", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.startupSilence()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMItemRestriction is read, and only GMItemRestriction")
	void readsGMItemRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMItemRestriction", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.itemRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMSkillRestriction is read, and only GMSkillRestriction")
	void readsGMSkillRestriction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMSkillRestriction", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.skillRestriction()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMTradeRestrictedItems is read, and only GMTradeRestrictedItems")
	void readsGMTradeRestrictedItems()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMTradeRestrictedItems", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.tradeRestrictedItems()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMRestartFighting is read, and only GMRestartFighting")
	void readsGMRestartFighting()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMRestartFighting", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.restartFighting()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMChatInvisible is read, and only GMChatInvisible")
	void readsGMChatInvisible()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMChatInvisible", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.chatInvisible()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GmBracelets is read, and only GmBracelets")
	void readsGmBracelets()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GmBracelets", "False");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.gmBracelets()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EverybodyHasAdminRights is read, and only EverybodyHasAdminRights")
	void readsEverybodyHasAdminRights()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EverybodyHasAdminRights", "True");
		GmSettings expected = GmSettings.from(new L2Properties().setLog(false));
		GmSettings actual = GmSettings.from(properties);
		assertThat(actual.everybodyHasAdminRights()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
