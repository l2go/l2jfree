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
package com.l2jfree.gameserver.gameobjects.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.WorldClock;
import com.l2jfree.gameserver.WorldRandom;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.testing.FixedClock;
import com.l2jfree.gameserver.testing.ManualScheduler;
import com.l2jfree.gameserver.testing.SeededRandom;

/**
 * A monster with hate on two players, thirty seconds of virtual time, and a log of what it decided. One seed makes one
 * log: the world reads time and dice through its doors, and the scheduler is advanced by the test. This repeats a fight;
 * what is right is shown by {@link NpcMindTest}.
 */
class MonsterReplayTest
{
	/** A monster that adds hate to two players by chance and attacks the one it hates most. */
	private static final class HunterAI extends L2CreatureAI
	{
		private final List<String> _log;
		private final L2Creature[] _players;
		private final int[] _hate;

		HunterAI(L2Creature.AIAccessor accessor, List<String> log, L2Creature... players)
		{
			super(accessor);
			_log = log;
			_players = players;
			_hate = new int[players.length];
		}

		@Override
		boolean proposesApart()
		{
			return true;
		}

		@Override
		protected void onEvtThink()
		{
			WorldRandom dice = WorldRandom.current();
			int best = 0;
			for (int i = 0; i < _players.length; i++)
			{
				_hate[i] += dice.get(1, 10);
				if (_hate[i] > _hate[best])
					best = i;
			}
			_log.add("hate " + Arrays.toString(_hate));
			performAttack(_players[best]);
		}

		@Override
		protected void onEvtAttacked(L2Creature attacker)
		{
		}

		@Override
		protected void onIntentionIdle()
		{
		}
	}

	private static List<String> fight(long seed)
	{
		FixedClock clock = new FixedClock(1_000_000);
		ManualScheduler scheduler = new ManualScheduler(clock);
		WorldClock clockBefore = WorldServices.useClock(clock);
		WorldRandom randomBefore = WorldServices.useRandom(new SeededRandom(seed));
		NpcMind.World worldBefore = NpcMind.useWorld(new NpcMind.World() {
			@Override
			public boolean onWorldThread()
			{
				return true;
			}

			@Override
			public void later(Runnable task)
			{
				scheduler.execute(task);
			}
		});
		var sightBefore = AbstractAI.sight;
		AbstractAI.sight = (actor, target) -> true;
		try
		{
			List<String> log = new ArrayList<>();
			Map<L2Creature, String> names = new IdentityHashMap<>();
			L2Creature first = player(names, "Ann");
			L2Creature second = player(names, "Bob");
			L2Creature monster = mock(L2Creature.class);
			L2Creature.AIAccessor accessor = mock(L2Creature.AIAccessor.class);
			when(monster.isVisible()).thenReturn(true);
			when(monster.hasAI()).thenReturn(true);
			when(accessor.getActor()).thenReturn(monster);
			doAnswer(invocation -> {
				log.add((clock.millis() - 1_000_000) + " attacks " + names.get(invocation.<L2Creature> getArgument(0)));
				return null;
			}).when(accessor).doAttack(any(L2Creature.class));

			HunterAI ai = new HunterAI(accessor, log, first, second);
			scheduler.scheduleAtFixedRate(() -> ai.notifyEvent(CtrlEvent.EVT_THINK), 1_000, 1_000);
			scheduler.advance(Duration.ofSeconds(30));
			return log;
		}
		finally
		{
			AbstractAI.sight = sightBefore;
			NpcMind.useWorld(worldBefore);
			WorldServices.useRandom(randomBefore);
			WorldServices.useClock(clockBefore);
		}
	}

	private static L2Creature player(Map<L2Creature, String> names, String name)
	{
		L2Creature player = mock(L2Creature.class);
		when(player.isVisible()).thenReturn(true);
		names.put(player, name);
		return player;
	}

	@Test
	void theMonsterDecidesOnceASecondForThirtySeconds()
	{
		List<String> log = fight(42);

		assertThat(log).hasSize(60);
		assertThat(log).filteredOn(line -> line.contains(" attacks ")).hasSize(30);
		assertThat(log.get(1)).startsWith("1000 attacks ");
		assertThat(log.get(59)).startsWith("30000 attacks ");
	}

	@Test
	void oneSeedMakesOneLog()
	{
		assertThat(fight(42)).isEqualTo(fight(42));
	}

	@Test
	void anotherSeedMakesAnotherLog()
	{
		assertThat(fight(42)).isNotEqualTo(fight(43));
	}
}
