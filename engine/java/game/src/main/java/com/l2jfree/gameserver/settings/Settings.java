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

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;

/**
 * What the operator configured. A value never changes: loading a file replaces the whole object, so a reader that keeps
 * it sees the values of one load.
 */
public record Settings(VitalitySettings vitality, ClanHallSettings clanHall, CastleSettings castle)
{
	/** The settings the world runs on now. */
	public static Settings current()
	{
		return WorldServices.settings();
	}
	
	/** The defaults of every key, as a start with empty files has them. */
	public static Settings defaults()
	{
		L2Properties empty = new L2Properties().setLog(false);
		return new Settings(VitalitySettings.from(empty), ClanHallSettings.from(empty), CastleSettings.from(empty));
	}
	
	public Settings withVitality(VitalitySettings value)
	{
		return new Settings(value, clanHall, castle);
	}
	
	public Settings withClanHall(ClanHallSettings value)
	{
		return new Settings(vitality, value, castle);
	}
	
	public Settings withCastle(CastleSettings value)
	{
		return new Settings(vitality, clanHall, value);
	}
}
