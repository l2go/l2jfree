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

import java.util.function.UnaryOperator;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.Settings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.L2DatabaseFactory;
import com.l2jfree.gameserver.datatables.TradeListTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.instancemanager.CastleManorManager;
import com.l2jfree.gameserver.instancemanager.CursedWeaponsManager;
import com.l2jfree.gameserver.instancemanager.GameTimeManager;
import com.l2jfree.gameserver.instancemanager.GrandBossSpawnManager;
import com.l2jfree.gameserver.instancemanager.ItemsOnGroundManager;
import com.l2jfree.gameserver.instancemanager.MercTicketManager;
import com.l2jfree.gameserver.instancemanager.QuestManager;
import com.l2jfree.gameserver.instancemanager.RaidBossSpawnManager;
import com.l2jfree.gameserver.instancemanager.hellbound.HellboundManager;
import com.l2jfree.gameserver.instancemanager.leaderboards.ArenaManager;
import com.l2jfree.gameserver.instancemanager.leaderboards.FishermanManager;
import com.l2jfree.gameserver.model.olympiad.Olympiad;
import com.l2jfree.gameserver.model.restriction.ObjectRestrictions;
import com.l2jfree.gameserver.model.sevensigns.SevenSigns;
import com.l2jfree.gameserver.model.sevensigns.SevenSignsFestival;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.Disconnection;
import com.l2jfree.gameserver.network.L2ClientSelectorThread;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.taskmanager.SQLQueue;
import com.l2jfree.gameserver.util.OfflineTradeManager;

/**
 * This class provides the functions for shutting down and restarting the server It closes all open clientconnections
 * and saves all data.
 * 
 */
public final class Shutdown extends Thread
{
	public static enum ShutdownMode
	{
		NONE("terminating"),
		SHUTDOWN("shutting down"),
		RESTART("restarting");
		
		private final String _text;
		
		private ShutdownMode(String text)
		{
			_text = text;
		}
		
		private String getText()
		{
			return _text;
		}
	}
	
	private static final Logger _log = LoggerFactory.getLogger(Shutdown.class);
	
	// written by the admin and countdown threads, read by the game threads and by the countdown loop
	private static volatile int _counter = Integer.MAX_VALUE;
	private static volatile ShutdownMode _mode = ShutdownMode.NONE;
	
	private static volatile Shutdown _counterInstance;
	private static volatile Shutdown _hookInstance;
	
	public static synchronized Shutdown getInstance()
	{
		if (_hookInstance == null)
			_hookInstance = new Shutdown();
		
		return _hookInstance;
	}
	
	// the countdown thread and the JVM hook work for the world that asked for them
	private final UnaryOperator<Runnable> _carrier = WorldServices.carrier();
	
	private Shutdown()
	{
	}
	
	@Override
	public void run()
	{
		_carrier.apply(this::perform).run();
	}
	
	private void perform()
	{
		if (this == _counterInstance)
			countdown();
		else if (this == _hookInstance)
			shutdownHook();
	}
	
	private void countdown()
	{
		while (_counter > 0 && this == _counterInstance)
		{
			if (_counter <= 30 || _counter <= 600 && _counter % 60 == 0 || _counter <= 3600 && _counter % 300 == 0)
			{
				SystemMessage sm = new SystemMessage(SystemMessageId.THE_SERVER_WILL_BE_COMING_DOWN_IN_S1_SECONDS);
				Announcements.getInstance().announceToAll(sm.addNumber(_counter));
			}
			
			try
			{
				if (_counter <= 60)
					LoginLink.getInstance().setServerStatusDown();
			}
			catch (Exception e)
			{
				_log.error("countdown failed", e);
			}
			
			_counter--;
			
			try
			{
				Thread.sleep(1000);
			}
			catch (InterruptedException e)
			{
				_log.error("countdown failed", e);
			}
		}
		
		// shutdown aborted
		if (this != _counterInstance)
			return;
		
		// last point where logging is operational :(
		_log.warn("Shutdown countdown is over: " + _mode.getText() + " NOW!");
		
		if (_mode == ShutdownMode.RESTART)
			System.exit(2);
		else
			System.exit(0);
	}
	
