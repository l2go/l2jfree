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

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.l2jfree.gameserver.geodata.pathfinding.Node;
import com.l2jfree.gameserver.geodata.pathfinding.cellnodes.CellNode;
import com.l2jfree.gameserver.model.Location;
import com.l2jfree.gameserver.model.world.L2World;

/**
 * The cell cursor must answer exactly what the old byte walk answered. The walk lives here as {@link Oracle} and the
 * engine never calls it. The regions are synthetic: they are written into a temporary directory and are not world data.
 */
class GeoCellTableTest
{
	/** Region 20_18 starts at this geo cell; world (0, 0) is its first cell. */
	private static final int GEO_X0 = (20 - 10) << 11;
	private static final int GEO_Y0 = (18 - 10) << 11;
	/** Region 21_18 starts here; its world x is 32768. */
	private static final int GEO_X1 = (21 - 10) << 11;

	private static final short REGION_20_18 = (20 << 5) + 18;
	private static final short REGION_21_18 = (21 << 5) + 18;

	private static final byte NSWE_NONE = 0;
	private static final byte EAST = 1;
	private static final byte SOUTH = 4;
	private static final byte NSWE_ALL = 15;

	private static final int[] ZS = { -40000, -500, 0, 50, 104, 150, 200, 250, 296, 400, 504, 1000, 5000, 40000 };

	@TempDir
	static Path dir;

	private static GeoEngine engine;
	private static Oracle oracle;
	private static byte[] file20;

	@BeforeAll
	static void load() throws IOException
	{
		file20 = region20_18();
		engine = new GeoEngine(write(dir.resolve("full"), file20, flat(888)));

		oracle = new Oracle();
		oracle.load(REGION_20_18, ByteBuffer.wrap(file20).order(ByteOrder.LITTLE_ENDIAN), file20.length);
		byte[] small = flat(888);
		oracle.load(REGION_21_18, ByteBuffer.wrap(small).order(ByteOrder.LITTLE_ENDIAN), small.length);
	}

