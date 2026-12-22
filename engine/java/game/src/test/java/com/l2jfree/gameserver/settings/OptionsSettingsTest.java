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

class OptionsSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerAgeLimitation", "1010");
		properties.setProperty("CharacterDataStoreInterval", "1014");
		properties.setProperty("CoordSynchronize", "1025");
		properties.setProperty("WarehouseCacheTime", "1033");
		properties.setProperty("WearDelay", "1036");
		properties.setProperty("WearPrice", "1037");
		properties.setProperty("GlobalChatTime", "1049");
		properties.setProperty("TradeChatTime", "1051");
		properties.setProperty("SocialTime", "1053");
		properties.setProperty("ZoneTown", "1057");
		properties.setProperty("MaxDriftRange", "1058");
		properties.setProperty("MinNPCAnimation", "1059");
		properties.setProperty("MaxNPCAnimation", "1060");
		properties.setProperty("MinMonsterAnimation", "1061");
		properties.setProperty("MaxMonsterAnimation", "1062");
		properties.setProperty("DeleteCharAfterDays", "1066");
		properties.setProperty("DefaultPunish", "1067");
		properties.setProperty("DefaultPunishParam", "1068");
		properties.setProperty("GridNeighborTurnOnTime", "1072");
		properties.setProperty("GridNeighborTurnOffTime", "1073");
		properties.setProperty("LevelShowHTMLNewbie", "1078");
		properties.setProperty("OnlinePlayersAnnounceInterval", "1084");
		properties.setProperty("DeadLockCheck", "1093");
		properties.setProperty("OfflineTradePrice", "1104");
		properties.setProperty("OfflineTradePriceItem", "1105");
		properties.setProperty("StarterPacketTick", "1107");
		properties.setProperty("StarterPacketsPerTick", "1108");
		properties.setProperty("MercenaryPosUpdateDelay", "1109");
		properties.setProperty("CannotRetargetFor", "1110");
		OptionsSettings settings = OptionsSettings.from(properties);
		assertThat(settings.serverAgeLimitation()).isEqualTo(1010);
		assertThat(settings.characterDataStoreInterval()).isEqualTo(1014);
		assertThat(settings.coordSynchronize()).isEqualTo(1025);
		assertThat(settings.warehouseCacheTime()).isEqualTo(1033);
		assertThat(settings.wearDelay()).isEqualTo(1036);
		assertThat(settings.wearPrice()).isEqualTo(1037);
		assertThat(settings.globalChatTime()).isEqualTo(1049);
		assertThat(settings.tradeChatTime()).isEqualTo(1051);
		assertThat(settings.socialTime()).isEqualTo(1053);
		assertThat(settings.zoneTown()).isEqualTo(1057);
		assertThat(settings.maxDriftRange()).isEqualTo(1058);
		assertThat(settings.minNPCAnimation()).isEqualTo(1059);
		assertThat(settings.maxNPCAnimation()).isEqualTo(1060);
		assertThat(settings.minMonsterAnimation()).isEqualTo(1061);
		assertThat(settings.maxMonsterAnimation()).isEqualTo(1062);
		assertThat(settings.deleteCharAfterDays()).isEqualTo(1066);
		assertThat(settings.defaultPunish()).isEqualTo(1067);
		assertThat(settings.defaultPunishParam()).isEqualTo(1068);
		assertThat(settings.gridNeighborTurnOnTime()).isEqualTo(1072);
		assertThat(settings.gridNeighborTurnOffTime()).isEqualTo(1073);
		assertThat(settings.levelShowHTMLNewbie()).isEqualTo(1078);
		assertThat(settings.onlinePlayersAnnounceInterval()).isEqualTo(1084);
		assertThat(settings.deadLockCheck()).isEqualTo(1093);
		assertThat(settings.offlineTradePrice()).isEqualTo(1104L);
		assertThat(settings.offlineTradePriceItem()).isEqualTo(1105);
		assertThat(settings.starterPacketTick()).isEqualTo(1107);
		assertThat(settings.starterPacketsPerTick()).isEqualTo(1108);
		assertThat(settings.mercenaryPosUpdateDelay()).isEqualTo(1109);
		assertThat(settings.cannotRetargetFor()).isEqualTo(1110);
	}

	@Test
	@DisplayName("ServerListClock is read, and only ServerListClock")
	void readsServerListClock()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerListClock", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.serverListClock()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("Assert is read, and only Assert")
	void readsAssert()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("Assert", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.assertions()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("Developer is read, and only Developer")
	void readsDeveloper()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("Developer", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.developer()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("TestServer is read, and only TestServer")
	void readsTestServer()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("TestServer", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.testServer()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ServerListBrackets is read, and only ServerListBrackets")
	void readsServerListBrackets()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerListBrackets", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.serverListBrackets()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ServerB1UNK is read, and only ServerB1UNK")
	void readsServerB1UNK()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerB1UNK", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.serverB1UNK()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ServerGMOnly is read, and only ServerGMOnly")
	void readsServerGMOnly()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerGMOnly", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.serverGMOnly()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ServerPvPEnabled is read, and only ServerPvPEnabled")
	void readsServerPvPEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerPvPEnabled", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.serverPvPEnabled()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("UpdateItemsOnCharStore is read, and only UpdateItemsOnCharStore")
	void readsUpdateItemsOnCharStore()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("UpdateItemsOnCharStore", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.updateItemsOnCharStore()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("LazyItemsUpdate is read, and only LazyItemsUpdate")
	void readsLazyItemsUpdate()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("LazyItemsUpdate", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.lazyItemsUpdate()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DestroyPlayerDroppedItem is read, and only DestroyPlayerDroppedItem")
	void readsDestroyPlayerDroppedItem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DestroyPlayerDroppedItem", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.destroyPlayerDroppedItem()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DestroyPlayerInventoryDrop is read, and only DestroyPlayerInventoryDrop")
	void readsDestroyPlayerInventoryDrop()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DestroyPlayerInventoryDrop", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.destroyPlayerInventoryDrop()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DestroyEquipableItem is read, and only DestroyEquipableItem")
	void readsDestroyEquipableItem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DestroyEquipableItem", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.destroyEquipableItem()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SaveDroppedItem is read, and only SaveDroppedItem")
	void readsSaveDroppedItem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SaveDroppedItem", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.saveDroppedItem()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EmptyDroppedItemTableAfterLoad is read, and only EmptyDroppedItemTableAfterLoad")
	void readsEmptyDroppedItemTableAfterLoad()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EmptyDroppedItemTableAfterLoad", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.emptyDroppedItemTableAfterLoad()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ClearDroppedItemTable is read, and only ClearDroppedItemTable")
	void readsClearDroppedItemTable()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClearDroppedItemTable", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.clearDroppedItemTable()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("MultipleItemDrop is read, and only MultipleItemDrop")
	void readsMultipleItemDrop()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("MultipleItemDrop", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.multipleItemDrop()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("RestorePlayerInstance is read, and only RestorePlayerInstance")
	void readsRestorePlayerInstance()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RestorePlayerInstance", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.restorePlayerInstance()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowSummonToInstance is read, and only AllowSummonToInstance")
	void readsAllowSummonToInstance()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowSummonToInstance", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowSummonToInstance()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowWarehouse is read, and only AllowWarehouse")
	void readsAllowWarehouse()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowWarehouse", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowWarehouse()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableWarehouseSortingClan is read, and only EnableWarehouseSortingClan")
	void readsEnableWarehouseSortingClan()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableWarehouseSortingClan", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.enableWarehouseSortingClan()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableWarehouseSortingPrivate is read, and only EnableWarehouseSortingPrivate")
	void readsEnableWarehouseSortingPrivate()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableWarehouseSortingPrivate", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.enableWarehouseSortingPrivate()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableWarehouseSortingFreight is read, and only EnableWarehouseSortingFreight")
	void readsEnableWarehouseSortingFreight()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableWarehouseSortingFreight", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.enableWarehouseSortingFreight()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("WarehouseCache is read, and only WarehouseCache")
	void readsWarehouseCache()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("WarehouseCache", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.warehouseCache()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowFreight is read, and only AllowFreight")
	void readsAllowFreight()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowFreight", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowFreight()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowWear is read, and only AllowWear")
	void readsAllowWear()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowWear", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowWear()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowWater is read, and only AllowWater")
	void readsAllowWater()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowWater", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowWater()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowRentPet is read, and only AllowRentPet")
	void readsAllowRentPet()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowRentPet", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowRentPet()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowDiscardItem is read, and only AllowDiscardItem")
	void readsAllowDiscardItem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowDiscardItem", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowDiscardItem()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowFishing is read, and only AllowFishing")
	void readsAllowFishing()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowFishing", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowFishing()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowManor is read, and only AllowManor")
	void readsAllowManor()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowManor", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowManor()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowBoat is read, and only AllowBoat")
	void readsAllowBoat()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowBoat", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowBoat()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowNpcWalkers is read, and only AllowNpcWalkers")
	void readsAllowNpcWalkers()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowNpcWalkers", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowNpcWalkers()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowPetWalkers is read, and only AllowPetWalkers")
	void readsAllowPetWalkers()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowPetWalkers", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowPetWalkers()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowCursedWeapons is read, and only AllowCursedWeapons")
	void readsAllowCursedWeapons()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowCursedWeapons", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowCursedWeapons()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowGuards is read, and only AllowGuards")
	void readsAllowGuards()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowGuards", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowGuards()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("RegionChatAlsoBlocked is read, and only RegionChatAlsoBlocked")
	void readsRegionChatAlsoBlocked()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RegionChatAlsoBlocked", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.regionChatAlsoBlocked()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("LogChat is read, and only LogChat")
	void readsLogChat()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("LogChat", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.logChat()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("LogItems is read, and only LogItems")
	void readsLogItems()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("LogItems", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.logItems()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GMAudit is read, and only GMAudit")
	void readsGMAudit()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GMAudit", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.gMAudit()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowNpcLevel is read, and only ShowNpcLevel")
	void readsShowNpcLevel()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowNpcLevel", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showNpcLevel()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ForceInventoryUpdate is read, and only ForceInventoryUpdate")
	void readsForceInventoryUpdate()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ForceInventoryUpdate", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.forceInventoryUpdate()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoDeleteInvalidQuestData is read, and only AutoDeleteInvalidQuestData")
	void readsAutoDeleteInvalidQuestData()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoDeleteInvalidQuestData", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.autoDeleteInvalidQuestData()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GameGuardEnforce is read, and only GameGuardEnforce")
	void readsGameGuardEnforce()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GameGuardEnforce", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.gameGuardEnforce()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GameGuardProhibitAction is read, and only GameGuardProhibitAction")
	void readsGameGuardProhibitAction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GameGuardProhibitAction", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.gameGuardProhibitAction()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("GridsAlwaysOn is read, and only GridsAlwaysOn")
	void readsGridsAlwaysOn()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GridsAlwaysOn", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.gridsAlwaysOn()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowLicense is read, and only ShowLicense")
	void readsShowLicense()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowLicense", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showLicense()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowHTMLWelcome is read, and only ShowHTMLWelcome")
	void readsShowHTMLWelcome()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowHTMLWelcome", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showHTMLWelcome()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowHTMLNewbie is read, and only ShowHTMLNewbie")
	void readsShowHTMLNewbie()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowHTMLNewbie", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showHTMLNewbie()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowHTMLGm is read, and only ShowHTMLGm")
	void readsShowHTMLGm()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowHTMLGm", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showHTMLGm()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("UseSayFilter is read, and only UseSayFilter")
	void readsUseSayFilter()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("UseSayFilter", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.useSayFilter()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CharViPSkipSkillsCheck is read, and only CharViPSkipSkillsCheck")
	void readsCharViPSkipSkillsCheck()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CharViPSkipSkillsCheck", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.charViPSkipSkillsCheck()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CharViPAllowColor is read, and only CharViPAllowColor")
	void readsCharViPAllowColor()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CharViPAllowColor", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.charViPAllowColor()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ShowOnlinePlayersAtStartup is read, and only ShowOnlinePlayersAtStartup")
	void readsShowOnlinePlayersAtStartup()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ShowOnlinePlayersAtStartup", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.showOnlinePlayersAtStartup()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("OnlyGMItemsFree is read, and only OnlyGMItemsFree")
	void readsOnlyGMItemsFree()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("OnlyGMItemsFree", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.onlyGMItemsFree()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CheckSkillsOnEnter is read, and only CheckSkillsOnEnter")
	void readsCheckSkillsOnEnter()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CheckSkillsOnEnter", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.checkSkillsOnEnter()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltDevNoQuests is read, and only AltDevNoQuests")
	void readsAltDevNoQuests()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDevNoQuests", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.altDevNoQuests()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltDevNoSpawns is read, and only AltDevNoSpawns")
	void readsAltDevNoSpawns()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDevNoSpawns", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.altDevNoSpawns()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltDevNoHtmls is read, and only AltDevNoHtmls")
	void readsAltDevNoHtmls()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDevNoHtmls", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.altDevNoHtmls()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableJythonShell is read, and only EnableJythonShell")
	void readsEnableJythonShell()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableJythonShell", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.enableJythonShell()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltDevVerifyNpcSkills is read, and only AltDevVerifyNpcSkills")
	void readsAltDevVerifyNpcSkills()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltDevVerifyNpcSkills", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.altDevVerifyNpcSkills()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AltMasterworkConfig is read, and only AltMasterworkConfig")
	void readsAltMasterworkConfig()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltMasterworkConfig", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.altMasterworkConfig()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowMasterwork is read, and only AllowMasterwork")
	void readsAllowMasterwork()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowMasterwork", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowMasterwork()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowCriticalCraft is read, and only AllowCriticalCraft")
	void readsAllowCriticalCraft()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowCriticalCraft", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowCriticalCraft()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AutoBanClientEmulators is read, and only AutoBanClientEmulators")
	void readsAutoBanClientEmulators()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AutoBanClientEmulators", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.autoBanClientEmulators()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowOfflineTrade is read, and only AllowOfflineTrade")
	void readsAllowOfflineTrade()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowOfflineTrade", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowOfflineTrade()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowOfflineTradeCraft is read, and only AllowOfflineTradeCraft")
	void readsAllowOfflineTradeCraft()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowOfflineTradeCraft", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowOfflineTradeCraft()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowOfflineTradeColorName is read, and only AllowOfflineTradeColorName")
	void readsAllowOfflineTradeColorName()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowOfflineTradeColorName", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowOfflineTradeColorName()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AllowOfflineTradeProtection is read, and only AllowOfflineTradeProtection")
	void readsAllowOfflineTradeProtection()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AllowOfflineTradeProtection", "False");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.allowOfflineTradeProtection()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("EnableOfflineTradersRestore is read, and only EnableOfflineTradersRestore")
	void readsEnableOfflineTradersRestore()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("EnableOfflineTradersRestore", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.enableOfflineTradersRestore()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DiscreteStarterPackets is read, and only DiscreteStarterPackets")
	void readsDiscreteStarterPackets()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DiscreteStarterPackets", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.discreteStarterPackets()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("BanDuplicateItemOwner is read, and only BanDuplicateItemOwner")
	void readsBanDuplicateItemOwner()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("BanDuplicateItemOwner", "True");
		OptionsSettings expected = OptionsSettings.from(new L2Properties().setLog(false));
		OptionsSettings actual = OptionsSettings.from(properties);
		assertThat(actual.banDuplicateItemOwner()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
