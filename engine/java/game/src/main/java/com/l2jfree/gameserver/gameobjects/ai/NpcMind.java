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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.WorldScheduler;
import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * The think of an NPC, on the world thread. The think does not touch the world: it records what the actor is asked to do
 * (a draft) and the world applies the draft in the same task, step by step. Before each step the actor must still be
 * alive and in the world and its intention must be the one the think began with; otherwise the rest of the draft is
 * dropped.
 * <p>
 * Only one think or application runs at a time. A think that another one asks for meanwhile, of the same NPC or of
 * another (a faction call, a quest), is not nested: it is queued as the next task of the world, and many requests of one
 * NPC make one think.
 */
final class NpcMind
{
	private static final Logger _log = LoggerFactory.getLogger(NpcMind.class);
	
	/** What the think needs from the world thread. A test replaces it with a queue it drains by hand. */
	interface World
	{
		boolean onWorldThread();
		
		/** Runs {@code task} as a task of its own, after the one that is running. */
		void later(Runnable task);
	}
	
	private static final class RealWorld implements World
	{
		private final WorldScheduler _scheduler = ThreadPoolManager.getInstance();
		
		@Override
		public boolean onWorldThread()
		{
			return _scheduler.isWorldThread();
		}
		
		@Override
		public void later(Runnable task)
		{
			_scheduler.execute(task);
		}
	}
	
	/** The state of the think that runs now. It is written on the world thread only. */
	private static final class State
	{
		private World _world = new RealWorld();
		private Draft _draft;
		private boolean _busy;
	}
	
	private static final State STATE = new State();
	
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
			if (step instanceof NpcDecision.MoveTo && last >= 0 && isMove(_steps.get(last)))
				_steps.set(last, step);
			else
				_steps.add(step);
		}
		
		private static boolean isMove(NpcDecision.Step step)
		{
			return step instanceof NpcDecision.MoveTo || step instanceof NpcDecision.MoveToPawn;
		}
	}
	
	private NpcMind()
	{
	}
	
	/** For a test: the world the thinks run in. Returns the one that was in place. */
	static World useWorld(World world)
	{
		final World before = STATE._world;
		STATE._world = world;
		return before;
	}
	
	/** Runs {@code task} as a task of the world of its own. */
	static void later(Runnable task)
	{
		STATE._world.later(task);
	}
	
	/**
	 * True while this AI is preparing its think: its moves, attacks and casts are written to the draft and go nowhere
	 * else. Another AI that a think reaches on the way is not the owner of the draft and writes nothing to it.
	 */
	static boolean isPlanning(AbstractAI ai)
	{
		final Draft draft = STATE._draft;
		return draft != null && draft._owner == ai;
	}
	
	static void planMoveTo(int x, int y, int z)
	{
		STATE._draft.add(new NpcDecision.MoveTo(x, y, z));
	}
	
	static void planMoveToPawn(L2Object pawn, int offset)
	{
		STATE._draft.add(new NpcDecision.MoveToPawn(pawn, offset));
	}
	
	static void planAttack(L2Creature victim)
	{
		STATE._draft.add(new NpcDecision.Attack(victim));
	}
	
	/** @param target what the actor targets as it is asked to cast; the skill takes its target from the actor */
	static void planCast(L2Skill skill, L2Object target, Runnable onCast)
	{
		STATE._draft.add(new NpcDecision.Cast(target, skill, onCast));
	}
	
	/** The think sets the target of its actor: it sees the new target at once, the actor gets it when the draft is applied. */
	static void planTarget(L2Object target)
	{
		final Draft draft = STATE._draft;
		draft._target = target;
		draft._targetSet = true;
		draft.add(new NpcDecision.SetTarget(target));
	}
	
	/** @param actual what the actor looks at now; the think sees its own change instead, if it made one */
	static L2Object plannedTarget(L2Object actual)
	{
		final Draft draft = STATE._draft;
		return draft._targetSet ? draft._target : actual;
	}
	
	static void planAction(Runnable action)
	{
		STATE._draft.add(new NpcDecision.Action(action));
	}
	
	/**
	 * Asks for one think of {@code ai}. It runs now if no think or application is running; otherwise it is the next task
	 * of the world.
	 */
	static void request(AbstractAI ai)
	{
		if (STATE._busy || !STATE._world.onWorldThread())
		{
			ai.queueThink();
			return;
		}
		run(ai);
	}
	
	private static void run(AbstractAI ai)
	{
		ai.thinkBegins();
		STATE._busy = true;
		try
		{
			final Draft draft = new Draft(ai);
			final int epoch = ai.intentionEpoch();
			STATE._draft = draft;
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
				STATE._draft = null;
			}
			
			final NpcDecision decision = new NpcDecision(List.copyOf(draft._steps), epoch);
			if (decision.isEmpty())
				return;
			
			try
			{
				ai.apply(decision);
			}
			catch (RuntimeException | Error e)
			{
				_log.warn("NPC decision was not applied: " + ai._actor, e);
			}
		}
		finally
		{
			STATE._busy = false;
		}
	}
}
