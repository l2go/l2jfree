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
package com.l2jfree.gameserver.instancemanager;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.Settings;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.WorldClock;
import com.l2jfree.gameserver.Announcements;
import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.datatables.DoorTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.L2Player.ConditionListenerDependency;
import com.l2jfree.gameserver.instancemanager.hellbound.HellboundManager;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.packets.server.ClientSetTime;
import com.l2jfree.gameserver.persistence.GameClockStore;
import com.l2jfree.gameserver.util.Broadcast;
import com.l2jfree.lang.L2Thread;

public final class GameTimeManager
{
	private static final Logger _log = LoggerFactory.getLogger(GameTimeManager.class);
	
	public static final int TICKS_PER_SECOND = 10;
	public static final int MILLIS_IN_TICK = 1000 / TICKS_PER_SECOND;
	
	public static GameTimeManager getInstance()
	{
		return WorldServices.current().get(GameTimeManager.class, GameTimeManager::new);
	}
	
	private final Calendar _calendar = new GregorianCalendar();
	
	private GameTimeManager()
	{
		final OptionalLong saved = loadData();
		
		if (saved.isPresent())
		{
			_calendar.setTimeInMillis(saved.getAsLong());
		}
		else
		{
			_calendar.set(Calendar.YEAR, 1281);
			_calendar.set(Calendar.MONTH, 5);
			_calendar.set(Calendar.DAY_OF_MONTH, 5);
			_calendar.set(Calendar.HOUR_OF_DAY, 23);
			_calendar.set(Calendar.MINUTE, 45);
			
			saveData();
		}
		
		ThreadPoolManager.getInstance().scheduleAtFixedRate(new MinuteCounter(), 0, 60000 / Settings.current().dateTime().timeMulti());
		
		_log.info("GameTimeController: Initialized.");
	}
	
	private OptionalLong loadData()
	{
		if (!Settings.current().dateTime().saveDate())
			return OptionalLong.empty();
		
		return GameClockStore.load();
	}
	
	private final AtomicBoolean _clockSave = new AtomicBoolean();
	
	private void saveData()
	{
		if (!Settings.current().dateTime().saveDate())
			return;
		
		long millis = _calendar.getTimeInMillis();
		ThreadPoolManager.getInstance().runBackgroundOnce(_clockSave, () -> {
			ThreadPoolManager.enterBackgroundJdbc();
			GameClockStore.save(millis);
		});
	}
	
	private static final SimpleDateFormat FORMAT1 = new SimpleDateFormat("hh:mm a");
	private static final SimpleDateFormat FORMAT2 = new SimpleDateFormat("MM/dd/yyyy hh:mm a");
	
	public String getFormattedGameTime()
	{
		return (Settings.current().dateTime().saveDate() ? FORMAT1 : FORMAT2).format(_calendar.getTime());
	}
	
	public int getGameTime()
	{
		return _calendar.get(Calendar.HOUR_OF_DAY) * 60 + _calendar.get(Calendar.MINUTE);
	}
	
	public boolean isNowNight()
	{
		final int hour = _calendar.get(Calendar.HOUR_OF_DAY);
		
		return hour < Settings.current().dateTime().sunRise() || Settings.current().dateTime().sunSet() <= hour;
	}
	
	private final class MinuteCounter implements Runnable
	{
		@Override
		public void run()
		{
			final boolean isNight = isNowNight();
			
			final int oldHour = _calendar.get(Calendar.HOUR_OF_DAY);
			final int oldDay = _calendar.get(Calendar.DAY_OF_YEAR);
			final int oldYear = _calendar.get(Calendar.YEAR);
			
			_calendar.add(Calendar.MINUTE, 1);
			
			final int newHour = _calendar.get(Calendar.HOUR_OF_DAY);
			
			//check if one hour passed
			if (oldHour != newHour)
			{
				//update time for all players
				Broadcast.toAllOnlinePlayers(ClientSetTime.STATIC_PACKET);
				
				// check for zaken door; a world without that door has nothing to open
				if (newHour == Settings.current().alt().timeInADayOfOpenADoor())
				{
					DoorTable.getInstance().openDoor(21240006);
					
					ThreadPoolManager.getInstance().schedule(new Runnable() {
						@Override
						public void run()
						{
							DoorTable.getInstance().closeDoor(21240006);
						}
					}, Settings.current().alt().timeOfOpeningADoor() * 60 * 1000);
				}
				
				// Blacksmith Shadai
				if (newHour == 0 || newHour == Settings.current().dateTime().sunRise())
				{
					HellboundManager.getInstance().recalculateShadaiSpawn();
				}
				
				//check if night state changed
				if (isNight != isNowNight())
				{
					DayNightSpawnManager.getInstance().notifyChangeMode();
					
					for (L2Player player : L2World.getInstance().getAllPlayers())
						player.refreshConditionListeners(ConditionListenerDependency.GAME_TIME);
				}
				
				final int newDay = _calendar.get(Calendar.DAY_OF_YEAR);
				
				//check if a whole day passed
				if (oldDay != newDay)
				{
					_log.info("An in-game day passed - it's now: " + getFormattedGameTime());
					
					final int newYear = _calendar.get(Calendar.YEAR);
					
					if (oldYear != newYear)
					{
						Announcements.getInstance().announceToAll(
								"A new year has begun, good luck to all in the year " + newYear);
					}
				}
				
				saveData();
			}
		}
	}
	
	public static void stopTimer()
	{
		try
		{
			_timingThread.shutdown();
		}
		catch (InterruptedException e)
		{
			_log.error("stopTimer failed", e);
		}
	}
	
	private static final long _gameStarted = WorldClock.current().millis();
	/** What one world holds of this class. */
	static final class PerWorld
	{
		volatile int _gameTicks;
	}
	
	static PerWorld worldState()
	{
		return WorldServices.current().get(PerWorld.class, PerWorld::new);
	}
	
	public static int getGameTicks()
	{
		return worldState()._gameTicks;
	}
	
	private static final TimingThread _timingThread = new TimingThread();
	
	private static final class TimingThread extends L2Thread
	{
		private TimingThread()
		{
			super("TimingThread", WorldServices.carrier());
			setPriority(Thread.MAX_PRIORITY);
			setDaemon(true);
			
			start();
		}
		
		@Override
		protected void runTurn()
		{
			worldState()._gameTicks = (int)((WorldClock.current().millis() - _gameStarted) / MILLIS_IN_TICK);
		}
		
		@Override
		protected void sleepTurn() throws InterruptedException
		{
			long delay = _gameStarted + (worldState()._gameTicks + 1) * MILLIS_IN_TICK - WorldClock.current().millis();
			
			if (delay > 0)
				Thread.sleep(delay);
		}
	}
}
