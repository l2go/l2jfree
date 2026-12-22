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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringTokenizer;

import org.jspecify.annotations.Nullable;

/** The class changes a class master gives, with what each costs and rewards. */
public final class ClassMasters
{
	private final Map<Integer, Map<Integer, Integer>> _claimItems;
	private final Map<Integer, Map<Integer, Integer>> _rewardItems;
	private final Map<Integer, Boolean> _allowedClassChange;
	
	/** The line of {@code ConfigClassMaster}; {@code False} allows no class change. */
	public static ClassMasters parse(String line)
	{
		return new ClassMasters(line.trim().equalsIgnoreCase("False") ? "" : line);
	}
	
	private ClassMasters(String _configLine)
	{
		_claimItems = new LinkedHashMap<Integer, Map<Integer, Integer>>();
		_rewardItems = new LinkedHashMap<Integer, Map<Integer, Integer>>();
		_allowedClassChange = new LinkedHashMap<Integer, Boolean>();
		parseConfigLine(_configLine.trim());
	}
	
	private void parseConfigLine(String _configLine)
	{
		StringTokenizer st = new StringTokenizer(_configLine, ";");
		
		while (st.hasMoreTokens())
		{
			// get allowed class change
			int job = Integer.parseInt(st.nextToken());
			
			_allowedClassChange.put(job, true);
			
			Map<Integer, Integer> _items = new LinkedHashMap<Integer, Integer>();
			// parse items needed for class change
			if (st.hasMoreTokens())
			{
				StringTokenizer st2 = new StringTokenizer(st.nextToken(), "[],");
				
				while (st2.hasMoreTokens())
				{
					StringTokenizer st3 = new StringTokenizer(st2.nextToken(), "()");
					int _itemId = Integer.parseInt(st3.nextToken());
					int _quantity = Integer.parseInt(st3.nextToken());
					_items.put(_itemId, _quantity);
				}
			}
			
			_claimItems.put(job, _items);
			
			_items = new LinkedHashMap<Integer, Integer>();
			// parse gifts after class change
			if (st.hasMoreTokens())
			{
				StringTokenizer st2 = new StringTokenizer(st.nextToken(), "[],");
				
				while (st2.hasMoreTokens())
				{
					StringTokenizer st3 = new StringTokenizer(st2.nextToken(), "()");
					int _itemId = Integer.parseInt(st3.nextToken());
					int _quantity = Integer.parseInt(st3.nextToken());
					_items.put(_itemId, _quantity);
				}
			}
			
			_rewardItems.put(job, _items);
		}
	}
	
	public boolean isAllowed(int job)
	{
		return _allowedClassChange.getOrDefault(job, false);
	}
	
	public @Nullable Map<Integer, Integer> getRewardItems(int job)
	{
		if (_rewardItems.containsKey(job))
			return _rewardItems.get(job);
		
		return null;
	}
	
	public @Nullable Map<Integer, Integer> getRequireItems(int job)
	{
		if (_claimItems.containsKey(job))
			return _claimItems.get(job);
		
		return null;
	}
	
}
