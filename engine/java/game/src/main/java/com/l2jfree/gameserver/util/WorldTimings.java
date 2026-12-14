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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;

/**
 * Measurement branch only, not for main. Counts every timed call by key (thread, bucket, name): calls, total time,
 * longest, and a histogram by powers of two of the nanoseconds. The world thread writes a cumulative dump every ten
 * seconds; a run is the difference of two dumps. A bucket is counted as a whole, so a geodata read inside a think is in
 * both. The thread of NPC thinks is counted apart.
 */
public final class WorldTimings
{
	public static final int GEODATA = 0;
	public static final int THINK = 1;
	public static final int APPLY = 2;
	public static final int QUEST = 3;
	private static final String[] NAMES = { "geodata", "think", "apply", "quest" };
	private static final int BUCKETS = NAMES.length;
	private static final int HIST = 48;
	
	private static final Logger _log = LoggerFactory.getLogger(WorldTimings.class);
	private static final long DUMP_NANOS = TimeUnit.SECONDS.toNanos(10);
	private static final String NPC_THREAD = "l2jfree-npc";
	
	private static final class Stat
	{
		private long _calls;
		private long _ns;
		private long _max;
		private final long[] _hist = new long[HIST];
		
		private synchronized void add(long ns)
		{
			_calls++;
			_ns += ns;
			if (ns > _max)
				_max = ns;
			_hist[Math.min(HIST - 1, 63 - Long.numberOfLeadingZeros(ns | 1L))]++;
		}
		
		private synchronized String line()
		{
			final StringBuilder h = new StringBuilder();
			for (int i = 0; i < HIST; i++)
				h.append(i == 0 ? "" : ",").append(_hist[i]);
			return "calls=" + _calls + " ns=" + _ns + " max=" + _max + " h=" + h;
		}
	}
	
	private static final Map<String, Stat> STATS = new ConcurrentHashMap<>();
	
	// The world thread only.
	private static final int[] _depth = new int[BUCKETS];
	private static long _taskStart;
	private static long _lastDump = System.nanoTime();
	
	// The thread of NPC thinks only.
	private static final int[] _npcDepth = new int[BUCKETS];
	
	private WorldTimings()
	{
	}
	
	private static void put(String key, long ns)
	{
		STATS.computeIfAbsent(key, k -> new Stat()).add(ns);
	}
	
	/** A duration that does not belong to a bucket: a wait, a latency. */
	public static void note(String key, long ns)
	{
		put("any|" + key, ns);
	}
	
	/** Something that happened, counted. */
	public static void event(String name)
	{
		put("event|" + name, 0L);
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
	
	public static void end(int bucket, long begin, String name)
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
		final String side = world ? "world|" : "npc|";
		put(side + NAMES[bucket] + "|*", spent);
		put(side + NAMES[bucket] + "|" + name, spent);
	}
	
	public static void taskBegin()
	{
		_taskStart = System.nanoTime();
	}
	
	public static void taskEnd()
	{
		final long now = System.nanoTime();
		put("world|task|*", now - _taskStart);
		if (now - _lastDump < DUMP_NANOS)
			return;
		
		_lastDump = now;
		final long wall = System.currentTimeMillis();
		for (Map.Entry<String, Stat> entry : STATS.entrySet())
			_log.info("WORLDTIMINGS t=" + wall + " " + entry.getKey() + " " + entry.getValue().line());
	}
}
