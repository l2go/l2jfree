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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.config.L2Properties;

/** The access level of each admin command, from {@code command-privileges.properties}, in the order read. */
public record CommandPrivilegeSettings(Map<String, Integer> levels)
{
	private static final Logger _log = LoggerFactory.getLogger(CommandPrivilegeSettings.class);
	
	public CommandPrivilegeSettings
	{
		levels = Collections.unmodifiableMap(new LinkedHashMap<>(levels));
	}
	
	public static CommandPrivilegeSettings none()
	{
		return new CommandPrivilegeSettings(Map.of());
	}
	
	/** A level that is not a number is logged and replaced by the level of a GM. */
	public static CommandPrivilegeSettings from(L2Properties properties, int gmAccessLevel)
	{
		Map<String, Integer> levels = new LinkedHashMap<>();
		for (Map.Entry<Object, Object> entry : properties.entrySet())
		{
			String command = String.valueOf(entry.getKey());
			int level = gmAccessLevel;
			try
			{
				level = Integer.parseInt(String.valueOf(entry.getValue()).trim());
			}
			catch (NumberFormatException e)
			{
				_log.warn("Failed to parse command \"" + command + "\"!", e);
			}
			levels.put(command, level);
		}
		return new CommandPrivilegeSettings(levels);
	}
}
