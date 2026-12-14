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
package com.l2jfree.gameserver.geodata;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * One cursor for a geodata cell. A multilevel block remembers where each of its 64 cells starts, so a read jumps
 * there instead of walking every earlier cell. Flat and complex blocks already have a fixed stride; they use the
 * same cursor and no extra table. The file stays mapped. The cursor does not copy heights onto the heap.
 */
final class GeoCell
{
	static final byte FLAT = 0;
	static final byte COMPLEX = 1;
	static final byte MULTILEVEL = 2;
	
	/**
	 * Block starts, and the multilevel cell table: the numbers of the multilevel blocks in ascending order, and 64 cell
	 * offsets for each of them in the same order. Absent when the file is a flat region of the fixed 3-byte block.
	 */
	static final class Index
	{
		final int[] blocks;
		final int[] multi;
		final short[] offsets;
		final int maxLayers;
		final int consumed;
		
		private Index(int[] blocks, int[] multi, short[] offsets, int maxLayers, int consumed)
		{
			this.blocks = blocks;
			this.multi = multi;
			this.offsets = offsets;
			this.maxLayers = maxLayers;
			this.consumed = consumed;
		}
		
		int tableBytes()
		{
			int bytes = 0;
			if (multi != null)
				bytes += multi.length * 4;
			if (offsets != null)
				bytes += offsets.length * 2;
			return bytes;
		}
		
		int blockIndexBytes()
		{
			return blocks == null ? 0 : blocks.length * 4;
		}
	}
	
	/** One cell, after the cursor has chosen its layer. */
	static final class Read
	{
		final byte type;
		final short height;
		final short lower;
		final short upper;
		final short nswe;
		final int fileIndex;
		final boolean broken;
		final int layers;
		
		private Read(byte type, short height, short lower, short upper, short nswe, int fileIndex, boolean broken, int layers)
		{
			this.type = type;
			this.height = height;
			this.lower = lower;
			this.upper = upper;
			this.nswe = nswe;
			this.fileIndex = fileIndex;
			this.broken = broken;
			this.layers = layers;
		}
		
		private static Read of(byte type, short height, short nswe, int fileIndex)
		{
			return new Read(type, height, height, height, nswe, fileIndex, false, 1);
		}
		
		private static Read broken(byte type, int layers)
		{
			return new Read(type, (short)0, (short)0, (short)0, (short)0, -1, true, layers);
		}
	}
	
	private GeoCell()
	{
	}
	
	/**
	 * Walks a full region once. The block index and the multilevel cell offsets come from that single walk.
	 * A region of 196608 bytes or less is only flat 3-byte blocks, so it has no table.
	 */
	static Index scan(ByteBuffer geo, int size)
	{
		if (size <= 196608)
			return new Index(null, null, null, 0, 0);
		
		int[] blocks = new int[65536];
		int[] multi = new int[16];
		int multiCount = 0;
		short[] offsets = new short[64];
		int used = 0;
		int index = 0;
		int maxLayers = 0;
		int block = 0;
		try
		{
			for (; block < 65536; block++)
			{
				blocks[block] = index;
				byte type = geo.get(index++);
				switch (type)
				{
					case FLAT:
						index += 2;
						break;
					case COMPLEX:
						index += 128;
						break;
					case MULTILEVEL:
						if (multiCount == multi.length)
							multi = Arrays.copyOf(multi, multi.length * 2);
						multi[multiCount++] = block;
						if (used + 64 > offsets.length)
							offsets = Arrays.copyOf(offsets, offsets.length * 2);
						int base = index;
						for (int cell = 0; cell < 64; cell++)
						{
							offsets[used + cell] = (short)(index - base);
							byte layers = geo.get(index);
							index += (layers << 1) + 1;
							if (layers > maxLayers)
								maxLayers = layers;
						}
						used += 64;
						break;
					default:
						break;
				}
			}
		}
		catch (RuntimeException e)
		{
			// the file is shorter than its blocks say; the loader logs which block
			throw new IllegalStateException("Broken geodata at block " + block, e);
		}
		return new Index(blocks, Arrays.copyOf(multi, multiCount), Arrays.copyOf(offsets, used), maxLayers, index);
	}
	
	/** The old reader cast the masked value back to short before halving, so a negative height keeps its sign. */
	private static short height(short raw)
	{
		short masked = (short)(raw & 0x0fff0);
		return (short)(masked >> 1);
	}
	
	static int blockNumber(int geox, int geoy)
	{
		return ((geox >> 3) % 256 << 8) + (geoy >> 3) % 256;
	}
	
	/** Nearest layer to {@code z}. A broken layer count is reported, not repaired. */
	static Read nearest(ByteBuffer geo, int blockIndex, int cellX, int cellY, int[] multi, short[] offsets, int blockNumber, int z)
	{
		byte type = geo.get(blockIndex);
		int cell = (cellX << 3) + cellY;
		switch (type)
		{
			case FLAT:
				return Read.of(FLAT, geo.getShort(blockIndex + 1), (short)15, blockIndex + 1);
			case COMPLEX:
			{
				int at = blockIndex + 1 + (cell << 1);
				short raw = geo.getShort(at);
				return Read.of(COMPLEX, height(raw), (short)(raw & 0x0F), at);
			}
			case MULTILEVEL:
				return nearestLayer(geo, blockIndex, origin(geo, blockIndex, cell, multi, offsets, blockNumber), z);
			default:
				return Read.broken(type, 0);
		}
	}
	
