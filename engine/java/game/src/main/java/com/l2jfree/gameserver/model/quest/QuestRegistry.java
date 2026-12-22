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
package com.l2jfree.gameserver.model.quest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.l2jfree.gameserver.WorldServices;

/** The quests of one world and their running timers. */
final class QuestRegistry
{
	final Map<String, List<QuestTimer>> _allEventTimers =
			new ConcurrentHashMap<String, List<QuestTimer>>();
	Map<String, Quest> _allEventsS = new LinkedHashMap<String, Quest>();
	
	static QuestRegistry current()
	{
		return WorldServices.current().get(QuestRegistry.class, QuestRegistry::new);
	}
}
