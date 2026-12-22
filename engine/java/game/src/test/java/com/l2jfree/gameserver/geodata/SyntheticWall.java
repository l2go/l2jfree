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

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.GeodataSettings;

/**
 * Synthetic geodata for a scenario: region 20_18, which starts at world (0, 0), is flat but for one wall that runs north
 * to south, one geo cell thick. It is not world data.
 */
public final class SyntheticWall
{
	/** The height of the flat ground. */
	public static final int GROUND = 1000;
	
	/** The world x of the west side of the wall. */
	public static final int WEST_SIDE = 68 * 16;
	
	private static final int WALL_BLOCK = 8;
	private static final int WALL_CELL = 4;
	
	private SyntheticWall()
	{
	}
	
	/** Switches the geodata of the current world on, with the wall written under {@code root}. */
	public static void install(Path root) throws IOException
	{
		final ByteBuffer region = ByteBuffer.allocate(400_000).order(ByteOrder.LITTLE_ENDIAN);
		for (int block = 0; block < 65536; block++)
		{
			if (block >> 8 == WALL_BLOCK)
			{
				region.put((byte)1);
				for (int cell = 0; cell < 64; cell++)
					region.putShort((short)((GROUND << 1) | (cell >> 3 == WALL_CELL ? 0 : 15)));
			}
			else
				region.put((byte)0).putShort((short)GROUND);
		}
		
		final Path directory = Files.createDirectories(root.resolve("data/geodata"));
		final byte[] bytes = new byte[region.position()];
		region.flip().get(bytes);
		Files.write(directory.resolve("20_18.l2j"), bytes);
		Files.write(directory.resolve("geo_index.txt"), "20_18\n".getBytes(StandardCharsets.US_ASCII));
		
		final L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GeoData", "1");
		WorldServices.publish(settings -> settings.withGeodata(GeodataSettings.from(properties)));
		WorldServices.current().replace(GeoEngine.class, new GeoEngine(root.toFile()));
	}
}
