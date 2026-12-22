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

import java.util.Map;

import org.junit.jupiter.api.Test;

class SettingValuesTest
{
	@Test
	void classMastersReadTheChangesWithTheirCostsAndRewards()
	{
		ClassMasters masters = ClassMasters.parse("1;[57(100)];[6622(1),57(5)];2;[];[]");
		
		assertThat(masters.isAllowed(1)).isTrue();
		assertThat(masters.isAllowed(2)).isTrue();
		assertThat(masters.isAllowed(3)).isFalse();
		assertThat(masters.getRequireItems(1)).isEqualTo(Map.of(57, 100));
		assertThat(masters.getRewardItems(1)).isEqualTo(Map.of(6622, 1, 57, 5));
		assertThat(masters.getRequireItems(3)).isNull();
		assertThat(masters.getRewardItems(3)).isNull();
	}
	
	@Test
	void falseAllowsNoClassChange()
	{
		assertThat(ClassMasters.parse(" False ").isAllowed(1)).isFalse();
	}
	
	@Test
	void aHitCancelsWhatTheWordSays()
	{
		assertThat(CancelByHit.parse("bow")).isEqualTo(new CancelByHit(true, false));
		assertThat(CancelByHit.parse(" Cast ")).isEqualTo(new CancelByHit(false, true));
		assertThat(CancelByHit.parse("all")).isEqualTo(new CancelByHit(true, true));
		assertThat(CancelByHit.parse("none")).isEqualTo(new CancelByHit(false, false));
	}
	
	@Test
	void aPositiveNumberReplacesZeroAndLessByTheFallback()
	{
		assertThat(Positive.or("7", 50)).isEqualTo(7);
		assertThat(Positive.or("0", 50)).isEqualTo(50);
		assertThat(Positive.or("-3", 50)).isEqualTo(50);
		assertThat(Positive.or(null, 50)).isEqualTo(50);
	}
	
	@Test
	void theSiegeTimesKeepTheNamedPartsAndCountTheAfternoonFromNoon()
	{
		SiegeTimes times = SiegeTimes.parse("day,hour", "9,21");
		
		assertThat(times.choices()).containsExactly("day", "hour");
		assertThat(times.morning()).containsExactly(9);
		assertThat(times.afternoon()).containsExactly(9);
		assertThat(SiegeTimes.parse("hour", "10").choices()).containsExactly("hour");
		assertThat(SiegeTimes.parse("hour", "").choices()).isEmpty();
		assertThat(SiegeTimes.parse("", "").choices()).isEmpty();
	}
}
