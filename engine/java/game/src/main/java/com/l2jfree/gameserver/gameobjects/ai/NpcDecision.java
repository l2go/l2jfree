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

import java.util.List;

import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * What an NPC decided during a think: the steps it asked for, in order, and nothing more. The think did not write a
 * coordinate, hurt anybody or send a packet. The world applies the steps right after the think, and drops what is left
 * when the actor is gone or its intention is no longer the one the think began with.
 *
 * @param epoch the intention epoch of the AI when the think began
 */
record NpcDecision(List<Step> steps, int epoch)
{
	/** One thing the actor is asked to do. */
	sealed interface Step permits MoveTo, MoveToPawn, Attack, Cast, SetTarget, Action
	{
	}
	
	record MoveTo(int x, int y, int z) implements Step
	{
	}
	
	/** A move toward a pawn can be refused when it is applied. */
	record MoveToPawn(L2Object pawn, int offset) implements Step
	{
	}
	
	record Attack(L2Creature victim) implements Step
	{
	}
	
	/** The target the actor has as the cast is made; {@code onCast} is what must hold then, and runs only if it is made. */
	record Cast(L2Object target, L2Skill skill, Runnable onCast) implements Step
	{
	}
	
	/** The target the actor looks at: a think that sets it for a moment writes it here, and takes it back here. */
	record SetTarget(L2Object target) implements Step
	{
	}
	
	/** Anything else a think does to the world: a teleport, a spawn. */
	record Action(Runnable action) implements Step
	{
	}
	
	boolean isEmpty()
	{
		return steps.isEmpty();
	}
}
