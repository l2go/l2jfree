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

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.UnaryOperator;

import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.tools.random.Rnd;

/**
 * The clock, the dice and the settings of the world, behind {@link WorldClock#current()},
 * {@link WorldRandom#current()} and {@link Settings#current()}. The server runs on the system clock, on {@code Rnd} and
 * on what its files say; a test replaces them and puts them back.
 */
public final class WorldServices
{
	private static final class RndRandom implements WorldRandom
	{
		@Override
		public double nextDouble()
		{
			return Rnd.nextDouble();
		}
		
		@Override
		public double nextDouble(double bound)
		{
			return Rnd.nextDouble() * bound;
		}
		
		@Override
		public int nextInt(int n)
		{
			return Rnd.nextInt(n);
		}
		
		@Override
		public long nextLong(long n)
		{
			return Rnd.nextLong(n);
		}
		
		@Override
		public double nextGaussian()
		{
			return Rnd.nextGaussian();
		}
		
		@Override
		public boolean nextBoolean()
		{
			return Rnd.nextBoolean();
		}
		
		@Override
		public byte[] nextBytes(byte[] array)
		{
			return Rnd.nextBytes(array);
		}
		
		@Override
		public boolean calcChance(double chance, int maxChance)
		{
			return Rnd.calcChance(chance, maxChance);
		}
	}
	
	private static final AtomicReference<WorldClock> CLOCK = new AtomicReference<>(System::currentTimeMillis);
	
	private static final AtomicReference<WorldRandom> RANDOM = new AtomicReference<>(new RndRandom());
	
	private static final AtomicReference<Settings> SETTINGS = new AtomicReference<>(Settings.defaults());
	
	private WorldServices()
	{
	}
	
	static WorldClock clock()
	{
		return CLOCK.get();
	}
	
	static WorldRandom random()
	{
		return RANDOM.get();
	}
	
	public static Settings settings()
	{
		return SETTINGS.get();
	}
	
	/** A loader of a configuration file publishes what it read; the change is applied to the settings of that moment. */
	public static void publish(UnaryOperator<Settings> change)
	{
		SETTINGS.updateAndGet(change);
	}
	
	/** For a test: the clock the world runs on from now. Returns the one to put back. */
	public static WorldClock useClock(WorldClock clock)
	{
		return CLOCK.getAndSet(clock);
	}
	
	/** For a test: the dice the world throws from now. Returns the ones to put back. */
	public static WorldRandom useRandom(WorldRandom random)
	{
		return RANDOM.getAndSet(random);
	}
}
