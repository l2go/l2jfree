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
package com.l2jfree.gameserver.instancemanager;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MercTicketPriceTest
{
	@Test
	@DisplayName("rate 1 leaves a price that a float cannot hold exactly")
	void rateOneKeepsTheExactPrice()
	{
		assertThat(MercTicketManager.ratedPrice(16_777_217L, 1f)).isEqualTo(16_777_217L);
	}

	@Test
	@DisplayName("the rate scales the price and drops the fraction")
	void rateScalesThePrice()
	{
		assertThat(MercTicketManager.ratedPrice(101L, 0.5f)).isEqualTo(50L);
		assertThat(MercTicketManager.ratedPrice(100L, 3f)).isEqualTo(300L);
	}
}
