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

import com.l2jfree.contract.ServerStatus;
import com.l2jfree.contract.WorldStatus;

/**
 * The rules that decide whether an account may choose the world, from the state of the world alone. The rules
 * hold no state, so a unit test can run them without a login module.
 */
public final class WorldAccess
{
	private WorldAccess()
	{
	}
	
	/**
	 * @param status the state of the world
	 * @param age    the age of the account in years
	 * @param access the access level of the account
	 * @param gmMin  the lowest access level of a game master
	 * @return {@link WorldAdmission.UnderMaintenance} when the world is down, or when it admits game masters only and
	 *         the account is not one; {@link WorldAdmission.TooYoung} when the account is younger than the age limit;
	 *         {@link WorldAdmission.Full} when the world has no free place, a game master always gets in;
	 *         {@link WorldAdmission.Admitted} otherwise
	 */
	public static WorldAdmission decide(WorldStatus status, int age, int access, int gmMin)
	{
		if (!status.online())
			return new WorldAdmission.UnderMaintenance();
		
		if (status.status() == ServerStatus.STATUS_GM_ONLY && access < gmMin)
			return new WorldAdmission.UnderMaintenance();
		
		if (age < status.ageLimit())
			return new WorldAdmission.TooYoung(age, status.ageLimit());
		
		if (status.onlinePlayers() >= status.maxPlayers() && access < gmMin)
			return new WorldAdmission.Full();
		
		return new WorldAdmission.Admitted();
	}
}
