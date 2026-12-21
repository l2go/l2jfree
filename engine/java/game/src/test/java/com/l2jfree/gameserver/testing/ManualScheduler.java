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

import java.time.Duration;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.l2jfree.gameserver.WorldScheduler;

/**
 * A scheduler on virtual time. {@link #advance(Duration)} runs the tasks that fall due, in the order of their due time
 * and then of their arrival, on the thread that calls it: that thread is the world thread. The clock it drives moves to
 * the due time of each task as the task runs.
 */
public final class ManualScheduler implements WorldScheduler
{
	private final class Task implements ScheduledFuture<Object>
	{
		private final long _sequence = _next++;
		private final Runnable _runnable;
		private final long _period;
		private long _due;
		private boolean _cancelled;
		private boolean _done;
		
		private Task(Runnable runnable, long due, long period)
		{
			_runnable = runnable;
			_due = due;
			_period = period;
		}
		
		@Override
		public long getDelay(TimeUnit unit)
		{
			return unit.convert(_due - _clock.millis(), TimeUnit.MILLISECONDS);
		}
		
		@Override
		public int compareTo(Delayed other)
		{
			return Long.compare(getDelay(TimeUnit.MILLISECONDS), other.getDelay(TimeUnit.MILLISECONDS));
		}
		
		@Override
		public boolean cancel(boolean mayInterruptIfRunning)
		{
			final boolean was = !_cancelled && !_done;
			_cancelled = true;
			_queue.remove(this);
			return was;
		}
		
		@Override
		public boolean isCancelled()
		{
			return _cancelled;
		}
		
		@Override
		public boolean isDone()
		{
			return _cancelled || _done;
		}
		
		@Override
		public Object get() throws ExecutionException
		{
			return null;
		}
		
		@Override
		public Object get(long timeout, TimeUnit unit) throws ExecutionException
		{
			return null;
		}
	}
	
	private final FixedClock _clock;
	private final PriorityQueue<Task> _queue = new PriorityQueue<>(
			Comparator.<Task> comparingLong(task -> task._due).thenComparingLong(task -> task._sequence));
	private long _next;
	
	public ManualScheduler(FixedClock clock)
	{
		_clock = clock;
	}
	
	@Override
	public ScheduledFuture<?> schedule(Runnable r, long delay)
	{
		return add(new Task(r, _clock.millis() + Math.max(0, delay), 0));
	}
	
	@Override
	public ScheduledFuture<?> scheduleAtFixedRate(Runnable r, long delay, long period)
	{
		return add(new Task(r, _clock.millis() + Math.max(0, delay), Math.max(1, period)));
	}
	
	@Override
	public void execute(Runnable r)
	{
		add(new Task(r, _clock.millis(), 0));
	}
	
	@Override
	public boolean isWorldThread()
	{
		return true;
	}
	
	private Task add(Task task)
	{
		_queue.add(task);
		return task;
	}
	
	/** Runs everything that falls due within {@code duration} and leaves the clock at the end of it. */
	public void advance(Duration duration)
	{
		final long end = _clock.millis() + duration.toMillis();
		while (!_queue.isEmpty() && _queue.peek()._due <= end)
		{
			final Task task = _queue.poll();
			_clock.set(Math.max(_clock.millis(), task._due));
			task._runnable.run();
			if (task._period > 0 && !task._cancelled)
			{
				task._due += task._period;
				_queue.add(task);
			}
			else
				task._done = true;
		}
		_clock.set(end);
	}
	
	/** The number of tasks that wait. */
	public int pending()
	{
		return _queue.size();
	}
}
