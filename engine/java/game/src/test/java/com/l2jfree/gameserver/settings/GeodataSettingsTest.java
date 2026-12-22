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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class GeodataSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("GeoData", "1001");
		GeodataSettings settings = GeodataSettings.from(properties);
		assertThat(settings.geoData()).isEqualTo(1001);
	}

	@Test
	@DisplayName("CellPathFinding is read, and only CellPathFinding")
	void readsCellPathFinding()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CellPathFinding", "True");
		GeodataSettings expected = GeodataSettings.from(new L2Properties().setLog(false));
		GeodataSettings actual = GeodataSettings.from(properties);
		assertThat(actual.cellPathFinding()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ForceGeoData is read, and only ForceGeoData")
	void readsForceGeoData()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ForceGeoData", "False");
		GeodataSettings expected = GeodataSettings.from(new L2Properties().setLog(false));
		GeodataSettings actual = GeodataSettings.from(properties);
		assertThat(actual.forceGeoData()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("DebugDoorGeodata is read, and only DebugDoorGeodata")
	void readsDebugDoorGeodata()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("DebugDoorGeodata", "True");
		GeodataSettings expected = GeodataSettings.from(new L2Properties().setLog(false));
		GeodataSettings actual = GeodataSettings.from(properties);
		assertThat(actual.debugDoorGeodata()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
