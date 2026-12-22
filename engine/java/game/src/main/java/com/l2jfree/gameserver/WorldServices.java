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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.tools.random.Rnd;

/**
 * The clock, the dice and the settings of the world, behind {@link WorldClock#current()},
 * {@link WorldRandom#current()} and {@link Settings#current()}. The server runs on the system clock, on {@code Rnd} and
 * on what its files say; a test replaces them and puts them back. Every world has
 * its own of the three.
 * <p>
 * An instance holds the services of one world, and is the binding that says which world a thread works for: a world
 * runs its start inside {@link #call}, and every thread it creates carries the binding on, through {@link #carrier()}.
 * There is no world to fall back to: {@link #current()} outside a binding is an error that names the thread.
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
	
	private static final ScopedValue<WorldServices> CURRENT = ScopedValue.newInstance();
	
	private final AtomicReference<WorldClock> _clock = new AtomicReference<>(System::currentTimeMillis);
	
	private final AtomicReference<WorldRandom> _random = new AtomicReference<>(new RndRandom());
	
	private final AtomicReference<Settings> _settings = new AtomicReference<>(Settings.defaults());
	
	private final Map<Class<?>, Slot> _slots = new ConcurrentHashMap<Class<?>, Slot>();
	
	/** @return the world the calling thread works for */
	public static WorldServices current()
	{
		if (!CURRENT.isBound())
			throw new IllegalStateException("no world is bound on thread " + Thread.currentThread().getName());
		
		return CURRENT.get();
	}
	
	/**
	 * What a thread has to do with its task to work for the world of the thread that asks: taken where the thread is
	 * created, applied to what it will run. Outside a world it changes nothing.
	 */
	public static UnaryOperator<Runnable> carrier()
	{
		if (!CURRENT.isBound())
			return UnaryOperator.identity();
		
		final WorldServices world = CURRENT.get();
		return task -> () -> world.run(task);
	}
	
	public void run(Runnable task)
	{
		ScopedValue.where(CURRENT, this).run(task);
	}
	
	public <R, X extends Throwable> R call(ScopedValue.CallableOp<R, X> task) throws X
	{
		return ScopedValue.where(CURRENT, this).call(task);
	}
	
	/**
	 * The service of this world, built on the first request. A request made while the service is being built, by the
	 * thread that builds it, gets null, as a static holder class would give it.
	 */
	public <T> T get(Class<T> type, Supplier<? extends T> build)
	{
		return type.cast(_slots.computeIfAbsent(type, key -> new Slot()).get(build));
	}
	
	static WorldClock clock()
	{
		return current()._clock.get();
	}
	
	static WorldRandom random()
	{
		return current()._random.get();
	}
	
	public static Settings settings()
	{
		return current()._settings.get();
	}
	
	/** A loader of a configuration file publishes what it read; the change is applied to the settings of that moment. */
	public static void publish(UnaryOperator<Settings> change)
	{
		current()._settings.updateAndGet(change);
	}
	
	/** For a test: the clock the world runs on from now. Returns the one to put back. */
	public static WorldClock useClock(WorldClock clock)
	{
		return current()._clock.getAndSet(clock);
	}
	
	/** For a test: the dice the world throws from now. Returns the ones to put back. */
	public static WorldRandom useRandom(WorldRandom random)
	{
		return current()._random.getAndSet(random);
	}
	
	/** Puts a service in the place of the one the world has, for a table that is loaded again. */
	public <T> void replace(Class<T> type, T service)
	{
		_slots.computeIfAbsent(type, key -> new Slot()).set(service);
	}

	/** One service. The lock is its own, so building one service can ask for another. */
	private static final class Slot
	{
		private volatile Object _service;
		private boolean _building;
		
		void set(Object service)
		{
			_service = service;
		}

		Object get(Supplier<?> build)
		{
			if (_service != null)
				return _service;
			
			synchronized (this)
			{
				if (_service == null && !_building)
				{
					_building = true;
					try
					{
						_service = build.get();
					}
					finally
					{
						_building = false;
					}
				}
				
				return _service;
			}
		}
	}
}