	/** The layer above {@code z}, or the lowest layer when {@code z} is above all of them. */
	static Read upper(ByteBuffer geo, int blockIndex, int cellX, int cellY, int[] multi, short[] offsets, int blockNumber, int z)
	{
		byte type = geo.get(blockIndex);
		int cell = (cellX << 3) + cellY;
		switch (type)
		{
			case FLAT:
				return Read.of(FLAT, geo.getShort(blockIndex + 1), (short)15, blockIndex + 1);
			case COMPLEX:
				return nearest(geo, blockIndex, cellX, cellY, multi, offsets, blockNumber, z);
			case MULTILEVEL:
				return upperLayer(geo, origin(geo, blockIndex, cell, multi, offsets, blockNumber), z);
			default:
				return Read.broken(type, 0);
		}
	}
	
	/**
	 * Layers around {@code z} for a line of sight. The highest-layer flag of the old reader was never set, so the
	 * two tails of that reader were the same check. This reports the heights and the passage; the caller applies them.
	 */
	static Read sight(ByteBuffer geo, int blockIndex, int cellX, int cellY, int[] multi, short[] offsets, int blockNumber, int z)
	{
		byte type = geo.get(blockIndex);
		int cell = (cellX << 3) + cellY;
		switch (type)
		{
			case FLAT:
				return Read.of(FLAT, geo.getShort(blockIndex + 1), (short)15, blockIndex + 1);
			case COMPLEX:
				return nearest(geo, blockIndex, cellX, cellY, multi, offsets, blockNumber, z);
			case MULTILEVEL:
				return sightLayer(geo, blockIndex, origin(geo, blockIndex, cell, multi, offsets, blockNumber), z);
			default:
				return Read.broken(type, 0);
		}
	}
	
	private static int origin(ByteBuffer geo, int blockIndex, int cell, int[] multi, short[] offsets, int blockNumber)
	{
		if (multi != null && offsets != null && blockNumber >= 0)
		{
			int ordinal = Arrays.binarySearch(multi, blockNumber);
			if (ordinal >= 0)
				// signed: a corrupt cell before this one can move the walk backwards, as it did in the old walk
				return blockIndex + 1 + offsets[(ordinal << 6) + cell];
		}
		int index = blockIndex + 1;
		while (cell > 0)
		{
			byte layers = geo.get(index);
			index += (layers << 1) + 1;
			cell--;
		}
		return index;
	}
	
	private static Read nearestLayer(ByteBuffer geo, int blockIndex, int at, int z)
	{
		byte layers = geo.get(at);
		if (layers <= 0 || layers > 125)
			return Read.broken(MULTILEVEL, layers);
		int index = at + 1;
		// The old reader left the key on the block's type byte until a layer won. Overflow can make every layer lose.
		short chosen = Short.MIN_VALUE;
		short nswe = 0;
		int fileIndex = blockIndex;
		byte left = layers;
		while (left > 0)
		{
			short raw = geo.getShort(index);
			short height = height(raw);
			if ((z - chosen) * (z - chosen) > (z - height) * (z - height))
			{
				chosen = height;
				nswe = (short)(raw & 0x0F);
				fileIndex = index;
			}
			left--;
			index += 2;
		}
		return new Read(MULTILEVEL, chosen, chosen, chosen, nswe, fileIndex, false, layers);
	}
	
	private static Read upperLayer(ByteBuffer geo, int at, int z)
	{
		byte layers = geo.get(at);
		if (layers <= 0 || layers > 125)
			return Read.broken(MULTILEVEL, layers);
		int index = at + 1;
		short chosen = Short.MAX_VALUE;
		byte left = layers;
		while (left > 0)
		{
			short raw = geo.getShort(index);
			short height = height(raw);
			if (height < z)
				return new Read(MULTILEVEL, chosen, chosen, chosen, (short)0, index, false, layers);
			chosen = height;
			left--;
			index += 2;
		}
		return new Read(MULTILEVEL, chosen, chosen, chosen, (short)0, at + 1, false, layers);
	}
	
	private static Read sightLayer(ByteBuffer geo, int blockIndex, int at, int z)
	{
		byte layers = geo.get(at);
		if (layers <= 0 || layers > 125)
			return Read.broken(MULTILEVEL, layers);
		int index = at + 1;
		short upper = Short.MAX_VALUE;
		short lower = Short.MIN_VALUE;
		short nswe = 0;
		// Until a layer sits under z, the old reader left the key on the type byte and the passage at none.
		int fileIndex = blockIndex;
		byte left = layers;
		while (left > 0)
		{
			short raw = geo.getShort(index);
			short height = height(raw);
			if (z > height)
			{
				lower = height;
				nswe = (short)(raw & 0x0F);
				fileIndex = index;
				break;
			}
			upper = height;
			left--;
			index += 2;
		}
		return new Read(MULTILEVEL, lower, lower, upper, nswe, fileIndex, false, layers);
	}
}
