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

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The templates the names of characters, pets, clans and titles have to match. */
public final class NamePattern
{
	private static final Logger _log = LoggerFactory.getLogger(NamePattern.class);
	
	private NamePattern()
	{
	}
	
	/** The pattern of the value; one that does not compile is logged and replaced by the fallback. */
	public static Pattern of(String value, String fallback)
	{
		try
		{
			return Pattern.compile(value);
		}
		catch (PatternSyntaxException e)
		{
			_log.warn("Name pattern is wrong: " + value, e);
			return Pattern.compile(fallback);
		}
	}
}
