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
package com.l2jfree.gameserver.network;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.taskmanager.AttackStanceTaskManager;

/**
 * @author NB4L1
 */
public final class Disconnection
{
	private static final Logger _log = LoggerFactory.getLogger(Disconnection.class);
	
	private static final int STORE_ATTEMPTS = 3;
	
	/** How long the packets of a client may keep its disconnect waiting, in milliseconds. */
	private static final long QUEUE_GRACE = 30000;
	
	public static L2Client getClient(L2Client client, L2Player activeChar)
	{
		if (client != null)
			return client;
		
		if (activeChar != null)
			return activeChar.getClient();
		
		return null;
	}
	
	public static L2Player getActiveChar(L2Client client, L2Player activeChar)
	{
		if (activeChar != null)
			return activeChar;
		
		if (client != null)
			return client.getActiveChar();
		
		return null;
	}
	
	private final L2Client _client;
	private final L2Player _activeChar;
	
	public Disconnection(L2Client client)
	{
		this(client, null);
	}
	
	public Disconnection(L2Player activeChar)
	{
		this(null, activeChar);
	}
	
	public Disconnection(L2Client client, L2Player activeChar)
	{
		_client = getClient(client, activeChar);
		_activeChar = getActiveChar(client, activeChar);
		
		if (_client != null)
			_client.setActiveChar(null);
		
		if (_activeChar != null)
			_activeChar.setClient(null);
	}
	
	public Disconnection store()
	{
		try
		{
			// a rolled-back save loses everything since the last one, and nothing saves this player afterwards
			if (_activeChar != null)
			{
				// A character that already left the world is not saved again: storeFinal would report it as unwritten,
				// and the retries below would log a loss that did not happen.
				if (_activeChar.getOnlineState() == L2Player.ONLINE_STATE_DELETED)
					return this;
				
				writeWithRetries(_activeChar.getName(), _activeChar::storeFinal);
			}
		}
		catch (RuntimeException e)
		{
			_log.warn("", e);
		}
		
		return this;
	}
	
	/**
	 * Logout's save without the wait: on the world thread it claims the row and copies the character, a virtual thread
	 * writes the copy, and {@code then} runs on the world thread when the write is over, whether it committed or not.
	 * The world thread does not stand in JDBC while other players wait for its tick. Off the world thread there is
	 * nothing to free, so the save and {@code then} run in place.
	 * <p>
	 * The character stays in the world until {@code then} deletes it, so something may still hit it in the meantime.
	 * The write reads the copy of the character row and the item rows as they are when it reaches them.
	 */
	public void storeThen(Runnable then)
	{
		final ThreadPoolManager pool = ThreadPoolManager.getInstance();
		if (_activeChar == null || !pool.isWorldThread())
		{
			store();
			then.run();
			return;
		}
		
		// A character that already left the world is not saved again, see store().
		BooleanSupplier write = null;
		try
		{
			write = _activeChar.claimFinalSave();
		}
		catch (RuntimeException e)
		{
			_log.warn("", e);
		}
		
		if (write == null)
		{
			then.run();
			return;
		}
		
		writeThen(_activeChar.getName(), write, pool::executeLongRunning, pool::execute, then);
	}
	
	/**
	 * The disconnect of a client from the world thread: saves in the background, then deletes the character and closes
	 * the connection on the world thread.
	 */
	public void defaultSequenceInBackground(boolean toLoginScreen)
	{
		storeThen(() -> {
			deleteMe();
			close(toLoginScreen);
		});
	}
	
	static void writeThen(String name, BooleanSupplier write, Executor background, Executor world, Runnable then)
	{
		final Runnable task = () -> {
			try
			{
				writeWithRetries(name, write);
			}
			catch (RuntimeException e)
			{
				_log.warn("", e);
			}
			finally
			{
				world.execute(then);
			}
		};
		
		try
		{
			background.execute(task);
		}
		catch (RejectedExecutionException e)
		{
			// The pool is closed while the server stops. The claimed row must still be written: do it in place.
			try
			{
				writeWithRetries(name, write);
			}
			catch (RuntimeException failure)
			{
				_log.warn("", failure);
			}
			then.run();
		}
	}
	
	private static boolean writeWithRetries(String name, BooleanSupplier write)
	{
		boolean saved = false;
		for (int attempt = 1; attempt <= STORE_ATTEMPTS && !saved; attempt++)
		{
			saved = write.getAsBoolean();
			if (!saved)
				_log.warn("Saving " + name + " on disconnect failed, attempt " + attempt + " of " + STORE_ATTEMPTS);
		}
		
		if (!saved)
			_log.error("Could not save " + name + " on disconnect: the progress since the last save is lost.");
		
		return saved;
	}
	
	public Disconnection deleteMe()
	{
		try
		{
			if (_activeChar != null)
				_activeChar.deleteMe();
		}
		catch (RuntimeException e)
		{
			_log.warn("", e);
		}
		
		return this;
	}
	
	public Disconnection close(boolean toLoginScreen)
	{
		if (_client != null)
			_client.close(toLoginScreen);
		
		return this;
	}
	
	public void defaultSequence(boolean toLoginScreen)
	{
		store();
		deleteMe();
		close(toLoginScreen);
	}
	
	/** Runs the disconnect on the client's packet queue. With no client, there is no queue to wait for. */
	static void offerToPacketQueue(L2Client client, Runnable work)
	{
		if (client == null)
		{
			work.run();
			return;
		}
		
		client.getPacketQueue().execute(work);
	}
	
	public void onDisconnection()
	{
		if (_activeChar != null)
		{
			// The save and the delete run behind the packets that the client sent before it went away, so that they
			// do not meet a packet that is still changing the inventory. A packet that hangs must not keep the
			// player unsaved: after a grace period the same work is offered to the queue again. That wakes a
			// queue that stopped, and it still runs only after the packet that is in progress, and only once.
			final AtomicBoolean done = new AtomicBoolean();
			final Runnable work = new Runnable() {
				@Override
				public void run()
				{
					if (done.compareAndSet(false, true))
						storeThen(Disconnection.this::deleteMe);
				}
			};
			
			ThreadPoolManager.getInstance().schedule(new Runnable() {
				@Override
				public void run()
				{
					offerToPacketQueue(_client, work);
					if (_client == null)
						return;
					
					ThreadPoolManager.getInstance().schedule(new Runnable() {
						@Override
						public void run()
						{
							offerToPacketQueue(_client, work);
						}
					}, QUEUE_GRACE);
				}
			}, _activeChar.canLogout() ? 0 : AttackStanceTaskManager.COMBAT_TIME);
		}
	}
}