	@Test
	void everyCellOfEveryBlockMatchesTheOldWalk()
	{
		// flat, complex, multilevel with a broken cell, the door block and the unknown block that ends the file
		int[][] blocks = { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 3, 0 }, { 255, 255 } };
		for (int[] block : blocks)
			for (int cell = 0; cell < 64; cell++)
			{
				int gx = GEO_X0 + block[0] * 8 + (cell >> 3);
				int gy = GEO_Y0 + block[1] * 8 + (cell & 7);
				assertSameAsOracle(gx, gy);
			}
	}

	@Test
	void theRegionWithoutAnIndexAnswersOnItsFirstBlock()
	{
		for (int cell = 0; cell < 64; cell++)
			assertSameAsOracle(GEO_X1 + (cell >> 3), GEO_Y0 + (cell & 7));

		assertThat(engine.getHeight(worldX(GEO_X1), worldY(GEO_Y0), 5000)).isEqualTo((short)888);
	}

	@Test
	void theNearestLayerIsChosenOnTwoLayers()
	{
		int x = worldX(GEO_X0 + 16);
		int y = worldY(GEO_Y0);

		assertThat(engine.getHeight(x, y, 250)).isEqualTo((short)296);
		assertThat(engine.getHeight(x, y, 150)).isEqualTo((short)104);
		assertThat(engine.getNSWE(x, y, 150, 0)).isEqualTo((short)EAST);
		assertThat(engine.getNSWE(x, y, 250, 0)).isEqualTo((short)NSWE_ALL);
	}

	@Test
	void theUpperLayerIsTheOneAboveZ()
	{
		int x = worldX(GEO_X0 + 16);
		int y = worldY(GEO_Y0);

		assertThat(engine.upperHeight(x, y, 250)).isEqualTo((short)296);
		assertThat(engine.upperHeight(x, y, 50)).isEqualTo((short)104);
		assertThat(engine.upperHeight(x, y, 5000)).isEqualTo(Short.MAX_VALUE);
	}

	@Test
	void aNegativeHeightKeepsItsSign()
	{
		// complex block, cell 2: the old reader cast the masked value to short before halving it
		int x = worldX(GEO_X0 + 8);
		int y = worldY(GEO_Y0 + 2);

		assertThat(engine.getHeight(x, y, 0)).isEqualTo((short)-64);
		assertThat(oracle.height(GEO_X0 + 8, GEO_Y0 + 2, 0)).isEqualTo((short)-64);
	}

	@Test
	void aBrokenLayerCountAnswersWithTheCallersValues()
	{
		// multilevel block, cell 1 has a layer count of zero
		int x = worldX(GEO_X0 + 16);
		int y = worldY(GEO_Y0 + 1);

		assertThat(engine.getHeight(x, y, 250)).isEqualTo((short)250);
		assertThat(engine.getNSWE(x, y, 250, 0)).isEqualTo((short)NSWE_ALL);
		assertThat(engine.getSpawnHeight(x, y, 77, 200, 0)).isEqualTo((short)77);
	}

	@Test
	void theSpawnWindowIsStrict()
	{
		// flat height 1000 with zmin = zmax = 0: 1000 > 0 + 1000 is false
		assertThat(engine.getSpawnHeight(worldX(GEO_X0), worldY(GEO_Y0), 0, 0, 0)).isEqualTo((short)1000);
		assertThat(engine.getSpawnHeight(worldX(GEO_X0), worldY(GEO_Y0), -1, -1, 0)).isEqualTo((short)-1);
	}

	@Test
	void oneFlatCellEastKeepsTheHeight()
	{
		Location target = engine.moveCheck(0, 0, 1000, 16, 0, 1000, 0);

		assertThat(target.getX()).isEqualTo(16);
		assertThat(target.getY()).isEqualTo(0);
		assertThat(target.getZ()).isEqualTo(1000);
		assertSameMove(0, 0, 1000, 16, 0, 1000);
	}

	@Test
	void aClosedComplexCellStopsTheWalkOnTheCellBefore()
	{
		// world x 128 is the complex cell with NSWE 0; 96 is two flat cells before it
		Location stop = engine.moveCheck(96, 0, 1000, 160, 0, 1000, 0);

		assertThat(stop.getX()).isEqualTo(96);
		assertThat(stop.getY()).isEqualTo(0);
		assertSameMove(96, 0, 1000, 160, 0, 1000);
	}

	@Test
	void theShortSightChecksSkipTheLineWalk()
	{
		// nine cells is distance2 81 < 82, so this is the early exit and nLOS is never asked
		assertThat(engine.canSeeTarget(0, 128, 1500, 144, 128, 1500, 0)).isTrue();
		assertThat(engine.canSeeTarget(0, 128, 1500, 16, 128, 1500, 0)).isTrue();
		// ten cells walk the line; at the height of the ground the flat branch lets the sight through
		assertThat(engine.canSeeTarget(0, 128, 1000, 160, 128, 1000, 0)).isTrue();
		// well above the ground the flat branch refuses
		assertThat(engine.canSeeTarget(0, 128, 1500, 160, 128, 1500, 0)).isFalse();
		assertSameSight(0, 128, 1000, 160, 128, 1000);
		assertSameSight(0, 128, 1500, 160, 128, 1500);
	}

	@Test
	void sightAndMovementOverAllLayersMatchTheOldWalk()
	{
		int[] xs = { 0, 50, 130, 200, 300, 400 };
		int[] ys = { 0, 30, 70 };
		int[] zs = { 200, 300, 504, 1000 };
		for (int sx : xs)
			for (int sy : ys)
				for (int tx : xs)
					for (int ty : ys)
						for (int z : zs)
							for (int dz : new int[] { 0, -80 })
							{
								assertSameSight(sx, sy, z, tx, ty, z + dz);
								assertSameMove(sx, sy, z, tx, ty, z + dz);
							}
	}

	@Test
	void aClosedDoorStopsAtItsCellOnly()
	{
		int doorX = worldX(GEO_X0 + 24);
		int doorY = worldY(GEO_Y0);
		int nextX = worldX(GEO_X0 + 24);
		int nextY = worldY(GEO_Y0 + 1);

		assertThat(engine.getNSWE(doorX, doorY, 400, 0)).isEqualTo((short)SOUTH);

		engine.coverNswe(0, doorX, doorY, 400, NSWE_NONE);
		try
		{
			assertThat(engine.getNSWE(doorX, doorY, 400, 0)).isEqualTo((short)NSWE_NONE);
			assertThat(engine.getNSWE(nextX, nextY, 200, 0)).isEqualTo((short)NSWE_ALL);
			// the key is per instance
			assertThat(engine.getNSWE(doorX, doorY, 400, 1)).isEqualTo((short)SOUTH);
		}
		finally
		{
			engine.clearCover(0);
		}
		assertThat(engine.getNSWE(doorX, doorY, 400, 0)).isEqualTo((short)SOUTH);
	}

	@Test
	void theDoorKeyReachesTheNeighbours()
	{
		// complex block, cell 1 is open on all sides in the file; its parent stands one cell to the north
		int gx = GEO_X0 + 8;
		int gy = GEO_Y0 + 1;

		assertThat(neighboursWithParent(gx, gy)).isNotNull();

		engine.coverNswe(0, worldX(gx), worldY(gy), 504, NSWE_NONE);
		try
		{
			assertThat(neighboursWithParent(gx, gy)).isNull();
		}
		finally
		{
			engine.clearCover(0);
		}
		assertThat(neighboursWithParent(gx, gy)).isNotNull();
	}

	@Test
	void aClosedComplexCellWithAParentGivesNoNodes()
	{
		// complex block, cell 0 has NSWE 0 in the file
		assertThat(neighboursWithParent(GEO_X0 + 8, GEO_Y0)).isNull();
	}

	@Test
	void aClosedComplexCellWithoutAParentHasNoNeighboursButSetsItsHeight()
	{
		Node node = new CellNode(GEO_X0 + 8, GEO_Y0, (short)0, 0);

		Node[] neighbours = engine.getNeighbors(node, 0);

		assertThat(neighbours).isEmpty();
		assertThat(node.getZ()).isEqualTo((short)504);
	}

	@Test
	void aFlatCellWithoutAParentHasFourNeighboursAtItsHeight()
	{
		Node node = new CellNode(GEO_X0, GEO_Y0, (short)7, 0);

		Node[] neighbours = engine.getNeighbors(node, 0);

		assertThat(neighbours).hasSize(4);
		assertThat(neighbours).allSatisfy(neighbour -> assertThat(neighbour.getZ()).isEqualTo((short)1000));
		assertThat(node.getZ()).isEqualTo((short)1000);
	}

	@Test
	void aBrokenMultilevelCellGivesNoNodes()
	{
		Node node = new CellNode(GEO_X0 + 16, GEO_Y0 + 1, (short)250, 0);

		assertThat(engine.getNeighbors(node, 0)).isNull();
	}

	@Test
	void theTablesStayWithinTheFilePlusTheBlockIndex()
	{
		// a number for this synthetic region, not for the world
		int cellTable = engine.cellTableBytes(0, 0);
		int blockIndex = engine.blockIndexBytes(0, 0);

		assertThat(blockIndex).isEqualTo(65536 * 4);
		// the numbers of the two multilevel blocks, and 64 offsets for each of them
		assertThat(cellTable).isEqualTo(2 * 4 + 2 * 64 * 2);
		assertThat(cellTable).isLessThanOrEqualTo(file20.length + blockIndex);

		assertThat(engine.cellTableBytes(32768, 0)).isZero();
		assertThat(engine.blockIndexBytes(32768, 0)).isZero();
	}

	@Test
	void theTableAndTheWalkFromTheFirstCellAgree()
	{
		ByteBuffer buffer = ByteBuffer.wrap(file20).order(ByteOrder.LITTLE_ENDIAN);
		GeoCell.Index index = GeoCell.scan(buffer, file20.length);
		
		for (int block : new int[] { 512, 768 })
			for (int cell = 0; cell < 64; cell++)
				for (int z : ZS)
				{
					GeoCell.Read table = GeoCell.nearest(buffer, index.blocks[block], cell >> 3, cell & 7, index.multi,
							index.offsets, block, z);
					GeoCell.Read walk = GeoCell.nearest(buffer, index.blocks[block], cell >> 3, cell & 7, null, null, -1, z);
					assertThat(table).as("block " + block + " cell " + cell + " z " + z).usingRecursiveComparison()
							.isEqualTo(walk);
				}
	}
	
	@Test
	void aSmallerFileLoadedOverAnIndexedOneDropsItsTables() throws IOException
	{
		Path reload = dir.resolve("reload");
		GeoEngine own = new GeoEngine(write(reload, file20, flat(888)));
		assertThat(own.cellTableBytes(0, 0)).isPositive();

		// a new file, not a truncated one: the old mapping must stay valid until the engine drops it
		Path replaced = reload.resolve("data/geodata/20_18.l2j");
		Files.delete(replaced);
		Files.write(replaced, flat(333));
		assertThat(own.loadGeodataFile((byte)20, (byte)18)).isTrue();

		assertThat(own.cellTableBytes(0, 0)).isZero();
		assertThat(own.blockIndexBytes(0, 0)).isZero();
		assertThat(own.getHeight(0, 0, 0)).isEqualTo((short)333);
	}

	@Test
	void aReadDuringReloadsNeverMixesTheTablesOfOneFileWithTheBytesOfAnother() throws Exception
	{
		Path reload = dir.resolve("reloads");
		GeoEngine own = new GeoEngine(write(reload, file20, flat(888)));
		short indexed = own.getHeight(worldX(GEO_X0), worldY(GEO_Y0), 0);
		// the same file with another height in its first (flat) block: both files are whole, only the answer differs
		byte[] other = file20.clone();
		other[1] = (byte)(other[1] + 8);
		GeoEngine twin = new GeoEngine(write(dir.resolve("twin"), other, flat(888)));
		short changed = twin.getHeight(worldX(GEO_X0), worldY(GEO_Y0), 0);
		assertThat(changed).isNotEqualTo(indexed);
		Path replaced = reload.resolve("data/geodata/20_18.l2j");
		java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
		java.util.concurrent.atomic.AtomicBoolean done = new java.util.concurrent.atomic.AtomicBoolean();
		Thread reader = new Thread(() -> {
			try
			{
				while (!done.get())
				{
					// a cell of the multilevel block: its offsets exist only in the indexed file
					own.getHeight(worldX(GEO_X0 + 16), worldY(GEO_Y0), 100);
					short first = own.getHeight(worldX(GEO_X0), worldY(GEO_Y0), 0);
					if (first != indexed && first != changed)
						throw new AssertionError("height " + first + " is of neither file");
				}
			}
			catch (Throwable e)
			{
				failure.set(e);
			}
		}, "reloads-reader");
		reader.start();
		try
		{
			for (int i = 0; i < 300 && failure.get() == null; i++)
			{
				Files.delete(replaced);
				Files.write(replaced, i % 2 == 0 ? other : file20);
				assertThat(own.loadGeodataFile((byte)20, (byte)18)).isTrue();
			}
		}
		finally
		{
			done.set(true);
			reader.join(5000);
		}

		assertThat(failure.get()).isNull();
	}

	private static Node[] neighboursWithParent(int gx, int gy)
	{
		Node node = new CellNode(gx, gy, (short)504, 0);
		node.setParent(new CellNode(gx, gy - 1, (short)504, 0));
		return engine.getNeighbors(node, 0);
	}

	private static void assertSameAsOracle(int gx, int gy)
	{
		int x = worldX(gx);
		int y = worldY(gy);
		String where = "geo " + gx + " " + gy;
		for (int z : ZS)
		{
			assertThat(engine.getHeight(x, y, z)).as("height " + where + " z " + z).isEqualTo(oracle.height(gx, gy, z));
			assertThat(engine.upperHeight(x, y, z)).as("upper " + where + " z " + z).isEqualTo(oracle.upper(gx, gy, z));
			assertThat((int)engine.getNSWE(x, y, z, 0)).as("nswe " + where + " z " + z).isEqualTo(oracle.nswe(gx, gy, z));
			assertThat(engine.getSpawnHeight(x, y, z, z + 100, 0)).as("spawn " + where + " z " + z)
					.isEqualTo(oracle.spawn(gx, gy, z, z + 100));
			assertThat(engine.getSpawnHeight(x, y, z, z, 0)).as("flat spawn " + where + " z " + z)
					.isEqualTo(oracle.spawn(gx, gy, z, z));
		}
		assertThat(engine.getSpawnHeight(x, y, 0, 0, 0)).as("spawn window " + where).isEqualTo(oracle.spawn(gx, gy, 0, 0));
	}

	private static void assertSameSight(int x, int y, int z, int tx, int ty, int tz)
	{
		assertThat(engine.canSeeTarget(x, y, z, tx, ty, tz, 0))
				.as("sight " + x + " " + y + " " + z + " -> " + tx + " " + ty + " " + tz)
				.isEqualTo(oracle.canSee(geoX(x), geoY(y), z, geoX(tx), geoY(ty), tz));
	}

	private static void assertSameMove(int x, int y, int z, int tx, int ty, int tz)
	{
		Location actual = engine.moveCheck(x, y, z, tx, ty, tz, 0);
		int[] expected = oracle.moveCheck(x, y, z, tx, ty, tz);
		assertThat(new int[] { actual.getX(), actual.getY(), actual.getZ() })
				.as("move " + x + " " + y + " " + z + " -> " + tx + " " + ty + " " + tz).containsExactly(expected);
	}

	private static int worldX(int geoX)
	{
		return (geoX << 4) + L2World.MAP_MIN_X;
	}

	private static int worldY(int geoY)
	{
		return (geoY << 4) + L2World.MAP_MIN_Y;
	}

	private static int geoX(int worldX)
	{
		return (worldX - L2World.MAP_MIN_X) >> 4;
	}

	private static int geoY(int worldY)
	{
		return (worldY - L2World.MAP_MIN_Y) >> 4;
	}

	/** Complex and multilevel cells are stored as (height << 1) | nswe. */
	private static short cell(int height, int nswe)
	{
		return (short)((height << 1) | nswe);
	}

	private static byte[] flat(int height)
	{
		return ByteBuffer.allocate(3).order(ByteOrder.LITTLE_ENDIAN).put((byte)0).putShort((short)height).array();
	}

	/**
	 * Almost every block is flat at 1000, so the file would be 196608 bytes and carry no index. Four special blocks
	 * and an unknown type at the very end make it larger.
	 */
	private static byte[] region20_18()
	{
		ByteBuffer b = ByteBuffer.allocate(400_000).order(ByteOrder.LITTLE_ENDIAN);
		for (int block = 0; block < 65536; block++)
		{
			switch (block)
			{
				case 256: // (1, 0) complex, cell 0 closed, cell 2 below zero
					b.put((byte)1);
					for (int c = 0; c < 64; c++)
						b.putShort(c == 0 ? cell(504, 0) : c == 2 ? cell(-64, 15) : cell(504, 15));
					break;
				case 512: // (2, 0) multilevel, cell 0 two layers, cell 1 broken
					b.put((byte)2);
					for (int c = 0; c < 64; c++)
					{
						if (c == 0)
							b.put((byte)2).putShort(cell(296, 15)).putShort(cell(104, EAST));
						else if (c == 1)
							b.put((byte)0);
						else
							b.put((byte)1).putShort(cell(200, 15));
					}
					break;
				case 768: // (3, 0) the door: cell 0 one layer at 400 open to the south only
					b.put((byte)2);
					for (int c = 0; c < 64; c++)
						b.put((byte)1).putShort(c == 0 ? cell(400, SOUTH) : cell(200, 15));
					break;
				case 65535: // a block type nobody defined; the old index only steps over its type byte
					b.put((byte)3);
					break;
				default:
					b.put((byte)0).putShort((short)1000);
			}
		}
		return Arrays.copyOf(b.array(), b.position());
	}

	private static File write(Path root, byte[] region20, byte[] region21) throws IOException
	{
		Path geo = Files.createDirectories(root.resolve("data/geodata"));
		Files.write(geo.resolve("20_18.l2j"), region20);
		Files.write(geo.resolve("21_18.l2j"), region21);
		Files.write(geo.resolve("geo_index.txt"), "20_18\n21_18\n".getBytes(StandardCharsets.US_ASCII));
		return root.toFile();
	}

	/** The byte walk of the former GeoEngine, as it read before the cursor. Kept only to check the cursor against it. */
	private static final class Oracle
	{
		private final Map<Short, ByteBuffer> _geo = new HashMap<>();
		private final Map<Short, int[]> _index = new HashMap<>();

		void load(short region, ByteBuffer geo, int size)
		{
			if (size > 196608)
			{
				int[] indexs = new int[65536];
				int index = 0;
				int block = 0;
				while (block < 65536)
				{
					indexs[block++] = index;
					byte type = geo.get(index++);
					switch (type)
					{
						case 0:
							index += 2;
							break;
						case 1:
							index += 128;
							break;
						case 2:
							for (int b = 0; b < 64; b++)
							{
								byte layers = geo.get(index);
								index += (layers << 1) + 1;
							}
					}
				}
				_index.put(region, indexs);
			}
			_geo.put(region, geo);
		}

		private short region(int x, int y)
		{
			return (short)((((x >> 11) + 10) << 5) + ((y >> 11) + 10));
		}

		private int block(int pos)
		{
			return (pos >> 3) % 256;
		}

		private int cell(int pos)
		{
			return pos % 8;
		}

		private int index(int x, int y, short region)
		{
			int[] tmp = _index.get(region);
			if (tmp == null)
				return ((block(x) << 8) + block(y)) * 3;
			return tmp[(block(x) << 8) + block(y)];
		}

		private boolean checkNSWE(short nswe, int x, int y, int tx, int ty)
		{
			if (nswe == 15)
				return true;
			if (tx > x)
			{
				if ((nswe & 1) == 0)
					return false;
			}
			else if (tx < x)
			{
				if ((nswe & 2) == 0)
					return false;
			}
			if (ty > y)
			{
				if ((nswe & 4) == 0)
					return false;
			}
			else if (ty < y)
			{
				if ((nswe & 8) == 0)
					return false;
			}
			return true;
		}

		short height(int geox, int geoy, int z)
		{
			short region = region(geox, geoy);
			int index = index(geox, geoy, region);
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return (short)z;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
					return geo.getShort(index);
				case 1:
				{
					index += ((cell(geox) << 3) + cell(geoy)) << 1;
					short height = geo.getShort(index);
					height = (short)(height & 0x0fff0);
					height = (short)(height >> 1);
					return height;
				}
				case 2:
				{
					int offset = (cell(geox) << 3) + cell(geoy);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					if (layers <= 0 || layers > 125)
						return (short)z;
					short temph = Short.MIN_VALUE;
					while (layers > 0)
					{
						short height = geo.getShort(index);
						height = (short)(height & 0x0fff0);
						height = (short)(height >> 1);
						if ((z - temph) * (z - temph) > (z - height) * (z - height))
							temph = height;
						layers--;
						index += 2;
					}
					return temph;
				}
				default:
					return (short)z;
			}
		}

		short upper(int geox, int geoy, int z)
		{
			short region = region(geox, geoy);
			int index = index(geox, geoy, region);
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return (short)z;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
					return geo.getShort(index);
				case 1:
				{
					index += ((cell(geox) << 3) + cell(geoy)) << 1;
					short height = geo.getShort(index);
					height = (short)(height & 0x0fff0);
					height = (short)(height >> 1);
					return height;
				}
				case 2:
				{
					int offset = (cell(geox) << 3) + cell(geoy);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					if (layers <= 0 || layers > 125)
						return (short)z;
					short temph = Short.MAX_VALUE;
					while (layers > 0)
					{
						short height = geo.getShort(index);
						height = (short)(height & 0x0fff0);
						height = (short)(height >> 1);
						if (height < z)
							return temph;
						temph = height;
						layers--;
						index += 2;
					}
					return temph;
				}
				default:
					return (short)z;
			}
		}

		short spawn(int geox, int geoy, int zmin, int zmax)
		{
			short region = region(geox, geoy);
			short temph = Short.MIN_VALUE;
			int index = index(geox, geoy, region);
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return (short)zmin;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
					temph = geo.getShort(index);
					break;
				case 1:
					index += ((cell(geox) << 3) + cell(geoy)) << 1;
					temph = geo.getShort(index);
					temph = (short)(temph & 0x0fff0);
					temph = (short)(temph >> 1);
					break;
				case 2:
				{
					int offset = (cell(geox) << 3) + cell(geoy);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					if (layers <= 0 || layers > 125)
						return (short)zmin;
					while (layers > 0)
					{
						short height = geo.getShort(index);
						height = (short)(height & 0x0fff0);
						height = (short)(height >> 1);
						if ((zmin - temph) * (zmin - temph) > (zmin - height) * (zmin - height))
							temph = height;
						layers--;
						index += 2;
					}
					if (temph > zmax + 200 || temph < zmin - 200)
						return (short)zmin;
					break;
				}
			}
			if (temph > zmax + 1000 || temph < zmin - 1000)
				return (short)zmin;
			return temph;
		}

		/** No door cover here: the oracle answers for an instance nobody has touched. */
		int nswe(int x, int y, int z)
		{
			short region = region(x, y);
			int index = index(x, y, region);
			short nswe = 0;
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return 15;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
					return 15;
				case 1:
					index += ((cell(x) << 3) + cell(y)) << 1;
					nswe = (short)(geo.getShort(index) & 0x0F);
					break;
				case 2:
				{
					int offset = (cell(x) << 3) + cell(y);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					if (layers <= 0 || layers > 125)
						return 15;
					short tempz = Short.MIN_VALUE;
					while (layers > 0)
					{
						short height = geo.getShort(index);
						height = (short)(height & 0x0fff0);
						height = (short)(height >> 1);
						if ((z - tempz) * (z - tempz) > (z - height) * (z - height))
						{
							tempz = height;
							nswe = geo.get(index);
							nswe = (short)(nswe & 0x0F);
						}
						layers--;
						index += 2;
					}
				}
			}
			return nswe;
		}

		private int canMoveNext(int sourceX, int sourceY, int sourceZ, int targetX, int targetY)
		{
			int targetZ = sourceZ;
			if (nswe(targetX, targetY, sourceZ) == 0)
				return Integer.MIN_VALUE;
			short region = region(sourceX, sourceY);
			int index = index(sourceX, sourceY, region);
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return sourceZ;
			short nswe = 0;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
					targetZ = geo.getShort(index);
					break;
				case 1:
				{
					index += ((cell(sourceX) << 3) + cell(sourceY)) << 1;
					short height = geo.getShort(index);
					nswe = (short)(height & 0x0F);
					height = (short)(height & 0x0fff0);
					height = (short)(height >> 1);
					targetZ = checkNSWE(nswe, sourceX, sourceY, targetX, targetY) ? height : Integer.MIN_VALUE;
					break;
				}
				case 2:
				{
					int offset = (cell(sourceX) << 3) + cell(sourceY);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					if (layers <= 0 || layers > 125)
						return sourceZ;
					short tempz = Short.MIN_VALUE;
					while (layers > 0)
					{
						short height = geo.getShort(index);
						height = (short)(height & 0x0fff0);
						height = (short)(height >> 1);
						if ((sourceZ - tempz) * (sourceZ - tempz) > (sourceZ - height) * (sourceZ - height))
						{
							tempz = height;
							nswe = geo.getShort(index);
							nswe = (short)(nswe & 0x0F);
						}
						layers--;
						index += 2;
					}
					targetZ = checkNSWE(nswe, sourceX, sourceY, targetX, targetY) ? tempz : Integer.MIN_VALUE;
				}
			}
			return targetZ;
		}

		private boolean los(int x, int y, int z, int incX, int incY, double incZ)
		{
			short region = region(x, y);
			int index = index(x, y, region);
			short nswe = 0;
			ByteBuffer geo = _geo.get(region);
			if (geo == null)
				return true;
			byte type = geo.get(index++);
			switch (type)
			{
				case 0:
				{
					short height = geo.getShort(index);
					return (z > height) ? (incZ > height) : (incZ < height);
				}
				case 1:
				{
					index += ((cell(x) << 3) + cell(y)) << 1;
					short height = geo.getShort(index);
					nswe = (short)(height & 0x0F);
					height = (short)(height & 0x0fff0);
					height = (short)(height >> 1);
					return !checkNSWE(nswe, x, y, x + incX, y + incY) ? z >= upper(x + incX, y + incY, height) : true;
				}
				case 2:
				{
					int offset = (cell(x) << 3) + cell(y);
					while (offset > 0)
					{
						byte lc = geo.get(index);
						index += (lc << 1) + 1;
						offset--;
					}
					byte layers = geo.get(index++);
					short tempZ;
					if (layers <= 0 || layers > 125)
						return false;
					short upperHeight = Short.MAX_VALUE;
					short lowerHeight = Short.MIN_VALUE;
					byte tempLayers = layers;
					boolean highestlayer = false;
					while (tempLayers > 0)
					{
						tempZ = geo.getShort(index);
						tempZ = (short)(tempZ & 0x0fff0);
						tempZ = (short)(tempZ >> 1);
						if (z > tempZ)
						{
							lowerHeight = tempZ;
							nswe = geo.getShort(index);
							nswe = (short)(nswe & 0x0F);
							break;
						}
						else
						{
							highestlayer = false;
							upperHeight = tempZ;
						}
						tempLayers--;
						index += 2;
					}
					if ((z - upperHeight) < -10 && (z - upperHeight) > incZ - 10 && (z - lowerHeight) > 40)
						return false;
					if (!highestlayer)
						return !checkNSWE(nswe, x, y, x + incX, y + incY)
								? z >= upper(x + incX, y + incY, lowerHeight) : true;
					return !checkNSWE(nswe, x, y, x + incX, y + incY)
							? z >= upper(x + incX, y + incY, lowerHeight) : true;
				}
				default:
					return true;
			}
		}

		private int sign(int x)
		{
			return x >= 0 ? +1 : -1;
		}

		boolean canSee(int x, int y, double z, int tx, int ty, int tz)
		{
			int dx = (tx - x);
			int dy = (ty - y);
			final double dz = (tz - z);
			final int distance2 = dx * dx + dy * dy;

			if (distance2 > 90000)
				return false;
			else if (distance2 < 82)
			{
				if (dz * dz > 22500)
				{
					if (_geo.get(region(x, y)) != null)
						return false;
				}
				return true;
			}

			final int incX = sign(dx);
			final int incY = sign(dy);
			dx = Math.abs(dx);
			dy = Math.abs(dy);
			final double incZDirectionX = dz * dx / (distance2);
			final double incZDirectionY = dz * dy / (distance2);

			int nextX = x;
			int nextY = y;

			if (dx >= dy)
			{
				int deltaA = 2 * dy;
				int d = deltaA - dx;
				int deltaB = deltaA - 2 * dx;
				for (int i = 0; i < dx; i++)
				{
					x = nextX;
					y = nextY;
					if (d > 0)
					{
						d += deltaB;
						nextX += incX;
						z += incZDirectionX;
						if (!los(x, y, (int)z, incX, 0, incZDirectionX))
							return false;
						nextY += incY;
						z += incZDirectionY;
						if (!los(nextX, y, (int)z, 0, incY, incZDirectionY))
							return false;
					}
					else
					{
						d += deltaA;
						nextX += incX;
						z += incZDirectionX;
						if (!los(x, y, (int)z, incX, 0, incZDirectionX))
							return false;
					}
				}
			}
			else
			{
				int deltaA = 2 * dx;
				int d = deltaA - dy;
				int deltaB = deltaA - 2 * dy;
				for (int i = 0; i < dy; i++)
				{
					x = nextX;
					y = nextY;
					if (d > 0)
					{
						d += deltaB;
						nextY += incY;
						z += incZDirectionY;
						if (!los(x, y, (int)z, 0, incY, incZDirectionY))
							return false;
						nextX += incX;
						z += incZDirectionX;
						if (!los(x, nextY, (int)z, incX, 0, incZDirectionX))
							return false;
					}
					else
					{
						d += deltaA;
						nextY += incY;
						z += incZDirectionY;
						if (!los(x, y, (int)z, 0, incY, incZDirectionY))
							return false;
					}
				}
			}
			return true;
		}

		int[] moveCheck(int x, int y, int z, int targetX, int targetY, int targetZ)
		{
			int geoX = geoX(x);
			int geoY = geoY(y);
			int geoTargetX = geoX(targetX);
			int geoTargetY = geoY(targetY);

			int dx = (geoTargetX - geoX);
			int dy = (geoTargetY - geoY);
			final int distance2 = dx * dx + dy * dy;

			if (distance2 == 0)
				return new int[] { x, y, z };

			if (distance2 > 36100)
			{
				double divider = Math.sqrt((double)30000 / distance2);
				geoTargetX = geoX + (int)(divider * dx);
				geoTargetY = geoY + (int)(divider * dy);
				int dz = (targetZ - z);
				targetZ = (z + (int)(divider * dz));
				dx = (geoTargetX - geoX);
				dy = (geoTargetY - geoY);
			}

			final int incX = sign(dx);
			final int incY = sign(dy);
			dx = Math.abs(dx);
			dy = Math.abs(dy);

			int previousX, previousY, previousZ;

			int nextX = geoX;
			int nextY = geoY;
			int nextZ = z;

			if (dx >= dy)
			{
				int deltaA = 2 * dy;
				int d = deltaA - dx;
				int deltaB = deltaA - 2 * dx;
				for (int i = 0; i < dx; i++)
				{
					previousX = geoX;
					previousY = geoY;
					previousZ = z;
					geoX = nextX;
					geoY = nextY;
					z = nextZ;
					if (d > 0)
					{
						d += deltaB;
						nextX += incX;
						nextY += incY;
					}
					else
					{
						d += deltaA;
						nextX += incX;
					}
					nextZ = canMoveNext(geoX, geoY, z, nextX, nextY);
					if (nextZ == Integer.MIN_VALUE)
						return new int[] { (previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ };
				}
			}
			else
			{
				int deltaA = 2 * dx;
				int d = deltaA - dy;
				int deltaB = deltaA - 2 * dy;
				for (int i = 0; i < dy; i++)
				{
					previousX = geoX;
					previousY = geoY;
					previousZ = z;
					geoX = nextX;
					geoY = nextY;
					z = nextZ;
					if (d > 0)
					{
						d += deltaB;
						nextX += incX;
						nextY += incY;
					}
					else
					{
						d += deltaA;
						nextY += incY;
					}
					nextZ = canMoveNext(geoX, geoY, z, nextX, nextY);
					if (nextZ == Integer.MIN_VALUE)
						return new int[] { (previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ };
				}
			}
			return new int[] { targetX, targetY, nextZ };
		}

		private int geoX(int worldX)
		{
			return (worldX - L2World.MAP_MIN_X) >> 4;
		}

		private int geoY(int worldY)
		{
			return (worldY - L2World.MAP_MIN_Y) >> 4;
		}
	}
}