	private void shutdownHook()
	{
		// nobody enters while the players are saved: the players that are in stay until their turn
		try
		{
			L2ClientSelectorThread.getInstance().stopAccepting();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		try
		{
			Announcements.getInstance().announceToAll("Server is " + _mode.getText() + " NOW!");
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		OfflineTradeManager.getInstance().store();
		
		for (L2Player player : L2World.getInstance().getAllPlayers())
		{
			try
			{
				new Disconnection(player).defaultSequence(true);
			}
			catch (Throwable t)
			{
				_log.error("shutdownHook failed", t);
			}
		}
		
		// Seven Signs data is now saved along with Festival data.
		if (!SevenSigns.getInstance().isSealValidationPeriod())
			SevenSignsFestival.getInstance().saveFestivalData(false);
		
		// Save restrictions that are apllied to L2Objects
		ObjectRestrictions.getInstance().shutdown();
		// Save Seven Signs data before closing. :)
		SevenSigns.getInstance().saveSevenSignsData(null, true);
		_log.info("SevenSigns: Data saved.");
		RaidBossSpawnManager.getInstance().cleanUp();
		_log.info("RaidBossSpawnManager: All raidboss info saved.");
		GrandBossSpawnManager.getInstance().cleanUp();
		_log.info("GrandBossSpawnManager: All grandboss info saved.");
		_log.info("Saving TradeController data, please wait...");
		TradeListTable.getInstance().dataCountStore();
		_log.info("TradeController: All count Item Saved");
		Olympiad.getInstance().saveOlympiadStatus();
		_log.info("Olympiad System: Data saved!!");
		
		// Save all manor data
		CastleManorManager.getInstance().save();
		
		// Save all global (non-player specific) Quest data that needs to persist after reboot
		QuestManager.getInstance().save();
		
		// Save Arena Data if enabled
		if (Settings.current().funEngines().arenaEnabled())
		{
			ArenaManager.getInstance().stopSaveTask();
			ArenaManager.getInstance().saveData();
		}
		
		// Save Fishing Data if enabled
		if (Settings.current().funEngines().fishermanEnabled())
		{
			FishermanManager.getInstance().stopSaveTask();
			FishermanManager.getInstance().saveData();
		}
		
		// Save Cursed Weapons data before closing.
		CursedWeaponsManager.getInstance().saveData();
		_log.info("CursedWeaponsManager: Data saved.");
		// Save items on ground before closing
		if (Settings.current().options().saveDroppedItem())
		{
			ItemsOnGroundManager.getInstance().saveInDb();
			ItemsOnGroundManager.getInstance().cleanUp();
			_log.info("ItemsOnGroundManager: All items on ground saved.");
		}
		if (MercTicketManager.getInstance().stopSaveTask())
			MercTicketManager.getInstance().saveAll();
		
		HellboundManager.getInstance().saveToDB();
		_log.info("HellboundManager: Current state saved.");
		
		SQLQueue.getInstance().run();
		_log.info("Data saved. All players disconnected, " + _mode.getText() + ".");
		
		try
		{
			Thread.sleep(1000);
		}
		catch (InterruptedException e)
		{
			_log.error("shutdownHook failed", e);
		}
		
		try
		{
			GameTimeManager.stopTimer();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		try
		{
			L2ClientSelectorThread.getInstance().shutdown();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		try
		{
			ThreadPoolManager.getInstance().shutdown();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		// the periodic flush is stopped with the pools: write what a task queued in the meantime
		try
		{
			SQLQueue.getInstance().run();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		try
		{
			L2DatabaseFactory.getInstance().shutdown();
		}
		catch (Throwable t)
		{
			_log.error("shutdownHook failed", t);
		}
		
		
		if (_mode == ShutdownMode.RESTART)
			Runtime.getRuntime().halt(2);
		else
			Runtime.getRuntime().halt(0);
	}
	
	public static void start(String initiator, int seconds, ShutdownMode mode)
	{
		_log.warn(initiator + " issued shutdown command: " + mode.getText() + " in " + seconds + " seconds!");
		
		String msg = "Server is " + mode.getText() + " in " + seconds + " seconds!";
		
		Announcements.getInstance().announceToAll("Attention players!");
		Announcements.getInstance().announceToAll(msg);
		
		_counter = seconds;
		_mode = mode;
		
		_counterInstance = new Shutdown();
		_counterInstance.start();
	}
	
	public static void abort(String initiator)
	{
		_log.warn(initiator + " issued shutdown abort: " + _mode.getText() + " has been stopped!");
		
		String msg = "Server aborts " + _mode.getText() + " and continues normal operation!";
		
		Announcements.getInstance().announceToAll(msg);
		
		_counter = Integer.MAX_VALUE;
		_mode = ShutdownMode.NONE;
		
		_counterInstance = null;
	}
	
	public static void halt(String initiator)
	{
		try
		{
			_log.info(initiator + " issued HALT command: " + _mode.getText() + " has been stopped!");
		}
		finally
		{
			Runtime.getRuntime().halt(2);
		}
	}
	
	public static boolean isActionDisabled(DisableType type)
	{
		return type.isDisabled() && Settings.current().server().safeReboot() && _counterInstance != null
				&& _counter <= Settings.current().server().safeRebootTime();
	}
	
	public static enum DisableType
	{
		ENCHANT,
		TELEPORT,
		CREATEITEM,
		TRANSACTION,
		PC_ITERACTION,
		NPC_ITERACTION;
		
		private boolean isDisabled()
		{
			switch (this)
			{
				case ENCHANT:
					return Settings.current().server().safeRebootDisableEnchant();
				case TELEPORT:
					return Settings.current().server().safeRebootDisableTeleport();
				case CREATEITEM:
					return Settings.current().server().safeRebootDisableCreateItem();
				case TRANSACTION:
					return Settings.current().server().safeRebootDisableTransaction();
				case PC_ITERACTION:
					return Settings.current().server().safeRebootDisablePcIteraction();
				case NPC_ITERACTION:
					return Settings.current().server().safeRebootDisableNpcIteraction();
				default:
					throw new InternalError();
			}
		}
	}
	
	public static boolean isInProgress()
	{
		return _counterInstance != null;
	}
}
