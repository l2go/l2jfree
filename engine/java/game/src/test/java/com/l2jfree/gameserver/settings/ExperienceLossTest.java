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

class ExperienceLossTest
{
	@Test
	@DisplayName("a range sets its levels and leaves the others at one percent")
	void ranges()
	{
		ExperienceLoss loss = ExperienceLoss.parse("0,39-7.0;76,76-2.5");
		
		assertThat(loss.percentAt(0)).isEqualTo(7.0);
		assertThat(loss.percentAt(39)).isEqualTo(7.0);
		assertThat(loss.percentAt(40)).isEqualTo(1.0);
		assertThat(loss.percentAt(76)).isEqualTo(2.5);
	}
	
	@Test
	@DisplayName("a broken entry keeps the ranges read before it")
	void brokenEntry()
	{
		ExperienceLoss loss = ExperienceLoss.parse("0,39-7.0;forty;76,76-2.5");
		
		assertThat(loss.percentAt(39)).isEqualTo(7.0);
		assertThat(loss.percentAt(76)).isEqualTo(1.0);
	}
}
