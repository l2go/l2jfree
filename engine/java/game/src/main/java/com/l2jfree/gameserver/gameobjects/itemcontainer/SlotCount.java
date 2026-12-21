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
package com.l2jfree.gameserver.gameobjects.itemcontainer;

/**
 * Counts the inventory slots a request needs. Item counts are 64-bit and come from the client, while capacity checks
 * add the slots to a container size in 32 bits, so a plain sum can wrap and pass the check.
 */
public final class SlotCount
{
	/** Far above any container limit, and small enough that adding a container size to it cannot overflow. */
	public static final int TOO_MANY = 1_000_000;
	
	private SlotCount()
	{
	}
	
	/** `slots` plus `count` more, capped at {@link #TOO_MANY}. */
	public static int add(int slots, long count)
	{
		return (int)Math.min(TOO_MANY, slots + Math.min(count, TOO_MANY));
	}
}
