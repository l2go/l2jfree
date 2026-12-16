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
package com.l2jfree.loginserver.admission;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.contract.ServerStatus;
import com.l2jfree.contract.WorldStatus;

class WorldAccessTest
{
	private static final int GM_MIN = 100;
	private static final int PLAYER = 0;
	private static final int GM = 100;
	
	private static WorldStatus world(ServerStatus status, int ageLimit)
	{
		return new WorldStatus(1, status, 7777, 0, 100, ageLimit, false, false, false, false, false, false);
	}
	
	private static WorldStatus world(int online, int max)
	{
		return new WorldStatus(1, ServerStatus.STATUS_AUTO, 7777, online, max, 0, false, false, false, false, false,
				false);
	}
	
	@Test
	@DisplayName("a world that is down is under maintenance for everyone, game masters included")
	void downWorldIsUnderMaintenance()
	{
		WorldStatus down = world(ServerStatus.STATUS_DOWN, 0);
		
		assertThat(WorldAccess.decide(down, 30, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.UnderMaintenance());
		assertThat(WorldAccess.decide(down, 30, GM, GM_MIN)).isEqualTo(new WorldAdmission.UnderMaintenance());
	}
	
	@Test
	@DisplayName("a GM-only world refuses a player and admits a game master")
	void gmOnlyWorld()
	{
		WorldStatus gmOnly = world(ServerStatus.STATUS_GM_ONLY, 0);
		
		assertThat(WorldAccess.decide(gmOnly, 30, GM_MIN - 1, GM_MIN)).isEqualTo(new WorldAdmission.UnderMaintenance());
		assertThat(WorldAccess.decide(gmOnly, 30, GM_MIN, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
	}
	
	@Test
	@DisplayName("an account younger than the age limit is refused and one at the limit is admitted")
	void ageLimit()
	{
		WorldStatus adults = world(ServerStatus.STATUS_AUTO, 18);
		
		assertThat(WorldAccess.decide(adults, 17, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.TooYoung(17, 18));
		assertThat(WorldAccess.decide(adults, 18, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
		assertThat(WorldAccess.decide(adults, 40, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
	}
	
	@Test
	@DisplayName("an open world with no age limit admits everyone")
	void openWorld()
	{
		WorldStatus open = world(ServerStatus.STATUS_AUTO, 0);
		
		assertThat(WorldAccess.decide(open, 0, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
	}
	
	@Test
	@DisplayName("a full world refuses a player and admits a game master")
	void fullWorld()
	{
		WorldStatus full = world(100, 100);
		
		assertThat(WorldAccess.decide(full, 30, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.Full());
		assertThat(WorldAccess.decide(full, 30, GM, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
	}
	
	@Test
	@DisplayName("a world with a free place admits a player")
	void freePlace()
	{
		assertThat(WorldAccess.decide(world(99, 100), 30, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.Admitted());
	}
	
	@Test
	@DisplayName("a world that is down answers maintenance before it answers full or too young")
	void maintenanceComesFirst()
	{
		WorldStatus down = new WorldStatus(1, ServerStatus.STATUS_DOWN, 7777, 100, 100, 18, false, false, false, false,
				false, false);
		
		assertThat(WorldAccess.decide(down, 10, PLAYER, GM_MIN)).isEqualTo(new WorldAdmission.UnderMaintenance());
	}
}
