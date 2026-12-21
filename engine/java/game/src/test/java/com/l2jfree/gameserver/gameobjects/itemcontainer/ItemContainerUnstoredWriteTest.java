/*
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 */
package com.l2jfree.gameserver.gameobjects.itemcontainer;

import static org.assertj.core.api.Assertions.assertThat;

import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.config.L2Properties;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.templates.L2EtcItem;
import com.l2jfree.gameserver.model.items.templates.L2EtcItemType;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.persistence.WorldDatabase;
import com.l2jfree.gameserver.persistence.WorldTransaction;
import com.l2jfree.gameserver.persistence.item.ItemRepository;
import com.l2jfree.gameserver.persistence.item.ItemRepository.ItemRow;
import com.l2jfree.gameserver.persistence.player.PlayerRepository;
import com.l2jfree.gameserver.persistence.player.PlayerRepository.PlayerRow;
import com.l2jfree.gameserver.templates.StatsSet;

/**
 * A small adena gain is not written when it happens. The periodic save of the player writes it, together with every
 * other item that changed since its last write, and leaves the items that are already stored alone.
 */
@Tag("integration")
class ItemContainerUnstoredWriteTest
{
	private static final int PLAYER = 1_960_000_301;
	private static final int ADENA = 1_960_000_401;
	private static final int FRESH = 1_960_000_402;
	private static final int CLEAN = 1_960_000_403;
	private static final String PREFIX = "ItemContainerUnstoredWriteTest";
	
	private Settings _settings;
	
	@BeforeAll
	static void startTheDatabase()
	{
		WorldDatabase.start();
	}
	
	@BeforeEach
	void dropRateOne()
	{
		_settings = Settings.current();
		adenaRate("1");
	}
	
	@AfterEach
	void removeWhatTheTestAdded()
	{
		WorldServices.publish(settings -> _settings);
		WorldDatabase.execute("DELETE FROM item WHERE id IN (" + ADENA + ", " + FRESH + ", " + CLEAN + ")");
		WorldDatabase.execute("DELETE FROM player WHERE id = " + PLAYER);
	}
	
	@Test
	@DisplayName("only adena below the drop rate sum is a small gain")
	void onlySmallAdenaIsDeferred()
	{
		assertThat(ItemContainer.isSmallAdenaGain(PlayerInventory.ADENA_ID, 9_999)).isTrue();
		assertThat(ItemContainer.isSmallAdenaGain(PlayerInventory.ADENA_ID, 10_000)).isFalse();
		assertThat(ItemContainer.isSmallAdenaGain(PlayerInventory.ANCIENT_ADENA_ID, 1)).isFalse();
		assertThat(ItemContainer.isSmallAdenaGain(1060, 1)).isFalse();
		
		adenaRate("2");
		assertThat(ItemContainer.isSmallAdenaGain(PlayerInventory.ADENA_ID, 19_999)).isTrue();
		assertThat(ItemContainer.isSmallAdenaGain(PlayerInventory.ADENA_ID, 20_000)).isFalse();
	}
	
	@Test
	@DisplayName("the save writes the changed and the new items and leaves the stored ones as they are")
	void saveWritesWhatChangedSinceTheLastWrite() throws Exception
	{
		PlayerRepository.getInstance().insertPlayer(newPlayer());
		L2Item template = adena();
		
		L2ItemInstance gain = item(ADENA, template, 100);
		L2ItemInstance clean = item(CLEAN, template, 7);
		assertThat(WorldTransaction.run("first write", () -> {
			gain.updateDatabase(true);
			clean.updateDatabase(true);
		})).isTrue();
		
		gain.setCount(150); // a small gain: nothing wrote it
		L2ItemInstance fresh = item(FRESH, template, 3);
		assertThat(stored(ADENA).count()).isEqualTo(100);
		assertThat(stored(FRESH)).isNull();
		
		assertThat(WorldTransaction.run("save", () -> ItemContainer.writeUnstored(List.of(gain, clean, fresh)))).isTrue();
		
		assertThat(stored(ADENA).count()).isEqualTo(150);
		assertThat(stored(FRESH).count()).isEqualTo(3);
		assertThat(stored(CLEAN).count()).isEqualTo(7);
		assertThat(gain.storedInDatabase()).isTrue();
		assertThat(fresh.storedInDatabase()).isTrue();
	}
	
	private static PlayerRow newPlayer()
	{
		PlayerRow row = new PlayerRow();
		row.id = PLAYER;
		row.accountName = PREFIX + "_account";
		row.name = PREFIX + "_Hero";
		row.title = "";
		row.raceId = 0;
		row.activeClassId = 0;
		row.baseClassId = 0;
		row.level = 1;
		row.newbieRewardMask = 1;
		return row;
	}
	
	private static L2ItemInstance item(int id, L2Item template, long count)
	{
		L2ItemInstance item = new L2ItemInstance(id, template);
		item.setOwnerId(PLAYER);
		item.setLocation(L2ItemInstance.ItemLocation.INVENTORY);
		item.setCount(count);
		return item;
	}
	
	private static L2Item adena()
	{
		StatsSet set = new StatsSet();
		set.set("item_id", 57);
		set.set("item_display_id", 57);
		set.set("name", "Adena");
		set.set("type1", 4);
		set.set("type2", 4);
		set.set("weight", 0);
		set.set("crystallizable", false);
		set.set("stackable", true);
		set.set("material", 0);
		set.set("crystal_type", 0);
		set.set("duration", -1);
		set.set("time", -1);
		set.set("bodypart", 0);
		set.set("price", 0);
		set.set("crystal_count", 0);
		set.set("handler", "none");
		set.set("skills_item", "");
		return new L2EtcItem(L2EtcItemType.MONEY, set);
	}
	
	private static ItemRow stored(int id) throws Exception
	{
		for (ItemRow row : ItemRepository.getInstance().loadItems(null, PLAYER, "INVENTORY", "PAPERDOLL"))
		{
			if (row.id() == id)
				return row;
		}
		return null;
	}

	
	private static void adenaRate(String rate)
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("RateDropAdena", rate);
		WorldServices.publish(settings -> settings.withRates(RatesSettings.from(properties)));
	}
}
