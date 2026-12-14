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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.gameobjects.L2Object;

/**
 * Prepares the think of an NPC on its own thread, so the world thread only applies the result. The thread is a daemon:
 * the server is held up by the world thread, and a test JVM must be able to end. Work queued here is thought in order.
 * <p>
 * A think that runs here must not call {@link ThreadPoolManager#runOnWorld} while the world waits for this thread. The
 * world never waits: it queues the think and goes on. Only afterwards does this thread ask the world to apply.
 */
final class NpcMind
{
	static final String THREAD_NAME = "l2jfree-npc";
	
	private static final Logger _log = LoggerFactory.getLogger(NpcMind.class);
	
	/** The decision of the think this thread is preparing. Absent when the thread is not preparing one. */
	private static final ThreadLocal<Draft> DRAFT = new ThreadLocal<>();
	
	private static final class Holder
	{
		private static final ExecutorService EXECUTOR = Executors
				.newSingleThreadExecutor(Thread.ofPlatform().daemon(true).name(THREAD_NAME).factory());
	}
	
	private static final class Draft
	{
		private NpcDecision.Intent _intent = NpcDecision.Intent.NONE;
		private L2Object _target;
		private int _x, _y, _z, _offset;
		
		private NpcDecision toDecision(int generation)
		{
			return new NpcDecision(_intent, _target, _x, _y, _z, _offset, generation);
		}
	}
	
	private NpcMind()
	{
	}
	
	/** True while this thread prepares a think: a move is written to the draft and goes nowhere else. */
	static boolean isPlanning()
	{
		return DRAFT.get() != null;
	}
	
	/** By name, because a think that enters again must not queue behind itself. */
	static boolean isNpcThread()
	{
		return THREAD_NAME.equals(Thread.currentThread().getName());
	}
	
	static void planMoveTo(int x, int y, int z)
	{
		Draft draft = DRAFT.get();
		draft._intent = NpcDecision.Intent.MOVE_TO;
		draft._target = null;
		draft._x = x;
		draft._y = y;
		draft._z = z;
		draft._offset = 0;
	}
	
	static void planMoveToPawn(L2Object pawn, int offset)
	{
		Draft draft = DRAFT.get();
		draft._intent = NpcDecision.Intent.MOVE_TO_PAWN;
		draft._target = pawn;
		draft._x = pawn == null ? 0 : pawn.getX();
		draft._y = pawn == null ? 0 : pawn.getY();
		draft._z = pawn == null ? 0 : pawn.getZ();
		draft._offset = offset;
	}
	
	/** Queues one think. It returns at once; the caller may be the world thread. */
	static void submit(AbstractAI ai)
	{
		// The number is taken here, in the order the events came, not in the order the thoughts finish.
		final int generation = ai.nextDecisionGeneration();
		Holder.EXECUTOR.execute(() -> plan(ai, generation));
	}
	
	private static void plan(AbstractAI ai, int generation)
	{
		final Draft draft = new Draft();
		DRAFT.set(draft);
		try
		{
			ai.think();
		}
		catch (RuntimeException | Error e)
		{
			// a think that failed half way leaves no decision behind
			_log.warn("NPC think failed: " + ai._actor, e);
			return;
		}
		finally
		{
			DRAFT.remove();
		}
		
		final NpcDecision decision = draft.toDecision(generation);
		if (decision.intent() == NpcDecision.Intent.NONE)
			return;
		
		try
		{
			ThreadPoolManager.getInstance().runOnWorld(() -> ai.apply(decision));
		}
		catch (RuntimeException | Error e)
		{
			_log.warn("NPC decision was not applied: " + ai._actor, e);
		}
	}
}
