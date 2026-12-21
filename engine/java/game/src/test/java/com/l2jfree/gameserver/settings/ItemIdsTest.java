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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class ItemIdsTest
{
	@Test
	@DisplayName("a list in any order holds every id of it")
	void anyOrder()
	{
		assertThat(ItemIds.parse("10314, 6656,,8191 ")).containsExactlyInAnyOrder(6656, 8191, 10314);
		assertThat(ItemIds.parse("")).isEmpty();
	}
	
	@Test
	@DisplayName("an entry that is not a number stops the load")
	void notANumber()
	{
		assertThatThrownBy(() -> ItemIds.parse("57,adena")).isInstanceOf(NumberFormatException.class);
	}
	
	@Test
	@DisplayName("an unsorted blacklist of the operator excludes every item it names")
	void unsortedBlacklist()
	{
		L2Properties operator = new L2Properties().setLog(false);
		operator.setProperty("AugmentationBlackList", "10314,6656,8191");
		
		assertThat(EnchantSettings.from(operator).augmentationBlackList()).contains(6656, 8191, 10314);
	}
}
