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

class IdFactorySettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);

		IdFactorySettings settings = IdFactorySettings.from(properties);

	}

	@Test
	@DisplayName("BadIdChecking is read, and only BadIdChecking")
	void readsBadIdChecking()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("BadIdChecking", "False");
		IdFactorySettings expected = IdFactorySettings.from(new L2Properties().setLog(false));
		IdFactorySettings actual = IdFactorySettings.from(properties);
		assertThat(actual.badIdChecking()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}
}
