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

import com.l2jfree.gameserver.network.SystemChatChannelId.ChatMode;
import com.l2jfree.config.L2Properties;
import java.util.Set;

/** The settings of {@code options.properties}. A missing key has the default of {@link #from}. */
public record OptionsSettings(
		boolean serverListClock,
		boolean assertions,
		boolean developer,
		boolean testServer,
		boolean serverListBrackets,
		boolean serverB1UNK,
		boolean hideServerName,
		boolean serverGMOnly,
		boolean serverPvPEnabled,
		int serverAgeLimitation,
		int autoDestroyDroppedItemAfter,
		int autoDestroyHerbTime,
		Set<Integer> listOfProtectedItems,
		int characterDataStoreInterval,
		boolean updateItemsOnCharStore,
		boolean lazyItemsUpdate,
		boolean destroyPlayerDroppedItem,
		boolean destroyPlayerInventoryDrop,
		boolean destroyEquipableItem,
		boolean saveDroppedItem,
		boolean emptyDroppedItemTableAfterLoad,
		int saveDroppedItemInterval,
		boolean clearDroppedItemTable,
		boolean multipleItemDrop,
		int coordSynchronize,
		boolean restorePlayerInstance,
		boolean allowSummonToInstance,
		boolean allowWarehouse,
		boolean enableWarehouseSortingClan,
		boolean enableWarehouseSortingPrivate,
		boolean enableWarehouseSortingFreight,
		boolean warehouseCache,
		int warehouseCacheTime,
		boolean allowFreight,
		boolean allowWear,
		int wearDelay,
		int wearPrice,
		boolean allowWater,
		boolean allowRentPet,
		boolean allowDiscardItem,
		boolean allowFishing,
		boolean allowManor,
		boolean allowBoat,
		boolean allowNpcWalkers,
		boolean allowPetWalkers,
		boolean allowCursedWeapons,
		boolean allowGuards,
		ChatMode globalChat,
		int globalChatTime,
		ChatMode tradeChat,
		int tradeChatTime,
		boolean regionChatAlsoBlocked,
		int socialTime,
		boolean logChat,
		boolean logItems,
		boolean gMAudit,
		int zoneTown,
		int maxDriftRange,
		int minNPCAnimation,
		int maxNPCAnimation,
		int minMonsterAnimation,
		int maxMonsterAnimation,
		boolean showNpcLevel,
		boolean forceInventoryUpdate,
		boolean autoDeleteInvalidQuestData,
		int deleteCharAfterDays,
		int defaultPunish,
		int defaultPunishParam,
		boolean gameGuardEnforce,
		boolean gameGuardProhibitAction,
		boolean gridsAlwaysOn,
		int gridNeighborTurnOnTime,
		int gridNeighborTurnOffTime,
		boolean showLicense,
		boolean showHTMLWelcome,
		boolean showHTMLNewbie,
		boolean showHTMLGm,
		int levelShowHTMLNewbie,
		boolean useSayFilter,
		boolean charViPSkipSkillsCheck,
		boolean charViPAllowColor,
		int charViPNameColor,
		boolean showOnlinePlayersAtStartup,
		int onlinePlayersAnnounceInterval,
		boolean onlyGMItemsFree,
		boolean checkSkillsOnEnter,
		Set<Integer> allowedSkills,
		boolean altDevNoQuests,
		boolean altDevNoSpawns,
		boolean altDevNoHtmls,
		boolean enableJythonShell,
		boolean altDevVerifyNpcSkills,
		int deadLockCheck,
		boolean altMasterworkConfig,
		boolean allowMasterwork,
		boolean allowCriticalCraft,
		boolean autoBanClientEmulators,
		boolean allowOfflineTrade,
		boolean allowOfflineTradeCraft,
		boolean allowOfflineTradeColorName,
		int offlineTradeColorName,
		boolean allowOfflineTradeProtection,
		boolean enableOfflineTradersRestore,
		long offlineTradePrice,
		int offlineTradePriceItem,
		boolean discreteStarterPackets,
		int starterPacketTick,
		int starterPacketsPerTick,
		int mercenaryPosUpdateDelay,
		int cannotRetargetFor,
		String htmlCacheFile,
		boolean banDuplicateItemOwner)
{
	public static OptionsSettings from(L2Properties properties)
	{
		return new OptionsSettings(
				Boolean.parseBoolean(properties.getProperty("ServerListClock", "false")),
				Boolean.parseBoolean(properties.getProperty("Assert", "false")),
				Boolean.parseBoolean(properties.getProperty("Developer", "false")),
				Boolean.parseBoolean(properties.getProperty("TestServer", "false")),
				Boolean.parseBoolean(properties.getProperty("ServerListBrackets", "false")),
				Boolean.parseBoolean(properties.getProperty("ServerB1UNK", "false")),
				!Boolean.parseBoolean(properties.getProperty("ServerShowName", "true")),
				Boolean.parseBoolean(properties.getProperty("ServerGMOnly", "false")),
				Boolean.parseBoolean(properties.getProperty("ServerPvPEnabled", "true")),
				Integer.parseInt(properties.getProperty("ServerAgeLimitation", "15")),
				Integer.parseInt(properties.getProperty("AutoDestroyDroppedItemAfter", "600")) * 1000,
				Integer.parseInt(properties.getProperty("AutoDestroyHerbTime", "15")) * 1000,
				ItemIds.parse(properties.getProperty("ListOfProtectedItems", "0")),
				Integer.parseInt(properties.getProperty("CharacterDataStoreInterval", "15")),
				Boolean.parseBoolean(properties.getProperty("UpdateItemsOnCharStore", "false")),
				Boolean.parseBoolean(properties.getProperty("LazyItemsUpdate", "false")),
				Boolean.parseBoolean(properties.getProperty("DestroyPlayerDroppedItem", "false")),
				Boolean.parseBoolean(properties.getProperty("DestroyPlayerInventoryDrop", "false")),
				Boolean.parseBoolean(properties.getProperty("DestroyEquipableItem", "false")),
				Boolean.parseBoolean(properties.getProperty("SaveDroppedItem", "false")),
				Boolean.parseBoolean(properties.getProperty("EmptyDroppedItemTableAfterLoad", "false")),
				Integer.parseInt(properties.getProperty("SaveDroppedItemInterval", "0")) * 60000,
				Boolean.parseBoolean(properties.getProperty("ClearDroppedItemTable", "false")),
				Boolean.parseBoolean(properties.getProperty("MultipleItemDrop", "True")),
				Integer.parseInt(properties.getProperty("CoordSynchronize", "-1")),
				Boolean.parseBoolean(properties.getProperty("RestorePlayerInstance", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowSummonToInstance", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowWarehouse", "True")),
				Boolean.parseBoolean(properties.getProperty("EnableWarehouseSortingClan", "False")),
				Boolean.parseBoolean(properties.getProperty("EnableWarehouseSortingPrivate", "False")),
				Boolean.parseBoolean(properties.getProperty("EnableWarehouseSortingFreight", "False")),
				Boolean.parseBoolean(properties.getProperty("WarehouseCache", "False")),
				Integer.parseInt(properties.getProperty("WarehouseCacheTime", "15")),
				Boolean.parseBoolean(properties.getProperty("AllowFreight", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowWear", "False")),
				Integer.parseInt(properties.getProperty("WearDelay", "5")),
				Integer.parseInt(properties.getProperty("WearPrice", "10")),
				Boolean.parseBoolean(properties.getProperty("AllowWater", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowRentPet", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowDiscardItem", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowFishing", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowManor", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowBoat", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowNpcWalkers", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowPetWalkers", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowCursedWeapons", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowGuards", "False")),
				ChatMode.valueOf(properties.getProperty("GlobalChat", "REGION").toUpperCase()),
				Integer.parseInt(properties.getProperty("GlobalChatTime", "1")),
				ChatMode.valueOf(properties.getProperty("TradeChat", "REGION").toUpperCase()),
				Integer.parseInt(properties.getProperty("TradeChatTime", "1")),
				Boolean.parseBoolean(properties.getProperty("RegionChatAlsoBlocked", "false")),
				Integer.parseInt(properties.getProperty("SocialTime", "26")),
				Boolean.parseBoolean(properties.getProperty("LogChat", "false")),
				Boolean.parseBoolean(properties.getProperty("LogItems", "false")),
				Boolean.parseBoolean(properties.getProperty("GMAudit", "False")),
				Integer.parseInt(properties.getProperty("ZoneTown", "0")),
				Integer.parseInt(properties.getProperty("MaxDriftRange", "300")),
				Integer.parseInt(properties.getProperty("MinNPCAnimation", "10")),
				Integer.parseInt(properties.getProperty("MaxNPCAnimation", "20")),
				Integer.parseInt(properties.getProperty("MinMonsterAnimation", "5")),
				Integer.parseInt(properties.getProperty("MaxMonsterAnimation", "20")),
				Boolean.parseBoolean(properties.getProperty("ShowNpcLevel", "False")),
				Boolean.parseBoolean(properties.getProperty("ForceInventoryUpdate", "False")),
				Boolean.parseBoolean(properties.getProperty("AutoDeleteInvalidQuestData", "False")),
				Integer.parseInt(properties.getProperty("DeleteCharAfterDays", "7")),
				Integer.parseInt(properties.getProperty("DefaultPunish", "2")),
				Integer.parseInt(properties.getProperty("DefaultPunishParam", "0")),
				Boolean.parseBoolean(properties.getProperty("GameGuardEnforce", "False")),
				Boolean.parseBoolean(properties.getProperty("GameGuardProhibitAction", "False")),
				Boolean.parseBoolean(properties.getProperty("GridsAlwaysOn", "False")),
				Integer.parseInt(properties.getProperty("GridNeighborTurnOnTime", "1")),
				Integer.parseInt(properties.getProperty("GridNeighborTurnOffTime", "90")),
				Boolean.parseBoolean(properties.getProperty("ShowLicense", "false")),
				Boolean.parseBoolean(properties.getProperty("ShowHTMLWelcome", "false")),
				Boolean.parseBoolean(properties.getProperty("ShowHTMLNewbie", "False")),
				Boolean.parseBoolean(properties.getProperty("ShowHTMLGm", "False")),
				Integer.parseInt(properties.getProperty("LevelShowHTMLNewbie", "10")),
				Boolean.parseBoolean(properties.getProperty("UseSayFilter", "false")),
				Boolean.parseBoolean(properties.getProperty("CharViPSkipSkillsCheck", "false")),
				Boolean.parseBoolean(properties.getProperty("CharViPAllowColor", "false")),
				Integer.decode("0x" + properties.getProperty("CharViPNameColor", "00CCFF")),
				Boolean.parseBoolean(properties.getProperty("ShowOnlinePlayersAtStartup", "True")),
				Integer.parseInt(properties.getProperty("OnlinePlayersAnnounceInterval", "900000")),
				Boolean.parseBoolean(properties.getProperty("OnlyGMItemsFree", "True")),
				Boolean.parseBoolean(properties.getProperty("CheckSkillsOnEnter", "false")),
				ItemIds.parse(properties.getProperty("AllowedSkills", "")),
				Boolean.parseBoolean(properties.getProperty("AltDevNoQuests", "False")),
				Boolean.parseBoolean(properties.getProperty("AltDevNoSpawns", "False")),
				Boolean.parseBoolean(properties.getProperty("AltDevNoHtmls", "False")),
				Boolean.parseBoolean(properties.getProperty("EnableJythonShell", "False")),
				Boolean.parseBoolean(properties.getProperty("AltDevVerifyNpcSkills", "False")),
				Integer.parseInt(properties.getProperty("DeadLockCheck", "10000")),
				Boolean.parseBoolean(properties.getProperty("AltMasterworkConfig", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowMasterwork", "False")),
				Boolean.parseBoolean(properties.getProperty("AllowCriticalCraft", "False")),
				Boolean.parseBoolean(properties.getProperty("AutoBanClientEmulators", "True")),
				Boolean.parseBoolean(properties.getProperty("AllowOfflineTrade", "false")),
				Boolean.parseBoolean(properties.getProperty("AllowOfflineTradeCraft", "true")),
				Boolean.parseBoolean(properties.getProperty("AllowOfflineTradeColorName", "true")),
				Integer.decode("0x" + properties.getProperty("OfflineTradeColorName", "999999")),
				Boolean.parseBoolean(properties.getProperty("AllowOfflineTradeProtection", "true")),
				Boolean.parseBoolean(properties.getProperty("EnableOfflineTradersRestore", "false")),
				Long.parseLong(properties.getProperty("OfflineTradePrice", "0")),
				Integer.parseInt(properties.getProperty("OfflineTradePriceItem", "57")),
				Boolean.parseBoolean(properties.getProperty("DiscreteStarterPackets", "false")),
				Integer.parseInt(properties.getProperty("StarterPacketTick", "100")),
				Integer.parseInt(properties.getProperty("StarterPacketsPerTick", "8")),
				Integer.parseInt(properties.getProperty("MercenaryPosUpdateDelay", "90000")),
				Integer.parseInt(properties.getProperty("CannotRetargetFor", "400")),
				properties.getProperty("HtmlCacheFile", "./cache/html.cache"),
				Boolean.parseBoolean(properties.getProperty("BanDuplicateItemOwner", "False")));
	}

	public OptionsSettings withServerListClock(boolean value)
	{
		return new OptionsSettings(value, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withTestServer(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, value, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withServerListBrackets(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, value, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withServerB1UNK(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, value, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withHideServerName(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, value, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withServerPvPEnabled(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, value, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withServerAgeLimitation(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, value, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAutoDestroyDroppedItemAfter(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, value, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withSaveDroppedItem(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, value, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withCoordSynchronize(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, value, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowWarehouse(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, value, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowFreight(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, value, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowWear(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, value, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withWearDelay(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, value, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withWearPrice(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, value, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowWater(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, value, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowRentPet(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, value, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowDiscardItem(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, value, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowManor(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, value, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowBoat(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, value, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowPetWalkers(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, value, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAllowCursedWeapons(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, value, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withGlobalChat(ChatMode value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, value, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withTradeChat(ChatMode value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, value, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withZoneTown(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, value, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withShowNpcLevel(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, value, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withForceInventoryUpdate(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, value, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withAutoDeleteInvalidQuestData(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, value, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withDeleteCharAfterDays(int value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, value, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, showHTMLGm, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}

	public OptionsSettings withShowHTMLGm(boolean value)
	{
		return new OptionsSettings(serverListClock, assertions, developer, testServer, serverListBrackets, serverB1UNK, hideServerName, serverGMOnly, serverPvPEnabled, serverAgeLimitation, autoDestroyDroppedItemAfter, autoDestroyHerbTime, listOfProtectedItems, characterDataStoreInterval, updateItemsOnCharStore, lazyItemsUpdate, destroyPlayerDroppedItem, destroyPlayerInventoryDrop, destroyEquipableItem, saveDroppedItem, emptyDroppedItemTableAfterLoad, saveDroppedItemInterval, clearDroppedItemTable, multipleItemDrop, coordSynchronize, restorePlayerInstance, allowSummonToInstance, allowWarehouse, enableWarehouseSortingClan, enableWarehouseSortingPrivate, enableWarehouseSortingFreight, warehouseCache, warehouseCacheTime, allowFreight, allowWear, wearDelay, wearPrice, allowWater, allowRentPet, allowDiscardItem, allowFishing, allowManor, allowBoat, allowNpcWalkers, allowPetWalkers, allowCursedWeapons, allowGuards, globalChat, globalChatTime, tradeChat, tradeChatTime, regionChatAlsoBlocked, socialTime, logChat, logItems, gMAudit, zoneTown, maxDriftRange, minNPCAnimation, maxNPCAnimation, minMonsterAnimation, maxMonsterAnimation, showNpcLevel, forceInventoryUpdate, autoDeleteInvalidQuestData, deleteCharAfterDays, defaultPunish, defaultPunishParam, gameGuardEnforce, gameGuardProhibitAction, gridsAlwaysOn, gridNeighborTurnOnTime, gridNeighborTurnOffTime, showLicense, showHTMLWelcome, showHTMLNewbie, value, levelShowHTMLNewbie, useSayFilter, charViPSkipSkillsCheck, charViPAllowColor, charViPNameColor, showOnlinePlayersAtStartup, onlinePlayersAnnounceInterval, onlyGMItemsFree, checkSkillsOnEnter, allowedSkills, altDevNoQuests, altDevNoSpawns, altDevNoHtmls, enableJythonShell, altDevVerifyNpcSkills, deadLockCheck, altMasterworkConfig, allowMasterwork, allowCriticalCraft, autoBanClientEmulators, allowOfflineTrade, allowOfflineTradeCraft, allowOfflineTradeColorName, offlineTradeColorName, allowOfflineTradeProtection, enableOfflineTradersRestore, offlineTradePrice, offlineTradePriceItem, discreteStarterPackets, starterPacketTick, starterPacketsPerTick, mercenaryPosUpdateDelay, cannotRetargetFor, htmlCacheFile, banDuplicateItemOwner);
	}
}
