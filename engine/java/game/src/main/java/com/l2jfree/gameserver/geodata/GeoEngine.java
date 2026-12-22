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

import com.l2jfree.gameserver.settings.Settings;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.RandomAccessFile;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.StringTokenizer;
import java.util.concurrent.ConcurrentHashMap;

import com.l2jfree.Config;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.L2SiegeGuard;
import com.l2jfree.gameserver.gameobjects.instance.L2DoorInstance;
import com.l2jfree.gameserver.geodata.pathfinding.Node;
import com.l2jfree.gameserver.geodata.pathfinding.cellnodes.CellPathFinding;
import com.l2jfree.gameserver.model.Location;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.util.RuntimeData;
import com.l2jfree.tools.geometry.Point3D;
import com.l2jfree.util.L2Arrays;
import com.l2jfree.util.LookupTable;

/**
 * @authors -Nemesiss-, hex1r0
 */
final class GeoEngine extends GeoData
{
	private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(GeoEngine.class);
	
	private static final byte EAST = 1;
	private static final byte WEST = 2;
	private static final byte SOUTH = 4;
	private static final byte NORTH = 8;
	
	private static final byte NSWE_ALL = 15;
	private static final byte NSWE_NONE = 0;
	
	private static final byte FLAT = 0;
	private static final byte COMPLEX = 1;
	private static final byte MULTILEVEL = 2;
	
	private static final class SingletonHolder
	{
		private static final GeoEngine INSTANCE = new GeoEngine();
	}
	
	public static GeoEngine getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * One region of geodata: the mapping and the tables made from that very mapping. A region is published and removed as
	 * a whole, and a read takes it once, so it never pairs the tables of one file with the bytes of another.
	 */
	private static final class Region
	{
		private final MappedByteBuffer geo;
		/** Start of every block, or null for a flat region that is read without an index. */
		private final int[] blocks;
		/** Numbers of the multilevel blocks, ascending; the position of a block is the position of its 64 cell offsets. */
		private final int[] multi;
		/** Packed cell starts, 64 shorts per multilevel block, relative to the first byte after the block type. Signed. */
		private final short[] offsets;
		
		private Region(MappedByteBuffer geo, GeoCell.Index cells)
		{
			this.geo = geo;
			this.blocks = cells.blocks;
			this.multi = cells.blocks == null ? null : cells.multi;
			this.offsets = cells.blocks == null ? null : cells.offsets;
		}
	}
	
	private final LookupTable<Region> _regions = new LookupTable<Region>();
	private final File _datapackRoot;
	private BufferedOutputStream _geoBugsOut;
	
	private final Map<Integer, Map<Long, Byte>> _instanceGeodata = new ConcurrentHashMap<Integer, Map<Long, Byte>>();
	private final Map<Integer, Map<Long, Byte>> _doorGeodata = new LinkedHashMap<Integer, Map<Long, Byte>>();
	
	private GeoEngine()
	{
		this(Config.DATAPACK_ROOT, true);
	}
	
	/** Loads {@code datapackRoot/data/geodata} and does not open the bug log. Tests point this at a directory they wrote. */
	GeoEngine(File datapackRoot)
	{
		this(datapackRoot, false);
	}
	
	private GeoEngine(File datapackRoot, boolean recordBugs)
	{
		_datapackRoot = datapackRoot;
		nInitGeodata(recordBugs);
	}
	
	@Override
	public void deleteInstanceGeodata(int instanceId)
	{
		_instanceGeodata.remove(instanceId);
	}
	
	@Override
	public void setDoorGeodataOpen(L2DoorInstance door, boolean open)
	{
		final Map<Long, Byte> doorGeodata = _doorGeodata.get(door.getDoorId());
		
		if (doorGeodata == null)
			return;
		
		Map<Long, Byte> instanceGeodata = _instanceGeodata.get(door.getInstanceId());
		
		if (instanceGeodata == null)
			_instanceGeodata.put(door.getInstanceId(), instanceGeodata = new LinkedHashMap<Long, Byte>());
		
		for (Entry<Long, Byte> doorGeo : doorGeodata.entrySet())
			instanceGeodata.put(doorGeo.getKey(), open ? doorGeo.getValue() : NSWE_NONE);
	}
	
