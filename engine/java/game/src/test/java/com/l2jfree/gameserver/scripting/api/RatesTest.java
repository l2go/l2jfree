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
package com.l2jfree.gameserver.scripting.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.settings.Settings;

class RatesTest
{
	@Test
	@DisplayName("a script reads each rate from its own key of the settings in force")
	void ownKeys()
	{
		Settings before = Settings.current();
		L2Properties operator = new L2Properties().setLog(false);
		operator.setProperty("RateDropAdena", "2");
		operator.setProperty("RateDropQuest", "3");
		operator.setProperty("RateQuestsRewardItems", "4");
		try
		{
			WorldServices.publish(settings -> settings.withRates(RatesSettings.from(operator)));
			
			assertThat(Rates.dropAdena()).isEqualTo(2);
			assertThat(Rates.dropQuest()).isEqualTo(3);
			assertThat(Rates.questRewardItems()).isEqualTo(4);
		}
		finally
		{
			WorldServices.publish(settings -> before);
		}
	}
}
