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
package com.l2jfree.gameserver.testing;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.l2jfree.L2DatabaseFactory;
import com.l2jfree.SettingsFiles;
import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.datatables.CharTemplateTable;
import com.l2jfree.gameserver.datatables.NpcTable;
import com.l2jfree.gameserver.event.WorldEvents;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2MonsterInstance;
import com.l2jfree.gameserver.idfactory.IdFactory;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.packets.L2ServerPacket;
import com.l2jfree.gameserver.settings.DatabaseSettings;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.testing.TestDatabase;
import com.l2jfree.testing.TestDatabases;

/**
 * A world of its own for a scenario: the real services over a fresh database with the catalog of the datapack, a clock
 * and dice the test sets, tasks that run only when the test moves time, and clients that write down what they are sent.
 */
public final class WorldHarness
{
	private static final File DATAPACK = new File("../../../l2jfree-datapack");
	private static final Path CATALOG = DATAPACK.toPath().resolve("catalog");
	
	private final WorldServices _world = new WorldServices();
	private final FixedClock _clock = new FixedClock(1_000_000_000L);
	private final ManualScheduler _scheduler = new ManualScheduler(_clock);
	
	private WorldHarness()
	{
	}
	
	/** What a scenario does in the world. */
	@FunctionalInterface
	public interface Scenario
	{
		void play(WorldHarness harness) throws Exception;
	}
	
	/** Builds a world, plays the scenario in it and stops it. */
	public static void play(long seed, Scenario scenario) throws Exception
	{
		final WorldHarness harness = new WorldHarness();
		final TestDatabase database = TestDatabases.postgres();
		try (Connection connection = database.connect(); Statement statement = connection.createStatement())
		{
			statement.execute("CREATE EXTENSION IF NOT EXISTS citext SCHEMA public");
			statement.execute("CREATE SCHEMA world");
			statement.execute("CREATE SCHEMA catalog");
			statement.execute("CREATE SCHEMA report");
		}
		
		harness._world.<Void, Exception> call(() -> {
			SettingsFiles.load();
			WorldServices.publish(settings -> settings.withDatabase(new DatabaseSettings("org.postgresql.Driver",
					database.jdbcUrl(), database.user(), database.password(), "catalog", 4, 1)));
			WorldServices.publish(settings -> settings.withServer(settings.server().withDatapackRoot(DATAPACK)));
			WorldServices.useClock(harness._clock);
			WorldServices.useRandom(new SeededRandom(seed));
			ThreadPoolManager.getInstance().drive(harness._scheduler);
			try
			{
				L2DatabaseFactory.getInstance().prepareSchemas(CATALOG);
				scenario.play(harness);
			}
			finally
			{
				ThreadPoolManager.getInstance().shutdown();
				L2DatabaseFactory.getInstance().shutdown();
			}
			return null;
		});
	}
	
	/** Writes the names of the events of this world into {@code journal}, in the order they happen. */
	public void record(List<String> journal)
	{
		WorldEvents.current().observe(event -> journal.add(event.getClass().getSimpleName()));
	}
	
	/** Moves time on, running what falls due. */
	public void advance(Duration duration)
	{
		_scheduler.advance(duration);
	}
	
	/** A new first-class fighter, not yet in the world, whose client writes the names of its packets into {@code seen}. */
	public L2Player player(String name, List<String> seen)
	{
		final L2Player player = L2Player.create(IdFactory.getInstance().getNextId(),
				CharTemplateTable.getInstance().getTemplate(0), name + "_account", name, (byte)0, (byte)0, (byte)0, false);
		final L2Client client = mock(L2Client.class);
		doAnswer(invocation -> {
			seen.add(invocation.<L2ServerPacket> getArgument(0).getClass().getSimpleName());
			return null;
		}).when(client).sendPacket(any(L2ServerPacket.class));
		player.setClient(client);
		player.getStatus().setCurrentHpMp(player.getMaxHp(), player.getMaxMp());
		return player;
	}
	
	/** A new monster of the catalog, not yet in the world. */
	public L2MonsterInstance monster(int npcId)
	{
		final L2MonsterInstance monster = new L2MonsterInstance(IdFactory.getInstance().getNextId(),
				NpcTable.getInstance().getTemplate(npcId));
		monster.getStatus().setCurrentHpMp(monster.getMaxHp(), monster.getMaxMp());
		return monster;
	}
	
	/** A log to hand to {@link #player}. */
	public static List<String> log()
	{
		return new ArrayList<>();
	}
}
