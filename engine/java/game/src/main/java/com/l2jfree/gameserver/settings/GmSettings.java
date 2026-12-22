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

/** The settings of {@code GMAccess.properties}. A missing key has the default of {@link #from}. */
public record GmSettings(
		int accessLevel,
		int minLevel,
		int canAltG,
		int canShop,
		int canBuyFree,
		int viewCharacterInfo,
		int viewItemList,
		int viewClanInfo,
		int viewQuestList,
		int viewSkillInfo,
		int viewWarehouseWithdrawList,
		int fastUnstuck,
		int resurectFixed,
		int peaceAttack,
		boolean startupAutoList,
		String adminMenuStyle,
		boolean heroAura,
		boolean startupInvulnerable,
		int standardRespawnDelay,
		boolean showAnnouncerName,
		TransactionBan disableTransaction,
		int canGiveDamage,
		int dontTakeAggro,
		int dontGiveExpSp,
		boolean nameColorEnabled,
		boolean titleColorEnabled,
		int nameColor,
		int titleColor,
		int adminNameColor,
		int adminTitleColor,
		boolean showGMLogin,
		boolean startupInvisible,
		boolean startupSilence,
		boolean itemRestriction,
		boolean skillRestriction,
		boolean tradeRestrictedItems,
		boolean restartFighting,
		boolean chatInvisible,
		boolean gmBracelets,
		boolean everybodyHasAdminRights)
{
	public static GmSettings from(L2Properties properties)
	{
		return new GmSettings(
				Integer.parseInt(properties.getProperty("GMAccessLevel", "100")),
				Integer.parseInt(properties.getProperty("GMMinLevel", "100")),
				Integer.parseInt(properties.getProperty("GMCanAltG", "100")),
				Integer.parseInt(properties.getProperty("GMCanShop", "100")),
				Integer.parseInt(properties.getProperty("GMCanBuyFree", "100")),
				Integer.parseInt(properties.getProperty("GMViewCharacterInfo", "100")),
				Integer.parseInt(properties.getProperty("GMViewItemList", "100")),
				Integer.parseInt(properties.getProperty("GMViewClanInfo", "100")),
				Integer.parseInt(properties.getProperty("GMViewQuestList", "100")),
				Integer.parseInt(properties.getProperty("GMViewSkillInfo", "100")),
				Integer.parseInt(properties.getProperty("GMViewWarehouseWithdrawList", "100")),
				Integer.parseInt(properties.getProperty("GMFastUnstuck", "100")),
				Integer.parseInt(properties.getProperty("GMResurectFixed", "100")),
				Integer.parseInt(properties.getProperty("GMPeaceAttack", "100")),
				Boolean.parseBoolean(properties.getProperty("GMStartupAutoList", "True")),
				properties.getProperty("GMAdminMenuStyle", "modern"),
				Boolean.parseBoolean(properties.getProperty("GMHeroAura", "True")),
				Boolean.parseBoolean(properties.getProperty("GMStartupInvulnerable", "True")),
				Integer.parseInt(properties.getProperty("StandardRespawnDelay", "0")),
				Boolean.parseBoolean(properties.getProperty("GMShowAnnouncerName", "false")),
				TransactionBan.parse(properties.getProperty("GMDisableTransaction", "False")),
				Integer.parseInt(properties.getProperty("GMCanGiveDamage", "90")),
				Integer.parseInt(properties.getProperty("GMDontTakeAggro", "90")),
				Integer.parseInt(properties.getProperty("GMDontGiveExpSp", "90")),
				Boolean.parseBoolean(properties.getProperty("GMNameColorEnabled", "True")),
				Boolean.parseBoolean(properties.getProperty("GMTitleColorEnabled", "True")),
				Integer.decode("0x" + properties.getProperty("GMNameColor", "00FF00")),
				Integer.decode("0x" + properties.getProperty("GMTitleColor", "00FF00")),
				Integer.decode("0x" + properties.getProperty("AdminNameColor", "00FF00")),
				Integer.decode("0x" + properties.getProperty("AdminTitleColor", "00FF00")),
				Boolean.parseBoolean(properties.getProperty("ShowGMLogin", "false")),
				Boolean.parseBoolean(properties.getProperty("GMStartupInvisible", "True")),
				Boolean.parseBoolean(properties.getProperty("GMStartupSilence", "True")),
				Boolean.parseBoolean(properties.getProperty("GMItemRestriction", "True")),
				Boolean.parseBoolean(properties.getProperty("GMSkillRestriction", "True")),
				Boolean.parseBoolean(properties.getProperty("GMTradeRestrictedItems", "False")),
				Boolean.parseBoolean(properties.getProperty("GMRestartFighting", "False")),
				Boolean.parseBoolean(properties.getProperty("GMChatInvisible", "False")),
				Boolean.parseBoolean(properties.getProperty("GmBracelets", "true")),
				Boolean.parseBoolean(properties.getProperty("EverybodyHasAdminRights", "false")));
	}

	public GmSettings withAdminMenuStyle(String value)
	{
		return new GmSettings(accessLevel, minLevel, canAltG, canShop, canBuyFree, viewCharacterInfo, viewItemList, viewClanInfo, viewQuestList, viewSkillInfo, viewWarehouseWithdrawList, fastUnstuck, resurectFixed, peaceAttack, startupAutoList, value, heroAura, startupInvulnerable, standardRespawnDelay, showAnnouncerName, disableTransaction, canGiveDamage, dontTakeAggro, dontGiveExpSp, nameColorEnabled, titleColorEnabled, nameColor, titleColor, adminNameColor, adminTitleColor, showGMLogin, startupInvisible, startupSilence, itemRestriction, skillRestriction, tradeRestrictedItems, restartFighting, chatInvisible, gmBracelets, everybodyHasAdminRights);
	}

	public GmSettings withStandardRespawnDelay(int value)
	{
		return new GmSettings(accessLevel, minLevel, canAltG, canShop, canBuyFree, viewCharacterInfo, viewItemList, viewClanInfo, viewQuestList, viewSkillInfo, viewWarehouseWithdrawList, fastUnstuck, resurectFixed, peaceAttack, startupAutoList, adminMenuStyle, heroAura, startupInvulnerable, value, showAnnouncerName, disableTransaction, canGiveDamage, dontTakeAggro, dontGiveExpSp, nameColorEnabled, titleColorEnabled, nameColor, titleColor, adminNameColor, adminTitleColor, showGMLogin, startupInvisible, startupSilence, itemRestriction, skillRestriction, tradeRestrictedItems, restartFighting, chatInvisible, gmBracelets, everybodyHasAdminRights);
	}

	public GmSettings withShowAnnouncerName(boolean value)
	{
		return new GmSettings(accessLevel, minLevel, canAltG, canShop, canBuyFree, viewCharacterInfo, viewItemList, viewClanInfo, viewQuestList, viewSkillInfo, viewWarehouseWithdrawList, fastUnstuck, resurectFixed, peaceAttack, startupAutoList, adminMenuStyle, heroAura, startupInvulnerable, standardRespawnDelay, value, disableTransaction, canGiveDamage, dontTakeAggro, dontGiveExpSp, nameColorEnabled, titleColorEnabled, nameColor, titleColor, adminNameColor, adminTitleColor, showGMLogin, startupInvisible, startupSilence, itemRestriction, skillRestriction, tradeRestrictedItems, restartFighting, chatInvisible, gmBracelets, everybodyHasAdminRights);
	}

	public GmSettings withShowGMLogin(boolean value)
	{
		return new GmSettings(accessLevel, minLevel, canAltG, canShop, canBuyFree, viewCharacterInfo, viewItemList, viewClanInfo, viewQuestList, viewSkillInfo, viewWarehouseWithdrawList, fastUnstuck, resurectFixed, peaceAttack, startupAutoList, adminMenuStyle, heroAura, startupInvulnerable, standardRespawnDelay, showAnnouncerName, disableTransaction, canGiveDamage, dontTakeAggro, dontGiveExpSp, nameColorEnabled, titleColorEnabled, nameColor, titleColor, adminNameColor, adminTitleColor, value, startupInvisible, startupSilence, itemRestriction, skillRestriction, tradeRestrictedItems, restartFighting, chatInvisible, gmBracelets, everybodyHasAdminRights);
	}
}
