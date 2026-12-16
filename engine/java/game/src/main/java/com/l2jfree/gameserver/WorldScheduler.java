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

import java.util.concurrent.ScheduledFuture;

/**
 * What the world needs of time: tasks that run on the world thread, now or later. {@link ThreadPoolManager} is the one
 * that runs on a clock; a test brings a scheduler it advances by hand.
 */
public interface WorldScheduler
{
	/** Runs {@code r} once, {@code delay} milliseconds from now, as a task of the world. */
	ScheduledFuture<?> schedule(Runnable r, long delay);
	
	/** Runs {@code r} every {@code period} milliseconds, the first time {@code delay} milliseconds from now. */
	ScheduledFuture<?> scheduleAtFixedRate(Runnable r, long delay, long period);
	
	/** Runs {@code r} as the next task of the world. */
	void execute(Runnable r);
	
	/** Whether the caller is the world thread. */
	boolean isWorldThread();
}
