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

class DateTimeSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SunSet", "1002");
		properties.setProperty("SunRise", "1003");
		properties.setProperty("TimeMulti", "1004");
		properties.setProperty("MoveDelay", "1005");
		DateTimeSettings settings = DateTimeSettings.from(properties);
		assertThat(settings.sunSet()).isEqualTo(1002);
		assertThat(settings.sunRise()).isEqualTo(1003);
		assertThat(settings.timeMulti()).isEqualTo(1004);
		assertThat(settings.moveDelay()).isEqualTo(1005);
	}

	@Test
	@DisplayName("SaveDate is read, and only SaveDate")
	void readsSaveDate()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SaveDate", "True");
		DateTimeSettings expected = DateTimeSettings.from(new L2Properties().setLog(false));
		DateTimeSettings actual = DateTimeSettings.from(properties);
		assertThat(actual.saveDate()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
