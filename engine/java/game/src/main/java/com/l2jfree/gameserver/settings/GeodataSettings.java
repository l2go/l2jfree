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
package com.l2jfree.gameserver.settings;

import com.l2jfree.config.L2Properties;

/** The settings of {@code geodata.properties}. A missing key has the default of {@link #from}. */
public record GeodataSettings(
		int geoData,
		boolean cellPathFinding,
		boolean forceGeoData,
		SpawnHeight geoCorrectZ,
		boolean debugDoorGeodata)
{
	public static GeodataSettings from(L2Properties properties)
	{
		return new GeodataSettings(
				Integer.parseInt(properties.getProperty("GeoData", "0")),
				Boolean.parseBoolean(properties.getProperty("CellPathFinding", "False")),
				Boolean.parseBoolean(properties.getProperty("ForceGeoData", "True")),
				SpawnHeight.parse(properties.getProperty("GeoCorrectZ", "ALL")),
				Boolean.parseBoolean(properties.getProperty("DebugDoorGeodata", "False")));
	}
}