	@Override
	public void initDoorGeodata(L2DoorInstance door)
	{
		int minX = (door.getXMin() - L2World.MAP_MIN_X) >> 4;
		int maxX = (door.getXMax() - L2World.MAP_MIN_X) >> 4;
		int minY = (door.getYMin() - L2World.MAP_MIN_Y) >> 4;
		int maxY = (door.getYMax() - L2World.MAP_MIN_Y) >> 4;
		int z = door.getZMin();
		
		Map<Long, Byte> doorGeodata = _doorGeodata.get(door.getDoorId());
		
		for (int geoX = minX; geoX <= maxX; geoX++)
		{
			for (int geoY = minY; geoY <= maxY; geoY++)
			{
				if (geoX >= minX && geoX <= maxX && geoY >= minY && geoY <= maxY)
				{
					short region = getRegionOffset(geoX, geoY);
					Region regionGeo = _regions.get(region);
					if (regionGeo == null)
					{
						if (Settings.current().geodata().debugDoorGeodata())
							_log.info("GeoEngine: Door: " + door.getDoorId() + " has no geodata!");
						continue;
					}
					
					GeoCell.Read read = nearest(regionGeo, geoX, geoY, region, z);
					// A flat block has no per-cell passage to close. An unknown type had no case either.
					if (read.type != COMPLEX && read.type != MULTILEVEL)
						continue;
					if (read.broken)
					{
						_log.warn("Broken geofile (case5), region: " + region + " - invalid layer count: "
								+ read.layers + " at: " + geoX + " " + geoY);
						continue;
					}
					
					// skip blocks that are above door
					if (read.height > (door.getZMax() + door.getZMin()) / 2)
						continue;
					
					if (doorGeodata == null)
						_doorGeodata.put(door.getDoorId(), doorGeodata = new LinkedHashMap<Long, Byte>());
					
					doorGeodata.put(((long)region << 32) | read.fileIndex, (byte)read.nswe);
				}
			}
		}
		
		// to add it to the proper instance
		setDoorGeodataOpen(door, door.isOpen());
	}
	
	private short getInstanceNSWE(int instanceId, short initialNSWE, short region, int index)
	{
		Map<Long, Byte> instanceGeodata = _instanceGeodata.get(instanceId);
		if (instanceGeodata != null)
		{
			Byte NSWE = instanceGeodata.get(((long)region << 32) | index);
			if (NSWE != null)
				return NSWE;
		}
		return initialNSWE;
	}
	
