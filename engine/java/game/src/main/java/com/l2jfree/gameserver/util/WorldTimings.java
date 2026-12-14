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
package com.l2jfree.gameserver.util;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLongArray;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;

/**
 * Measurement branch only, not for main. Counts, per window of five seconds, how long the world thread was busy with
 * tasks and how much of that was geodata and the think of NPCs. A bucket is counted as a whole: a geodata read inside a
 * think is in both. The thread of NPC thinks is counted apart, with the same buckets.
 */
public final class WorldTimings
{
	public static final int GEODATA = 0;
	public static final int THINK = 1;
	public static final int APPLY = 2;
	public static final int QUEST = 3;
	private static final String[] NAMES = { "geodata", "think", "apply", "quest" };
	private static final int BUCKETS = NAMES.length;
	
	private static final Logger _log = LoggerFactory.getLogger(WorldTimings.class);
	private static final long WINDOW_NANOS = TimeUnit.SECONDS.toNanos(5);
	private static final String NPC_THREAD = "l2jfree-npc";
	
	// The world thread only.
	private static final int[] _depth = new int[BUCKETS];
	private static final long[] _ns = new long[BUCKETS];
	private static final long[] _calls = new long[BUCKETS];
	private static long _taskStart;
	private static long _windowStart = System.nanoTime();
	private static long _busy;
	private static long _tasks;
	private static long _maxTask;
	
	// The thread of NPC thinks: one writer; the world thread reads and resets at the end of a window.
	private static final int[] _npcDepth = new int[BUCKETS];
	private static final AtomicLongArray _npcNs = new AtomicLongArray(BUCKETS);
	private static final AtomicLongArray _npcCalls = new AtomicLongArray(BUCKETS);
	
	private WorldTimings()
	{
	}
	
	/** @return a token for {@link #end}, or 0 when the caller is not counted or the bucket is already open */
	public static long begin(int bucket)
	{
		if (ThreadPoolManager.getInstance().isWorldThread())
			return _depth[bucket]++ > 0 ? 0L : System.nanoTime();
		if (NPC_THREAD.equals(Thread.currentThread().getName()))
			return _npcDepth[bucket]++ > 0 ? 0L : System.nanoTime();
		return 0L;
	}
	
	public static void end(int bucket, long begin)
	{
		final boolean world = ThreadPoolManager.getInstance().isWorldThread();
		final boolean npc = !world && NPC_THREAD.equals(Thread.currentThread().getName());
		if (!world && !npc)
			return;
		
		final int[] depth = world ? _depth : _npcDepth;
		if (begin == 0L)
		{
			if (depth[bucket] > 0)
				depth[bucket]--;
			return;
		}
		
		depth[bucket] = 0;
		final long spent = System.nanoTime() - begin;
		if (world)
		{
			_ns[bucket] += spent;
			_calls[bucket]++;
		}
		else
		{
			_npcNs.addAndGet(bucket, spent);
			_npcCalls.incrementAndGet(bucket);
		}
	}
	
	public static void taskBegin()
	{
		_taskStart = System.nanoTime();
	}
	
	public static void taskEnd()
	{
		final long now = System.nanoTime();
		final long spent = now - _taskStart;
		_busy += spent;
		_tasks++;
		_maxTask = Math.max(_maxTask, spent);
		if (now - _windowStart < WINDOW_NANOS)
			return;
		
		final StringBuilder line = new StringBuilder("WorldTimings: window " + (now - _windowStart) / 1_000_000
				+ " ms, busy " + _busy / 1_000_000 + " ms, tasks " + _tasks + ", max task " + _maxTask / 1000 + " us");
		for (int b = 0; b < BUCKETS; b++)
		{
			line.append(", world ").append(NAMES[b]).append(' ').append(_ns[b] / 1000).append(" us in ").append(_calls[b])
					.append(" calls");
			line.append(", npc ").append(NAMES[b]).append(' ').append(_npcNs.getAndSet(b, 0L) / 1000).append(" us in ")
					.append(_npcCalls.getAndSet(b, 0L)).append(" calls");
			_ns[b] = 0L;
			_calls[b] = 0L;
		}
		_log.info(line.toString());
		_windowStart = now;
		_busy = _tasks = _maxTask = 0L;
	}
}
