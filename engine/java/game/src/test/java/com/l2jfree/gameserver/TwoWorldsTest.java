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
package com.l2jfree.gameserver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.l2jfree.L2DatabaseFactory;
import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.idfactory.IdFactory;
import com.l2jfree.gameserver.model.quest.Quest;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.persistence.WorldDatabase;
import com.l2jfree.gameserver.persistence.WorldSchemas;
import com.l2jfree.gameserver.persistence.player.PlayerRepository;
import com.l2jfree.gameserver.persistence.player.PlayerRepository.PlayerRow;
import com.l2jfree.gameserver.settings.DatabaseSettings;
import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.testing.TestDatabase;
import com.l2jfree.testing.TestDatabases;

/**
 * Two worlds live in one JVM at once, each with its own database, settings, clock, object registry and world thread.
 */
@Tag("integration")
class TwoWorldsTest
{
	private static final int PLAYER = 1_960_000_901;
	
	@Test
	void twoWorldsDoNotShareWhatIsTheirs() throws Exception
	{
		final WorldServices first = world(2, 1_000);
		final WorldServices second = world(5, 2_000);
		try
		{
			assertThat((double)first.call(() -> Settings.current().rates().rateDropAdena())).isEqualTo(2);
			assertThat((double)second.call(() -> Settings.current().rates().rateDropAdena())).isEqualTo(5);
			assertThat((long)first.call(() -> WorldClock.current().millis())).isEqualTo(1_000);
			assertThat((long)second.call(() -> WorldClock.current().millis())).isEqualTo(2_000);
			
			// what is put into the registry of one world is not in the other
			final L2Object object = mock(L2Object.class);
			when(object.getObjectId()).thenReturn(PLAYER);
			when(object.getPrimaryKey()).thenReturn(PLAYER);
			first.run(() -> L2World.getInstance().storeObject(object));
			assertThat(first.call(() -> L2World.getInstance().findObject(PLAYER))).isSameAs(object);
			assertThat(second.call(() -> L2World.getInstance().findObject(PLAYER))).isNull();
			
			// a player written by one world is read from its database alone
			first.<Void, Exception> call(() -> {
				PlayerRepository.getInstance().insertPlayer(player());
				return null;
			});
			assertThat((int)first.call(TwoWorldsTest::storedPlayers)).isEqualTo(1);
			assertThat((int)second.call(TwoWorldsTest::storedPlayers)).isZero();
			
			// each world runs its tasks on a world thread of its own
			final Thread firstThread = worldThread(first);
			final Thread secondThread = worldThread(second);
			assertThat(firstThread).isNotSameAs(secondThread);
			
			// each world hands out object ids of its own, from its own database
			assertThat(first.call(IdFactory::getInstance)).isNotSameAs(second.call(IdFactory::getInstance));
			
			// a quest and its timer are known to the world that made them alone
			final Quest quest = first.call(() -> new Quest(-1, "two_worlds", "Two worlds"));
			first.run(() -> quest.startQuestTimer("tick", 60_000, null, null));
			assertThat(first.call(() -> quest.getQuestTimer("tick", null, null))).isNotNull();
			assertThat(second.call(() -> quest.getQuestTimer("tick", null, null))).isNull();
			
			// stopping one world leaves the other at work, with its database
			stop(first);
			assertThat(worldThread(second)).isSameAs(secondThread);
			assertThat((int)second.call(TwoWorldsTest::storedPlayers)).isZero();
		}
		finally
		{
			stop(second);
		}
	}
	
	/** A world with a database of its own, a rate and a time that tell it from another one. */
	private static WorldServices world(int adenaRate, long time) throws Exception
	{
		final TestDatabase database = TestDatabases.postgres();
		try (Connection connection = database.connect(); Statement statement = connection.createStatement())
		{
			statement.execute("CREATE EXTENSION IF NOT EXISTS citext SCHEMA public");
			statement.execute("CREATE SCHEMA world");
			statement.execute("CREATE SCHEMA catalog");
			statement.execute("CREATE SCHEMA report");
		}
		
		final L2Properties rates = new L2Properties().setLog(false);
		rates.setProperty("RateDropAdena", Integer.toString(adenaRate));
		
		final WorldServices world = new WorldServices();
		world.<Void, Exception> call(() -> {
			WorldServices.publish(settings -> settings
					.withDatabase(new DatabaseSettings("org.postgresql.Driver", database.jdbcUrl(), database.user(),
							database.password(), "catalog", 4, 1))
					.withRates(RatesSettings.from(rates)));
			WorldServices.useClock(() -> time);
			WorldSchemas.prepare(L2DatabaseFactory.getInstance().getDataSource(), WorldDatabase.CATALOG);
			return null;
		});
		return world;
	}
	
	private static Thread worldThread(WorldServices world) throws Exception
	{
		final CompletableFuture<Thread> thread = new CompletableFuture<Thread>();
		world.run(() -> ThreadPoolManager.getInstance().execute(() -> {
			assertThat(WorldServices.current()).isSameAs(world);
			thread.complete(Thread.currentThread());
		}));
		return thread.get(10, TimeUnit.SECONDS);
	}
	
	private static int storedPlayers() throws Exception
	{
		try (Connection connection = L2DatabaseFactory.getInstance().getPoolConnection();
				Statement statement = connection.createStatement();
				ResultSet result = statement.executeQuery("SELECT count(*) FROM player WHERE id = " + PLAYER))
		{
			result.next();
			return result.getInt(1);
		}
	}
	
	private static void stop(WorldServices world) throws Exception
	{
		world.<Void, Exception> call(() -> {
			ThreadPoolManager.getInstance().shutdown();
			L2DatabaseFactory.getInstance().shutdown();
			return null;
		});
	}
	
	private static PlayerRow player()
	{
		final PlayerRow row = new PlayerRow();
		row.id = PLAYER;
		row.accountName = "TwoWorldsTest_account";
		row.name = "TwoWorlds";
		row.title = "";
		row.newbieRewardMask = 1;
		row.level = 1;
		return row;
	}
}
