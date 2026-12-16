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

/**
 * The dice of the world, with the calls of {@code Rnd}. The world throws them here, so a test can bring dice with a seed
 * and get the same fight twice. A few draws are the primitives; the others are made of them.
 */
public interface WorldRandom
{
	/** A number from 0.0 to 1.0. */
	double nextDouble();
	
	/** A number from 0.0 to {@code bound}. */
	double nextDouble(double bound);
	
	/** A number from 0 to n-1. */
	int nextInt(int n);
	
	/** A number from 0 to n-1. */
	long nextLong(long n);
	
	double nextGaussian();
	
	boolean nextBoolean();
	
	/** Fills {@code array} with random bytes and returns it. */
	byte[] nextBytes(byte[] array);
	
	/** A number from 0 to n-1. */
	default int get(int n)
	{
		return nextInt(n);
	}
	
	/** A number from min to max, both included. */
	default int get(int min, int max)
	{
		if (min < max)
			return min + nextInt(max - min + 1);
		return max + nextInt(min - max + 1);
	}
	
	/** A number from 0 to n-1. */
	default long get(long n)
	{
		return nextLong(n);
	}
	
	/** A number from min to max, both included. */
	default long get(long min, long max)
	{
		if (min < max)
			return min + nextLong(max - min + 1);
		return max + nextLong(min - max + 1);
	}
	
	default boolean calcChance(int chance, int maxChance)
	{
		return chance > nextInt(maxChance);
	}
	
	default boolean calcChance(double chance, int maxChance)
	{
		return chance > nextDouble(maxChance);
	}
	
	default boolean calcChance(double chance)
	{
		return chance > nextDouble();
	}
	
	/** The dice the world runs on. */
	static WorldRandom current()
	{
		return WorldServices.random();
	}
}
