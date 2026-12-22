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
package com.l2jfree.gameserver;

import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.settings.Settings;

public class OnlinePlayers
{
	private static final class SingletonHolder
	{
		private static final OnlinePlayers INSTANCE = new OnlinePlayers();
	}
	
	public static OnlinePlayers getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	class AnnounceOnline implements Runnable
	{
		@Override
		public void run()
		{
			if (L2World.getInstance().getAllPlayers().size() == 1)
				Announcements.getInstance().announceToAll(
						"There is " + L2World.getInstance().getAllPlayers().size() + " online player.");
			else
				Announcements.getInstance().announceToAll(
						"There are " + L2World.getInstance().getAllPlayers().size() + " online players.");
			ThreadPoolManager.getInstance().schedule(new AnnounceOnline(),
					Settings.current().options().onlinePlayersAnnounceInterval());
		}
	}
	
	private OnlinePlayers()
	{
		ThreadPoolManager.getInstance().schedule(new AnnounceOnline(), Settings.current().options().onlinePlayersAnnounceInterval());
	}
}
