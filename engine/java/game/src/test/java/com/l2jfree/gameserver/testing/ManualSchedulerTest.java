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

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.WorldClock;
import com.l2jfree.gameserver.WorldRandom;
import com.l2jfree.gameserver.WorldServices;

class ManualSchedulerTest
{
	private final FixedClock clock = new FixedClock(1_000);
	private final ManualScheduler scheduler = new ManualScheduler(clock);

	@Test
	void tasksRunInTheOrderOfTheirDueTimeAndThenOfTheirArrival()
	{
		List<String> ran = new ArrayList<>();
		scheduler.schedule(() -> ran.add("late"), 300);
		scheduler.schedule(() -> ran.add("first of the two"), 100);
		scheduler.schedule(() -> ran.add("second of the two"), 100);
		scheduler.execute(() -> ran.add("now"));

		scheduler.advance(Duration.ofMillis(300));

		assertThat(ran).containsExactly("now", "first of the two", "second of the two", "late");
	}

	@Test
	void aTaskSeesTheClockAtItsDueTimeAndTheClockEndsWhereTheAdvanceEnds()
	{
		List<Long> seen = new ArrayList<>();
		scheduler.schedule(() -> seen.add(clock.millis()), 250);

		scheduler.advance(Duration.ofMillis(1_000));

		assertThat(seen).containsExactly(1_250L);
		assertThat(clock.millis()).isEqualTo(2_000L);
	}

	@Test
	void aTaskThatIsNotDueYetWaits()
	{
		List<String> ran = new ArrayList<>();
		scheduler.schedule(() -> ran.add("x"), 500);

		scheduler.advance(Duration.ofMillis(499));
		assertThat(ran).isEmpty();
		assertThat(scheduler.pending()).isEqualTo(1);

		scheduler.advance(Duration.ofMillis(1));
		assertThat(ran).containsExactly("x");
	}

	@Test
	void aTaskAtFixedRateRunsEveryPeriodUntilItIsCancelled()
	{
		List<Long> seen = new ArrayList<>();
		ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> seen.add(clock.millis()), 100, 100);

		scheduler.advance(Duration.ofMillis(350));
		assertThat(seen).containsExactly(1_100L, 1_200L, 1_300L);

		assertThat(future.cancel(false)).isTrue();
		scheduler.advance(Duration.ofMillis(1_000));
		assertThat(seen).hasSize(3);
		assertThat(future.isCancelled()).isTrue();
	}

	@Test
	void aTaskThatSchedulesAnotherInsideTheAdvanceIsRunInTheSameAdvanceWhenDue()
	{
		List<String> ran = new ArrayList<>();
		scheduler.schedule(() -> {
			ran.add("outer");
			scheduler.schedule(() -> ran.add("inner"), 100);
		}, 100);

		scheduler.advance(Duration.ofMillis(300));

		assertThat(ran).containsExactly("outer", "inner");
	}

	@Test
	void theWorldReadsTheClockAndTheDiceItWasGiven()
	{
		WorldClock clockBefore = WorldServices.useClock(clock);
		WorldRandom randomBefore = WorldServices.useRandom(new SeededRandom(7));
		try
		{
			assertThat(WorldClock.current().millis()).isEqualTo(1_000L);
			int first = WorldRandom.current().get(1_000_000);
			WorldServices.useRandom(new SeededRandom(7));
			assertThat(WorldRandom.current().get(1_000_000)).isEqualTo(first);
		}
		finally
		{
			WorldServices.useClock(clockBefore);
			WorldServices.useRandom(randomBefore);
		}
	}

	@Test
	void aNumberBetweenTwoLimitsIncludesBothAndTakesThemInEitherOrder()
	{
		WorldRandom dice = new SeededRandom(1);
		for (int i = 0; i < 500; i++)
		{
			assertThat(dice.get(3, 5)).isBetween(3, 5);
			assertThat(dice.get(5, 3)).isBetween(3, 5);
			assertThat(dice.get(10)).isBetween(0, 9);
		}
	}
}
