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

import com.l2jfree.gameserver.settings.Settings;

/** The reward rates of {@code rates.properties} that quest scripts apply. */
public final class Rates
{
	private Rates()
	{
	}
	
	public static float dropAdena()
	{
		return Settings.current().rates().rateDropAdena();
	}
	
	public static float dropQuest()
	{
		return Settings.current().rates().rateDropQuest();
	}
	
	public static float questRewardItems()
	{
		return Settings.current().rates().rateQuestsRewardItems();
	}
}
