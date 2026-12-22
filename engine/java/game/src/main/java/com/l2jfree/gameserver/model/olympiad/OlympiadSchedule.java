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
package com.l2jfree.gameserver.model.olympiad;

import com.l2jfree.gameserver.settings.Settings;

/** When the olympiad of one world competes and how long its periods last. */
final class OlympiadSchedule
{
	static int compStart()
	{
		return Settings.current().alt().olyStartTime();
	}
	
	static int compMin()
	{
		return Settings.current().alt().olyMin();
	}
	
	static long compPeriod()
	{
		return Settings.current().alt().olyCPeriod();
	}
	
	static long weeklyPeriod()
	{
		return Settings.current().alt().olyWperiod();
	}
	
	static long validationPeriod()
	{
		return Settings.current().alt().olyVperiod();
	}
}