	@Override
	public short getType(int x, int y)
	{
		return nGetType((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4);
	}
	
	@Override
	public short getHeight(int x, int y, int z)
	{
		return nGetHeight((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4, z);
	}
	
	@Override
	public short getSpawnHeight(int x, int y, int zmin, int zmax, int spawnid)
	{
		return nGetSpawnHeight((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4, zmin, zmax, spawnid);
	}
	
	@Override
	public String geoPosition(int x, int y)
	{
		int gx = (x - L2World.MAP_MIN_X) >> 4;
		int gy = (y - L2World.MAP_MIN_Y) >> 4;
		return "bx: " + getBlock(gx) + " by: " + getBlock(gy) + " cx: " + getCell(gx) + " cy: " + getCell(gy)
				+ "  region offset: " + getRegionOffset(gx, gy);
	}
	
	@Override
	public boolean canSeeTarget(L2Object cha, Point3D target)
	{
		if (cha.getZ() >= target.getZ())
			return canSeeTarget(cha.getX(), cha.getY(), cha.getZ(), target.getX(), target.getY(), target.getZ(),
					cha.getInstanceId());
		else
			return canSeeTarget(target.getX(), target.getY(), target.getZ(), cha.getX(), cha.getY(), cha.getZ(),
					cha.getInstanceId());
	}
	
	@Override
	public boolean canSeeTarget(L2Object cha, L2Object target)
	{
		// To be able to see over fences and give the player the viewpoint
		// game client has, all coordinates are lifted 45 from ground.
		// Because of layer selection in LOS algorithm (it selects -45 there
		// and some layers can be very close...) do not change this without
		// changing the LOS code.
		// Basically the +45 is character height. Raid bosses are naturally higher,
		// dwarves shorter, but this should work relatively well.
		// If this is going to be improved, use e.g.
		// ((L2Creature)cha).getTemplate().collisionHeight
		int z = cha.getZ() + 45;
		if (cha instanceof L2SiegeGuard)
			z += 30; // well they don't move closer to balcony fence at the moment :(
		int z2 = target.getZ() + 45;
		if (target instanceof L2DoorInstance)
			return true; // door coordinates are hinge coords..
		if (target instanceof L2SiegeGuard)
			z2 += 30; // well they don't move closer to balcony fence at the moment :(
		if (z >= z2)
			return canSeeTarget(cha.getX(), cha.getY(), z, target.getX(), target.getY(), z2, cha.getInstanceId());
		else
			return canSeeTarget(target.getX(), target.getY(), z2, cha.getX(), cha.getY(), z, cha.getInstanceId());
	}
	
	@Override
	public boolean canSeeTargetDebug(L2Player gm, L2Object target)
	{
		int z = gm.getZ() + 45;
		int z2 = target.getZ() + 45;
		if (target instanceof L2DoorInstance)
		{
			gm.sendMessage("door always true");
			return true; // door coordinates are hinge coords..
		}
		
		if (z >= z2)
			return canSeeDebug(gm, (gm.getX() - L2World.MAP_MIN_X) >> 4, (gm.getY() - L2World.MAP_MIN_Y) >> 4, z,
					(target.getX() - L2World.MAP_MIN_X) >> 4, (target.getY() - L2World.MAP_MIN_Y) >> 4, z2,
					gm.getInstanceId());
		else
			return canSeeDebug(gm, (target.getX() - L2World.MAP_MIN_X) >> 4, (target.getY() - L2World.MAP_MIN_Y) >> 4,
					z2, (gm.getX() - L2World.MAP_MIN_X) >> 4, (gm.getY() - L2World.MAP_MIN_Y) >> 4, z,
					gm.getInstanceId());
	}
	
	@Override
	public short getNSWE(int x, int y, int z, int instanceId)
	{
		return nGetNSWE((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4, z, instanceId);
	}
	
	@Override
	public boolean canMoveFromToTarget(int x, int y, int z, int tx, int ty, int tz, int instanceId)
	{
		Location destination = moveCheck(x, y, z, tx, ty, tz, instanceId);
		return (destination.getX() == tx && destination.getY() == ty && destination.getZ() == tz);
	}
	
	@Override
	public void addGeoDataBug(L2Player gm, String comment)
	{
		int gx = (gm.getX() - L2World.MAP_MIN_X) >> 4;
		int gy = (gm.getY() - L2World.MAP_MIN_Y) >> 4;
		int bx = getBlock(gx);
		int by = getBlock(gy);
		int cx = getCell(gx);
		int cy = getCell(gy);
		int rx = (gx >> 11) + 10;
		int ry = (gy >> 11) + 10;
		String out = rx + ";" + ry + ";" + bx + ";" + by + ";" + cx + ";" + cy + ";" + gm.getZ() + ";" + comment + "\n";
		try
		{
			_geoBugsOut.write(out.getBytes());
			_geoBugsOut.flush();
			gm.sendMessage("GeoData bug saved!");
		}
		catch (Exception e)
		{
			LOG.error("addGeoDataBug failed", e);
			gm.sendMessage("GeoData bug save Failed!");
		}
	}
	
	@Override
	public boolean canSeeTarget(int x, int y, int z, int tx, int ty, int tz, int instanceId)
	{
		return canSee((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4, z, (tx - L2World.MAP_MIN_X) >> 4,
				(ty - L2World.MAP_MIN_Y) >> 4, tz, instanceId);
	}
	
	@Override
	public boolean hasGeo(int x, int y)
	{
		int gx = (x - L2World.MAP_MIN_X) >> 4;
		int gy = (y - L2World.MAP_MIN_Y) >> 4;
		short region = getRegionOffset(gx, gy);
		
		return _regions.get(region) != null;
	}
	
	private boolean canSee(int x, int y, double z, int tx, int ty, int tz, int instanceId)
	{
		int dx = (tx - x);
		int dy = (ty - y);
		final double dz = (tz - z);
		final int distance2 = dx * dx + dy * dy;
		
		if (distance2 > 90000) // (300*300) 300*16 = 4800 in world coord
		{
			// Avoid too long check
			return false;
		}
		// very short checks: 9 => 144 world distance
		// this ensures NLOS function has enough points to calculate,
		// it might not work when distance is small and path vertical
		else if (distance2 < 82)
		{
			// 150 should be too deep/high.
			if (dz * dz > 22500)
			{
				short region = getRegionOffset(x, y);
				// geodata is loaded for region and mobs should have correct Z coordinate...
				// so there would likely be a floor in between the two
				if (_regions.get(region) != null)
					return false;
			}
			return true;
		}
		
		// Increment in Z coordinate when moving along X or Y axis
		// and not straight to the target. This is done because
		// calculation moves either in X or Y direction.
		final int inc_x = sign(dx);
		final int inc_y = sign(dy);
		dx = Math.abs(dx);
		dy = Math.abs(dy);
		final double inc_z_directionx = dz * dx / (distance2);
		final double inc_z_directiony = dz * dy / (distance2);
		
		// next_* are used in NLOS check from x,y
		int next_x = x;
		int next_y = y;
		
		// creates path to the target
		// calculation stops when next_* == target
		if (dx >= dy)// dy/dx <= 1
		{
			int delta_A = 2 * dy;
			int d = delta_A - dx;
			int delta_B = delta_A - 2 * dx;
			
			for (int i = 0; i < dx; i++)
			{
				x = next_x;
				y = next_y;
				if (d > 0)
				{
					d += delta_B;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, y, (int)z, inc_x, 0, inc_z_directionx, tz, false, instanceId))
						return false;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(next_x, y, (int)z, 0, inc_y, inc_z_directiony, tz, false, instanceId))
						return false;
				}
				else
				{
					d += delta_A;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, y, (int)z, inc_x, 0, inc_z_directionx, tz, false, instanceId))
						return false;
				}
			}
		}
		else
		{
			int delta_A = 2 * dx;
			int d = delta_A - dy;
			int delta_B = delta_A - 2 * dy;
			for (int i = 0; i < dy; i++)
			{
				x = next_x;
				y = next_y;
				if (d > 0)
				{
					d += delta_B;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(x, y, (int)z, 0, inc_y, inc_z_directiony, tz, false, instanceId))
						return false;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, next_y, (int)z, inc_x, 0, inc_z_directionx, tz, false, instanceId))
						return false;
				}
				else
				{
					d += delta_A;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(x, y, (int)z, 0, inc_y, inc_z_directiony, tz, false, instanceId))
						return false;
				}
			}
		}
		return true;
	}
	
	/*
	 * Debug function for checking if there's a line of sight between
	 * two coordinates.
	 * 
	 * Creates points for line of sight check (x,y,z towards target) and
	 * in each point, layer and movement checks are made with NLOS function.
	 * 
	 * Coordinates here are geodata x,y but z coordinate is world coordinate
	 */
	private boolean canSeeDebug(L2Player gm, int x, int y, double z, int tx, int ty, int tz, int instanceId)
	{
		int dx = (tx - x);
		int dy = (ty - y);
		final double dz = (tz - z);
		final int distance2 = dx * dx + dy * dy;
		
		if (distance2 > 90000) // (300*300) 300*16 = 4800 in world coord
		{
			// Avoid too long check
			gm.sendMessage("dist > 300");
			return false;
		}
		// very short checks: 9 => 144 world distance
		// this ensures NLOS function has enough points to calculate,
		// it might not work when distance is small and path vertical
		else if (distance2 < 82)
		{
			// 150 should be too deep/high.
			if (dz * dz > 22500)
			{
				short region = getRegionOffset(x, y);
				// geodata is loaded for region and mobs should have correct Z coordinate...
				// so there would likely be a floor in between the two
				if (_regions.get(region) != null)
					return false;
			}
			return true;
		}
		
		// Increment in Z coordinate when moving along X or Y axis
		// and not straight to the target. This is done because
		// calculation moves either in X or Y direction.
		final int inc_x = sign(dx);
		final int inc_y = sign(dy);
		dx = Math.abs(dx);
		dy = Math.abs(dy);
		final double inc_z_directionx = dz * dx / (distance2);
		final double inc_z_directiony = dz * dy / (distance2);
		
		gm.sendMessage("Los: from X: " + x + "Y: " + y + "--->> X: " + tx + " Y: " + ty);
		
		// next_* are used in NLOS check from x,y
		int next_x = x;
		int next_y = y;
		
		// creates path to the target
		// calculation stops when next_* == target
		if (dx >= dy)// dy/dx <= 1
		{
			int delta_A = 2 * dy;
			int d = delta_A - dx;
			int delta_B = delta_A - 2 * dx;
			
			for (int i = 0; i < dx; i++)
			{
				x = next_x;
				y = next_y;
				if (d > 0)
				{
					d += delta_B;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, y, (int)z, inc_x, 0, inc_z_directionx, tz, true, instanceId))
						return false;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(next_x, y, (int)z, 0, inc_y, inc_z_directiony, tz, true, instanceId))
						return false;
				}
				else
				{
					d += delta_A;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, y, (int)z, inc_x, 0, inc_z_directionx, tz, true, instanceId))
						return false;
				}
			}
		}
		else
		{
			int delta_A = 2 * dx;
			int d = delta_A - dy;
			int delta_B = delta_A - 2 * dy;
			for (int i = 0; i < dy; i++)
			{
				x = next_x;
				y = next_y;
				if (d > 0)
				{
					d += delta_B;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(x, y, (int)z, 0, inc_y, inc_z_directiony, tz, true, instanceId))
						return false;
					next_x += inc_x;
					z += inc_z_directionx;
					if (!nLOS(x, next_y, (int)z, inc_x, 0, inc_z_directionx, tz, true, instanceId))
						return false;
				}
				else
				{
					d += delta_A;
					next_y += inc_y;
					z += inc_z_directiony;
					if (!nLOS(x, y, (int)z, 0, inc_y, inc_z_directiony, tz, true, instanceId))
						return false;
				}
			}
		}
		return true;
	}
	
	@Override
	public Location moveCheck(int x, int y, int z, int targetX, int targetY, int targetZ, int instanceId)
	{
		int geoX = (x - L2World.MAP_MIN_X) >> 4;
		int geoY = (y - L2World.MAP_MIN_Y) >> 4;
		int geoTargetX = (targetX - L2World.MAP_MIN_X) >> 4;
		int geoTargetY = (targetY - L2World.MAP_MIN_Y) >> 4;
		
		int dx = (geoTargetX - geoX);
		int dy = (geoTargetY - geoY);
		final int distance2 = dx * dx + dy * dy;
		
		if (distance2 == 0)
			return new Location(x, y, z);
		
		// TODO review this
		if (distance2 > 36100) // 190*190*16 = 3040 world coord
		{
			// Avoid too long check
			// Currently we calculate a middle point
			double divider = Math.sqrt((double)30000 / distance2);
			geoTargetX = geoX + (int)(divider * dx);
			geoTargetY = geoY + (int)(divider * dy);
			int dz = (targetZ - z);
			targetZ = (z + (int)(divider * dz));
			dx = (geoTargetX - geoX);
			dy = (geoTargetY - geoY);
		}
		
		// Increment in Z coordinate when moving along X or Y axis
		// and not straight to the target. This is done because
		// calculation moves either in X or Y direction.
		final int inc_x = sign(dx);
		final int inc_y = sign(dy);
		dx = Math.abs(dx);
		dy = Math.abs(dy);
		
		int previousX, previousY, previousZ;
		
		int nextX = geoX;
		int nextY = geoY;
		int nextZ = z;
		
		if (dx >= dy) // dy/dx <= 1
		{
			int delta_A = 2 * dy;
			int d = delta_A - dx;
			int delta_B = delta_A - 2 * dx;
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
					d += delta_B;
					
					nextX += inc_x;
					nextY += inc_y;
					nextZ = nCanMoveNext(geoX, geoY, z, nextX, nextY, instanceId);
					if (nextZ == Integer.MIN_VALUE)
						return new Location((previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ);
				}
				else
				{
					d += delta_A;
					
					nextX += inc_x;
					nextZ = nCanMoveNext(geoX, geoY, z, nextX, nextY, instanceId);
					if (nextZ == Integer.MIN_VALUE)
						return new Location((previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ);
				}
			}
		}
		else
		{
			int delta_A = 2 * dx;
			int d = delta_A - dy;
			int delta_B = delta_A - 2 * dy;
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
					d += delta_B;
					
					nextX += inc_x;
					nextY += inc_y;
					nextZ = nCanMoveNext(geoX, geoY, z, nextX, nextY, instanceId);
					if (nextZ == Integer.MIN_VALUE)
						return new Location((previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ);
				}
				else
				{
					d += delta_A;
					
					nextY += inc_y;
					nextZ = nCanMoveNext(geoX, geoY, z, nextX, nextY, instanceId);
					if (nextZ == Integer.MIN_VALUE)
						return new Location((previousX << 4) + L2World.MAP_MIN_X, (previousY << 4) + L2World.MAP_MIN_Y,
								previousZ);
				}
			}
		}
		return new Location(targetX, targetY, nextZ);
	}
	
	private byte sign(int x)
	{
		if (x >= 0)
			return +1;
		else
			return -1;
	}
	
	private void nInitGeodata(boolean recordBugs)
	{
		BufferedReader reader = null;
		try
		{
			_log.info("Geo Engine: - Loading Geodata...");
			File Data = new File(_datapackRoot, "data/geodata/geo_index.txt");
			if (!Data.exists())
				return;
			
			reader = new BufferedReader(new FileReader(Data));
		}
		catch (Exception e)
		{
			LOG.error("nInitGeodata failed", e);
			throw new Error("Failed to Load geo_index File.");
		}
		String line;
		try
		{
			while ((line = reader.readLine()) != null)
			{
				if (line.trim().length() == 0)
					continue;
				StringTokenizer st = new StringTokenizer(line, "_");
				byte rx = Byte.parseByte(st.nextToken());
				byte ry = Byte.parseByte(st.nextToken());
				loadGeodataFile(rx, ry);
			}
		}
		catch (Exception e)
		{
			LOG.error("nInitGeodata failed", e);
			throw new Error("Failed to Read geo_index File.");
		}
		finally
		{
			try
			{
				reader.close();
			}
			catch (Exception e)
			{
			}
		}
		
		// like before, a datapack without geo_index.txt never opens the bug log
		if (recordBugs)
			openBugLog();
	}
	
	private void openBugLog()
	{
		try
		{
			File geo_bugs = RuntimeData.file("geo_bugs.txt");
			_geoBugsOut = new BufferedOutputStream(new FileOutputStream(geo_bugs, true));
		}
		catch (Exception e)
		{
			LOG.error("openBugLog failed", e);
			throw new Error("Failed to Load geo_bugs.txt File.");
		}
	}
	
	@Override
	public void unloadGeodata(byte rx, byte ry)
	{
		short regionoffset = (short)((rx << 5) + ry);
		_regions.remove(regionoffset);
	}
	
	@Override
	public boolean loadGeodataFile(byte rx, byte ry)
	{
		String fname = "data/geodata/" + rx + "_" + ry + ".l2j";
		short regionoffset = (short)((rx << 5) + ry);
		_log.info("Geo Engine: - Loading: " + fname + " -> region offset: " + regionoffset + "X: " + rx + " Y: " + ry);
		File Geo = new File(_datapackRoot, fname);
		int size, flor = 0;
		FileChannel roChannel = null;
		try
		{
			// Create a read-only memory-mapped file
			roChannel = new RandomAccessFile(Geo, "r").getChannel();
			size = (int)roChannel.size();
			MappedByteBuffer geo;
			// Force O/S to Loads this buffer's content into physical memory.
			// it is not guarantee, because the underlying operating system may
			// have paged out some of the buffer's data
			if (Settings.current().geodata().forceGeoData())
				geo = roChannel.map(FileChannel.MapMode.READ_ONLY, 0, size).load();
			else
				geo = roChannel.map(FileChannel.MapMode.READ_ONLY, 0, size);
			
			geo.order(ByteOrder.LITTLE_ENDIAN);
			GeoCell.Index cells = GeoCell.scan(geo, size);
			flor = cells.maxLayers;
			// One put replaces the mapping and its tables together: a smaller file over an indexed one keeps none of the old.
			_regions.put(regionoffset, new Region(geo, cells));
			
			_log.info("Geo Engine: - Max Layers: " + flor + " Size: " + size + " Loaded: " + cells.consumed);
		}
		catch (Exception e)
		{
			_log.warn("Failed to Load GeoFile: " + fname, e);
			return false;
		}
		finally
		{
			try
			{
				if (roChannel != null)
					roChannel.close();
			}
			catch (Exception e)
			{
			}
		}
		return true;
	}
	
	/**
	 * @param x
	 * @param y
	 * @return Region Offset
	 */
	private short getRegionOffset(int x, int y)
	{
		int rx = x >> 11; // =/(256 * 8)
		int ry = y >> 11;
		return (short)(((rx + 10) << 5) + (ry + 10));
	}
	
	/**
	 * @param geo_pos
	 * @return Block Index: 0-255
	 */
	private int getBlock(int geo_pos)
	{
		return (geo_pos >> 3) % 256;
	}
	
	/**
	 * @param geo_pos
	 * @return Cell Index: 0-7
	 */
	private int getCell(int geo_pos)
	{
		return geo_pos % 8;
	}
	
	/**
	 * @param x
	 * @param y
	 * @return Type of geo_block: 0-2
	 */
	private short nGetType(int x, int y)
	{
		short region = getRegionOffset(x, y);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return FLAT;
		
		return regionGeo.geo.get(getIndex(x, y, regionGeo));
	}
	
	/**
	 * @param geox
	 * @param geoy
	 * @param z
	 * @return Nearest Z
	 */
	private short nGetHeight(int geox, int geoy, int z)
	{
		short region = getRegionOffset(geox, geoy);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return (short)z;
		
		GeoCell.Read read = nearest(regionGeo, geox, geoy, region, z);
		if (read.broken)
		{
			if (read.type == MULTILEVEL)
				_log.warn("Broken geofile (case1), region: " + region + " - invalid layer count: " + read.layers
						+ " at: " + geox + " " + geoy);
			return (short)z;
		}
		return read.height;
	}
	
	/**
	 * @param geox
	 * @param geoy
	 * @param z
	 * @return One layer higher Z than parameter Z
	 */
	private short nGetUpperHeight(int geox, int geoy, int z)
	{
		short region = getRegionOffset(geox, geoy);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return (short)z;
		
		GeoCell.Read read = upper(regionGeo, geox, geoy, region, z);
		if (read.broken)
		{
			if (read.type == MULTILEVEL)
				_log.warn("Broken geofile (case1), region: " + region + " - invalid layer count: " + read.layers
						+ " at: " + geox + " " + geoy);
			return (short)z;
		}
		return read.height;
	}
	
	/** Same conversion as {@link #getHeight(int, int, int)}. The cursor test checks this layer against the former walk. */
	short upperHeight(int x, int y, int z)
	{
		return nGetUpperHeight((x - L2World.MAP_MIN_X) >> 4, (y - L2World.MAP_MIN_Y) >> 4, z);
	}
	
	/**
	 * A closed door without an {@link L2DoorInstance}: covers the cell that {@link #getHeight(int, int, int)} would pick
	 * at {@code z} with the same key a door writes. A flat or missing cell has no passage to cover.
	 */
	void coverNswe(int instanceId, int worldX, int worldY, int z, byte nswe)
	{
		int geoX = (worldX - L2World.MAP_MIN_X) >> 4;
		int geoY = (worldY - L2World.MAP_MIN_Y) >> 4;
		short region = getRegionOffset(geoX, geoY);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return;
		
		GeoCell.Read read = nearest(regionGeo, geoX, geoY, region, z);
		if (read.broken || read.type == FLAT)
			return;
		
		Map<Long, Byte> instanceGeodata = _instanceGeodata.get(instanceId);
		if (instanceGeodata == null)
			_instanceGeodata.put(instanceId, instanceGeodata = new LinkedHashMap<Long, Byte>());
		instanceGeodata.put(((long)region << 32) | read.fileIndex, nswe);
	}
	
	void clearCover(int instanceId)
	{
		deleteInstanceGeodata(instanceId);
	}
	
	/** Bytes of the multilevel cell table of the region at these world coordinates: block numbers and offsets. 0 without an index. */
	int cellTableBytes(int worldX, int worldY)
	{
		short region = getRegionOffset((worldX - L2World.MAP_MIN_X) >> 4, (worldY - L2World.MAP_MIN_Y) >> 4);
		Region found = _regions.get(region);
		if (found == null)
			return 0;
		return (found.multi == null ? 0 : found.multi.length * 4) + (found.offsets == null ? 0 : found.offsets.length * 2);
	}
	
	/** Bytes of the block index of the region at these world coordinates. 0 when the region has none. */
	int blockIndexBytes(int worldX, int worldY)
	{
		short region = getRegionOffset((worldX - L2World.MAP_MIN_X) >> 4, (worldY - L2World.MAP_MIN_Y) >> 4);
		Region found = _regions.get(region);
		return found == null || found.blocks == null ? 0 : found.blocks.length * 4;
	}
	
	/**
	 * @param geox
	 * @param geoy
	 * @param zmin
	 * @param zmax
	 * @return Z betwen zmin and zmax
	 */
	private short nGetSpawnHeight(int geox, int geoy, int zmin, int zmax, int spawnid)
	{
		short region = getRegionOffset(geox, geoy);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return (short)zmin;
		
		GeoCell.Read read = nearest(regionGeo, geox, geoy, region, zmin);
		if (read.broken && read.type == MULTILEVEL)
		{
			_log.warn("Broken geofile (case2), region: " + region + " - invalid layer count: " + read.layers
					+ " at: " + geox + " " + geoy);
			return (short)zmin;
		}
		// An unknown block type used to fall through with the sentinel the search starts from.
		short temph = read.broken ? Short.MIN_VALUE : read.height;
		if (read.type == MULTILEVEL && (temph > zmax + 200 || temph < zmin - 200))
		{
			if (_log.isDebugEnabled())
				_log.warn("SpawnHeight Error - Couldnt find correct layer to spawn NPC - GeoData or Spawnlist Bug!: zmin: "
						+ zmin
						+ " zmax: "
						+ zmax
						+ " value: "
						+ temph
						+ " SpawnId: "
						+ spawnid
						+ " at: "
						+ geox + " : " + geoy);
			return (short)zmin;
		}
		
		if (temph > zmax + 1000 || temph < zmin - 1000)
		{
			if (_log.isDebugEnabled())
				_log.warn("SpawnHeight Error - Spawnlist z value is wrong or GeoData error: zmin: " + zmin + " zmax: "
						+ zmax + " value: " + temph + " SpawnId: " + spawnid + " at: " + geox + " : " + geoy);
			return (short)zmin;
		}
		return temph;
	}
	
	/**
	 * @param x
	 * @param y
	 * @param z
	 * @param tx
	 * @param ty
	 * @param tz
	 * @return targetZ coordinate if char can move to (targetX, targetY) <br>
	 *         Integer.MIN_VALUE if char can NOT move to (targetX, targetY)
	 */
	private int nCanMoveNext(int sourceX, int sourceY, int sourceZ, int targetX, int targetY, int instanceId)
	{
		if (nGetNSWE(targetX, targetY, sourceZ, instanceId) == NSWE_NONE)
			return Integer.MIN_VALUE;
		
		short region = getRegionOffset(sourceX, sourceY);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return sourceZ;
		
		GeoCell.Read read = nearest(regionGeo, sourceX, sourceY, region, sourceZ);
		if (read.broken)
		{
			if (read.type == MULTILEVEL)
				_log.warn("Broken geofile (case3), region: " + region + " - invalid layer count: " + read.layers
						+ " at: " + sourceX + " " + sourceY);
			return sourceZ;
		}
		if (read.type == FLAT)
			return read.height;
		
		short nswe = getInstanceNSWE(instanceId, read.nswe, region, read.fileIndex);
		return checkNSWE(nswe, sourceX, sourceY, targetX, targetY) ? read.height : Integer.MIN_VALUE;
	}
	
	/**
	 * @param x
	 * @param y
	 * @param z
	 * @param inc_x
	 * @param inc_y
	 * @param tz
	 * @return True if Char can see target
	 */
	private boolean
			nLOS(int x, int y, int z, int inc_x, int inc_y, double inc_z, int tz, boolean debug, int instanceId)
	{
		short region = getRegionOffset(x, y);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return true;
		
		GeoCell.Read read = sight(regionGeo, x, y, region, z);
		if (read.broken)
		{
			if (read.type != MULTILEVEL)
				return true;
			_log.warn("Broken geofile (case4), region: " + region + " - invalid layer count: " + read.layers + " at: "
					+ x + " " + y);
			return false;
		}
		
		switch (read.type)
		{
			case FLAT:
				return (z > read.height) ? (inc_z > read.height) : (inc_z < read.height);
				
			case COMPLEX:
			{
				short nswe = getInstanceNSWE(instanceId, read.nswe, region, read.fileIndex);
				return !checkNSWE(nswe, x, y, x + inc_x, y + inc_y)
						? z >= nGetUpperHeight(x + inc_x, y + inc_y, read.height) : true;
			}
			
			default:
			{
				short nswe = getInstanceNSWE(instanceId, read.nswe, region, read.fileIndex);
				
				// Check if LOS goes under a layer/floor
				// clearly under layer but not too much under
				// lowerheight here only for geodata bug checking, layers very close? maybe could be removed
				if ((z - read.upper) < -10 && (z - read.upper) > inc_z - 10 && (z - read.lower) > 40)
					return false;
				
				// a probable wall: there's a movement block and layers above, so check one step further for the height there
				return !checkNSWE(nswe, x, y, x + inc_x, y + inc_y)
						? z >= nGetUpperHeight(x + inc_x, y + inc_y, read.lower) : true;
			}
		}
	}
	
	/**
	 * @param x
	 * @param y
	 * @param z
	 * @param instanceId
	 * @return NSWE: 0-15
	 */
	private short nGetNSWE(int x, int y, int z, int instanceId)
	{
		short region = getRegionOffset(x, y);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return NSWE_ALL;
		
		GeoCell.Read read = nearest(regionGeo, x, y, region, z);
		if (read.broken)
		{
			if (read.type != MULTILEVEL)
				return getInstanceNSWE(instanceId, NSWE_NONE, region, getIndex(x, y, regionGeo));
			_log.warn("Broken geofile (case5), region: " + region + " - invalid layer count: " + read.layers + " at: "
					+ x + " " + y);
			return NSWE_ALL;
		}
		if (read.type == FLAT)
			return NSWE_ALL;
		
		return getInstanceNSWE(instanceId, read.nswe, region, read.fileIndex);
	}
	
	/**
	 * @param n
	 * @return NSWE: 0-15
	 */
	@Override
	public Node[] getNeighbors(Node n, int instanceId)
	{
		Node newNode;
		int x = n.getNodeX();
		int y = n.getNodeY();
		int parentdirection = 0;
		if (n.getParent() != null) // check for not adding parent again
		{
			if (n.getParent().getNodeX() > x)
				parentdirection = 1;
			if (n.getParent().getNodeX() < x)
				parentdirection = -1;
			if (n.getParent().getNodeY() > y)
				parentdirection = 2;
			if (n.getParent().getNodeY() < y)
				parentdirection = -2;
		}
		short z = n.getZ();
		short region = getRegionOffset(x, y);
		Region regionGeo = _regions.get(region);
		if (regionGeo == null)
			return null;
		
		final Node[] Neighbors = new Node[4];
		int arrayIndex = 0;
		
		GeoCell.Read read = nearest(regionGeo, x, y, region, z);
		if (read.broken)
		{
			if (read.type != MULTILEVEL)
				return L2Arrays.compact(Neighbors);
			_log.warn("Broken geofile (case5), region: " + region + " - invalid layer count: " + read.layers + " at: "
					+ x + " " + y);
			return null;
		}
		
		// A flat cell is open on every side and takes no door, so it never stops at a parent.
		short nswe = read.type == FLAT ? NSWE_ALL : getInstanceNSWE(instanceId, read.nswe, region, read.fileIndex);
		short height = read.height;
		n.setZ(height);
		
		// no node with a block will be used
		if (nswe != NSWE_ALL && parentdirection != 0)
			return null;
		
		if (parentdirection != 1 && checkNSWE(nswe, x, y, x + 1, y))
		{
			newNode = CellPathFinding.getInstance().readNode(x + 1, y, height);
			Neighbors[arrayIndex++] = newNode;
		}
		if (parentdirection != 2 && checkNSWE(nswe, x, y, x, y + 1))
		{
			newNode = CellPathFinding.getInstance().readNode(x, y + 1, height);
			Neighbors[arrayIndex++] = newNode;
		}
		if (parentdirection != -2 && checkNSWE(nswe, x, y, x, y - 1))
		{
			newNode = CellPathFinding.getInstance().readNode(x, y - 1, height);
			Neighbors[arrayIndex++] = newNode;
		}
		if (parentdirection != -1 && checkNSWE(nswe, x, y, x - 1, y))
		{
			newNode = CellPathFinding.getInstance().readNode(x - 1, y, height);
			Neighbors[arrayIndex++] = newNode;
		}
		
		return L2Arrays.compact(Neighbors);
	}
	

	/**
	 * @param NSWE
	 * @param x
	 * @param y
	 * @param tx
	 * @param ty
	 * @return True if NSWE dont block given direction
	 */
	private boolean checkNSWE(short NSWE, int x, int y, int tx, int ty)
	{
		if (NSWE == NSWE_ALL)
			return true;
		
		if (tx > x)
		{
			if ((NSWE & EAST) == 0)
				return false;
		}
		else if (tx < x)
		{
			if ((NSWE & WEST) == 0)
				return false;
		}
		if (ty > y)
		{
			if ((NSWE & SOUTH) == 0)
				return false;
		}
		else if (ty < y)
		{
			if ((NSWE & NORTH) == 0)
				return false;
		}
		return true;
	}
	
	private int getIndex(int x, int y, Region region)
	{
		int blockX = getBlock(x);
		int blockY = getBlock(y);
		
		final int[] tmp = region.blocks;
		// geodata without index - it is just empty so index can be calculated on the fly
		if (tmp == null)
			return ((blockX << 8) + blockY) * 3;
		// get index for current block of current geodata region
		else
			return tmp[(blockX << 8) + blockY];
	}
	
	private GeoCell.Read nearest(Region region, int geox, int geoy, short regionOffset, int z)
	{
		return GeoCell.nearest(region.geo, getIndex(geox, geoy, region), getCell(geox), getCell(geoy), region.multi,
				region.offsets, GeoCell.blockNumber(geox, geoy), z);
	}
	
	private GeoCell.Read upper(Region region, int geox, int geoy, short regionOffset, int z)
	{
		return GeoCell.upper(region.geo, getIndex(geox, geoy, region), getCell(geox), getCell(geoy), region.multi,
				region.offsets, GeoCell.blockNumber(geox, geoy), z);
	}
	
	private GeoCell.Read sight(Region region, int geox, int geoy, short regionOffset, int z)
	{
		return GeoCell.sight(region.geo, getIndex(geox, geoy, region), getCell(geox), getCell(geoy), region.multi,
				region.offsets, GeoCell.blockNumber(geox, geoy), z);
	}
}
