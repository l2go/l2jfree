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
package com.l2jfree.gameserver.testing;

import java.util.Random;

import com.l2jfree.gameserver.WorldRandom;

/** Dice with a seed: the same seed throws the same numbers in the same order. */
public final class SeededRandom implements WorldRandom
{
	private final Random _random;
	
	public SeededRandom(long seed)
	{
		_random = new Random(seed);
	}
	
	@Override
	public double nextDouble()
	{
		return _random.nextDouble();
	}
	
	@Override
	public double nextDouble(double bound)
	{
		return _random.nextDouble() * bound;
	}
	
	@Override
	public int nextInt(int n)
	{
		return _random.nextInt(n);
	}
	
	@Override
	public long nextLong(long n)
	{
		return _random.nextLong(n);
	}
	
	@Override
	public double nextGaussian()
	{
		return _random.nextGaussian();
	}
	
	@Override
	public boolean nextBoolean()
	{
		return _random.nextBoolean();
	}
	
	@Override
	public byte[] nextBytes(byte[] array)
	{
		_random.nextBytes(array);
		return array;
	}
}
