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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.model.skills.L2Skill;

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
	
	/** The decision of the think this thread is preparing, and whose it is. Absent when the thread is not preparing one. */
	private static final ThreadLocal<Draft> DRAFT = new ThreadLocal<>();
	
	private static final class Holder
	{
		private static final ExecutorService EXECUTOR = Executors
				.newSingleThreadExecutor(Thread.ofPlatform().daemon(true).name(THREAD_NAME).factory());
	}
	
	private static final class Draft
	{
		private final AbstractAI _owner;
		private final List<NpcDecision.Step> _steps = new ArrayList<>();
		/** What the think sees as the actor's target, once it has set one. */
		private L2Object _target;
		private boolean _targetSet;
		
		private Draft(AbstractAI owner)
		{
			_owner = owner;
		}
		
		/**
		 * A move to a point that follows a move replaces it: only where the actor ends up is worth sending. A move toward
		 * a pawn can still be refused when it is applied, and then the move before it must stand.
		 */
		private void add(NpcDecision.Step step)
		{
			int last = _steps.size() - 1;
			if (step.kind() == NpcDecision.Kind.MOVE_TO && last >= 0 && _steps.get(last).isMove())
				_steps.set(last, step);
			else
				_steps.add(step);
		}
		
		private NpcDecision toDecision(int generation)
		{
			return new NpcDecision(List.copyOf(_steps), generation);
		}
	}
	
	private NpcMind()
	{
	}
	
	/**
	 * True while this thread prepares the think of this very AI: its move is written to the draft and goes nowhere else.
	 * Another AI that a think reaches on the way, by a faction call or a quest, is not the owner of the draft and writes
	 * nothing to it.
	 */
	static boolean isPlanning(AbstractAI ai)
	{
		final Draft draft = DRAFT.get();
		return draft != null && draft._owner == ai;
	}
	
	static void planMoveTo(int x, int y, int z)
	{
		DRAFT.get().add(new NpcDecision.Step(NpcDecision.Kind.MOVE_TO, null, null, x, y, z, 0, null));
	}
	
	static void planMoveToPawn(L2Object pawn, int offset)
	{
		DRAFT.get().add(new NpcDecision.Step(NpcDecision.Kind.MOVE_TO_PAWN, pawn, null,
				pawn == null ? 0 : pawn.getX(), pawn == null ? 0 : pawn.getY(), pawn == null ? 0 : pawn.getZ(), offset, null));
	}
	
	static void planAttack(L2Creature victim)
	{
		DRAFT.get().add(new NpcDecision.Step(NpcDecision.Kind.ATTACK, victim, null, 0, 0, 0, 0, null));
	}
	
	/** @param target what the actor targets as it is asked to cast; the skill takes its target from the actor */
	static void planCast(L2Skill skill, L2Object target, Runnable onCast)
	{
		DRAFT.get().add(new NpcDecision.Step(NpcDecision.Kind.CAST, target, skill, 0, 0, 0, 0, onCast));
	}
	
	/** The think sets the target of its actor: it sees the new target at once, the actor gets it when the world applies. */
	static void planTarget(L2Object target)
	{
		final Draft draft = DRAFT.get();
		draft._target = target;
		draft._targetSet = true;
		draft.add(new NpcDecision.Step(NpcDecision.Kind.SET_TARGET, target, null, 0, 0, 0, 0, null));
	}
	
	/** @param actual what the actor looks at now; the think sees its own change instead, if it made one */
	static L2Object plannedTarget(L2Object actual)
	{
		final Draft draft = DRAFT.get();
		return draft._targetSet ? draft._target : actual;
	}
	
	static void planAction(Runnable action)
	{
		DRAFT.get().add(new NpcDecision.Step(NpcDecision.Kind.ACTION, null, null, 0, 0, 0, 0, action));
	}
	
	/** Queues one think. It returns at once; the caller may be the world thread. */
	static void submit(AbstractAI ai)
	{
		// The number is taken here, in the order the events came, not in the order the thoughts finish.
		final int generation = ai.nextDecisionGeneration();
		final long queued = System.nanoTime();
		Holder.EXECUTOR.execute(() -> plan(ai, generation, queued));
	}
	
	private static void plan(AbstractAI ai, int generation, long queued)
	{
		com.l2jfree.gameserver.util.WorldTimings.note("queue-wait", System.nanoTime() - queued);
		// a think that a later one has already replaced would only repeat its side effects and lose its decision
		if (!ai.isCurrentGeneration(generation))
		{
			com.l2jfree.gameserver.util.WorldTimings.event("think.stale");
			return;
		}
		
		final Draft draft = new Draft(ai);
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
		if (decision.isEmpty())
			return;
		
		try
		{
			ThreadPoolManager.getInstance().runOnWorld(() -> {
				com.l2jfree.gameserver.util.WorldTimings.note("submit-to-apply", System.nanoTime() - queued);
				ai.apply(decision);
			});
		}
		catch (RuntimeException | Error e)
		{
			_log.warn("NPC decision was not applied: " + ai._actor, e);
		}
	}
}
