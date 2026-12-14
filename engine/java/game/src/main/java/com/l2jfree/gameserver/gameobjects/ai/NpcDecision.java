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

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * What an NPC decided during a think: the steps it asked for, in order, and nothing more. The thread that prepared it
 * did not write a coordinate, hurt anybody or send a packet. The world thread applies it, or drops it when it is out
 * of date.
 *
 * @param generation the think this decision came from; only the latest think of an AI is applied
 */
record NpcDecision(List<Step> steps, int generation)
{
	enum Kind
	{
		MOVE_TO,
		MOVE_TO_PAWN,
		ATTACK,
		CAST,
		/** The target the actor looks at: a think that sets it for a moment writes it here, and takes it back here. */
		SET_TARGET,
		/** Anything else a think does to the world: a teleport, a spawn. */
		ACTION
	}
	
	/**
	 * One thing the actor is asked to do. {@code target} is what it looks at when it is applied, if anything. The action
	 * of a cast is what must hold when that cast is made, and runs only if it is made.
	 */
	record Step(Kind kind, L2Object target, L2Skill skill, int x, int y, int z, int offset, Runnable action)
	{
		boolean isMove()
		{
			return kind == Kind.MOVE_TO || kind == Kind.MOVE_TO_PAWN;
		}
	}
	
	boolean isEmpty()
	{
		return steps.isEmpty();
	}
}
