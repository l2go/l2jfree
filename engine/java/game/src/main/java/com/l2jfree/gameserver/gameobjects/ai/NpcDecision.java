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

import com.l2jfree.gameserver.gameobjects.L2Object;

/**
 * What an NPC decided during a think: a value, nothing more. The thread that prepared it did not write a coordinate
 * and did not send a packet. The world thread applies it, or drops it when it is out of date.
 *
 * @param generation the think this decision came from; only the latest think of an AI is applied
 */
record NpcDecision(Intent intent, L2Object target, int x, int y, int z, int offset, int generation)
{
	enum Intent
	{
		NONE,
		MOVE_TO,
		MOVE_TO_PAWN
	}
}
