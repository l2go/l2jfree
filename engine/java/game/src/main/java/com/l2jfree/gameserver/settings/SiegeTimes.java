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
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What the leader of a castle may choose of the time of its siege: the parts ({@code day}, {@code hour},
 * {@code minute}) and the hours, the afternoon ones counted from noon.
 */
public record SiegeTimes(Set<String> choices, Set<Integer> morning, Set<Integer> afternoon)
{
	private static final Logger _log = LoggerFactory.getLogger(SiegeTimes.class);
	
	/** What the lists name that is no part and no hour is logged and left out; {@code hour} needs an hour. */
	public static SiegeTimes parse(String parts, String hours)
	{
		Set<String> choices = new LinkedHashSet<>();
		for (String part : parts.split(","))
		{
			if (part.isEmpty())
				continue;
			if (part.equalsIgnoreCase("day") || part.equalsIgnoreCase("hour") || part.equalsIgnoreCase("minute"))
				choices.add(part.toLowerCase(Locale.ROOT));
			else
				_log.warn("[CLSetSiegeTimeList]: invalid config property -> CLSetSiegeTimeList \"" + part + "\"");
		}
		
		Set<Integer> morning = new LinkedHashSet<>();
		Set<Integer> afternoon = new LinkedHashSet<>();
		if (choices.contains("hour"))
		{
			for (String text : hours.split(","))
			{
				if (text.isEmpty())
					continue;
				int hour = Integer.parseInt(text);
				if (hour > 23 || hour < 0)
					_log.warn("[SiegeHourList]: invalid config property -> SiegeHourList \"" + text + "\"");
				else if (hour < 12)
					morning.add(hour);
				else
					afternoon.add(hour - 12);
			}
			if (morning.isEmpty() && afternoon.isEmpty())
			{
				_log.warn("[SiegeHourList]: invalid config property -> SiegeHourList is empty");
				choices.remove("hour");
			}
		}
		return new SiegeTimes(Collections.unmodifiableSet(choices), Collections.unmodifiableSet(morning),
				Collections.unmodifiableSet(afternoon));
	}
}
