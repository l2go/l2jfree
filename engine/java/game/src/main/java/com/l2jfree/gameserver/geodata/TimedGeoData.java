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

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2DoorInstance;
import com.l2jfree.gameserver.geodata.pathfinding.Node;
import com.l2jfree.gameserver.model.Location;
import com.l2jfree.gameserver.util.WorldTimings;
import com.l2jfree.tools.geometry.Point3D;

/** Measurement branch only, not for main: the geodata engine, with the time of its reads counted. */
final class TimedGeoData extends GeoData
{
	private final GeoData _real;
	
	TimedGeoData(GeoData real)
	{
		_real = real;
	}
	
	@Override
	public short getHeight(int x, int y, int z)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.getHeight(x, y, z);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "getHeight");
		}
	}
	
	@Override
	public short getSpawnHeight(int x, int y, int zmin, int zmax, int spawnid)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.getSpawnHeight(x, y, zmin, zmax, spawnid);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "getSpawnHeight");
		}
	}
	
	@Override
	public boolean canSeeTarget(L2Object cha, L2Object target)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.canSeeTarget(cha, target);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "canSeeTarget");
		}
	}
	
	@Override
	public boolean canSeeTarget(L2Object cha, Point3D worldPosition)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.canSeeTarget(cha, worldPosition);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "canSeeTarget");
		}
	}
	
	@Override
	public boolean canSeeTarget(int x, int y, int z, int tx, int ty, int tz, int instanceId)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.canSeeTarget(x, y, z, tx, ty, tz, instanceId);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "canSeeTarget");
		}
	}
	
	@Override
	public short getNSWE(int x, int y, int z, int instanceId)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.getNSWE(x, y, z, instanceId);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "getNSWE");
		}
	}
	
	@Override
	public Location moveCheck(int x, int y, int z, int tx, int ty, int tz, int instanceId)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.moveCheck(x, y, z, tx, ty, tz, instanceId);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "moveCheck");
		}
	}
	
	@Override
	public boolean canMoveFromToTarget(int x, int y, int z, int tx, int ty, int tz, int instanceId)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.canMoveFromToTarget(x, y, z, tx, ty, tz, instanceId);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "canMoveFromToTarget");
		}
	}
	
	@Override
	public Node[] getNeighbors(Node n, int instanceId)
	{
		final long t = WorldTimings.begin(WorldTimings.GEODATA);
		try
		{
			return _real.getNeighbors(n, instanceId);
		}
		finally
		{
			WorldTimings.end(WorldTimings.GEODATA, t, "getNeighbors");
		}
	}
	
	@Override
	public void deleteInstanceGeodata(int instanceId)
	{
		_real.deleteInstanceGeodata(instanceId);
	}
	
	@Override
	public void setDoorGeodataOpen(L2DoorInstance door, boolean open)
	{
		_real.setDoorGeodataOpen(door, open);
	}
	
	@Override
	public void initDoorGeodata(L2DoorInstance door)
	{
		_real.initDoorGeodata(door);
	}
	
	@Override
	public short getType(int x, int y)
	{
		return _real.getType(x, y);
	}
	
	@Override
	public String geoPosition(int x, int y)
	{
		return _real.geoPosition(x, y);
	}
	
	@Override
	public boolean canSeeTargetDebug(L2Player gm, L2Object target)
	{
		return _real.canSeeTargetDebug(gm, target);
	}
	
	@Override
	public void addGeoDataBug(L2Player gm, String comment)
	{
		_real.addGeoDataBug(gm, comment);
	}
	
	@Override
	public void unloadGeodata(byte rx, byte ry)
	{
		_real.unloadGeodata(rx, ry);
	}
	
	@Override
	public boolean loadGeodataFile(byte rx, byte ry)
	{
		return _real.loadGeodataFile(rx, ry);
	}
	
	@Override
	public boolean hasGeo(int x, int y)
	{
		return _real.hasGeo(x, y);
	}
}
