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

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The percent of a level's experience that a death takes, per level: `from,to-percent` ranges split by `;`. */
public final class ExperienceLoss
{
	private static final Logger _log = LoggerFactory.getLogger(ExperienceLoss.class);
	
	/** A level that no range names loses this much. */
	private static final double UNNAMED = 1.;
	
	private final double[] _percents;
	
	private ExperienceLoss(double[] percents)
	{
		_percents = percents;
	}
	
	/** A broken entry is reported and ends the reading; the ranges before it stay. */
	public static ExperienceLoss parse(String ranges)
	{
		double[] percents = new double[Byte.MAX_VALUE + 1];
		Arrays.fill(percents, UNNAMED);
		try
		{
			for (String range : ranges.split(";"))
			{
				String[] parts = range.split("-");
				String[] levels = parts[0].split(",");
				double percent = Double.parseDouble(parts[1]);
				for (int level = Integer.parseInt(levels[0]); level <= Integer.parseInt(levels[1]); level++)
					percents[level] = percent;
			}
		}
		catch (NumberFormatException | ArrayIndexOutOfBoundsException e)
		{
			_log.warn("Error while loading Player XP percent lost: " + ranges, e);
		}
		return new ExperienceLoss(percents);
	}
	
	public double percentAt(int level)
	{
		return _percents[level];
	}
}
