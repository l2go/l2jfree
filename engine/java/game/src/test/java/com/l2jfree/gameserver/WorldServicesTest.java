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

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.util.concurrent.VirtualTaskExecutor;

/** What binds a thread to a world, and what a world keeps. */
class WorldServicesTest
{
	/** A thread that nobody bound, as the tests themselves run inside a world. */
	private static Throwable failureOutsideAWorld() throws Exception
	{
		final CompletableFuture<Throwable> failure = new CompletableFuture<Throwable>();
		new Thread(() -> {
			try
			{
				WorldServices.current();
				failure.complete(null);
			}
			catch (RuntimeException e)
			{
				failure.complete(e);
			}
		}, "stray").start();
		return failure.get(10, TimeUnit.SECONDS);
	}

	@Test
	void thereIsNoWorldOutsideABinding() throws Exception
	{
		assertThat(failureOutsideAWorld()).isInstanceOf(IllegalStateException.class)
				.hasMessage("no world is bound on thread stray");
	}
	
	@Test
	void aBindingEndsWithItsTask()
	{
		final WorldServices around = WorldServices.current();
		final WorldServices world = new WorldServices();

		world.run(() -> assertThat(WorldServices.current()).isSameAs(world));

		assertThat(WorldServices.current()).isSameAs(around);
	}
	
	@Test
	void aThreadCreatedInAWorldWorksForIt() throws Exception
	{
		final WorldServices world = new WorldServices();
		
		final CompletableFuture<WorldServices> platform = new CompletableFuture<WorldServices>();
		final CompletableFuture<WorldServices> virtual = new CompletableFuture<WorldServices>();
		world.run(() -> {
			new Thread(WorldServices.carrier().apply(() -> platform.complete(WorldServices.current()))).start();
			new VirtualTaskExecutor("bound", WorldServices.carrier())
					.execute(() -> virtual.complete(WorldServices.current()));
		});
		
		assertThat(platform.get(10, TimeUnit.SECONDS)).isSameAs(world);
		assertThat(virtual.get(10, TimeUnit.SECONDS)).isSameAs(world);
	}
	
	@Test
	void eachWorldKeepsItsOwnService()
	{
		final WorldServices first = new WorldServices();
		final WorldServices second = new WorldServices();
		
		final StringBuilder one = first.get(StringBuilder.class, StringBuilder::new);
		
		assertThat(first.get(StringBuilder.class, StringBuilder::new)).isSameAs(one);
		assertThat(second.get(StringBuilder.class, StringBuilder::new)).isNotSameAs(one);
	}
	
	@Test
	void eachWorldHasItsOwnClockAndSettings()
	{
		final WorldServices first = new WorldServices();
		final WorldServices second = new WorldServices();
		
		first.run(() -> WorldServices.useClock(() -> 42L));
		
		assertThat((long)first.call(() -> WorldClock.current().millis())).isEqualTo(42L);
		assertThat((long)second.call(() -> WorldClock.current().millis())).isGreaterThan(42L);
		final Settings settings = first.call(Settings::current);
		assertThat(second.call(Settings::current)).isNotSameAs(settings);
	}
	
	@Test
	void aServiceIsBuiltOnceAndIsNotThereWhileItIsBuilt()
	{
		final WorldServices world = new WorldServices();
		final AtomicInteger built = new AtomicInteger();
		
		final String service = world.get(String.class, () -> {
			assertThat(world.get(String.class, () -> "again")).isNull();
			// another service can be built on the way
			return "service " + built.incrementAndGet() + " " + world.get(Integer.class, () -> 7);
		});
		
		assertThat(service).isEqualTo("service 1 7");
		assertThat(world.get(String.class, () -> "again")).isEqualTo("service 1 7");
	}
}
