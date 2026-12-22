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
package com.l2jfree.gameserver.network.packets.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.TradeList;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class ...
 * 
 */
public record TradeDone(int response)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static TradeDone read(PacketReader in)
	{
		int response = in.readD();
		return new TradeDone(response);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			player.cancelActiveTrade();
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		TradeList trade = player.getActiveTradeList();
		if (trade == null)
		{
			if (_log.isDebugEnabled())
				_log.warn("player.getTradeList == null in " + getType() + " for player " + player.getName());
			session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
			return;
		}
		if (trade.isLocked())
			return;
		
		if (response == 1)
		{
			if (trade.getPartner() == null || L2World.getInstance().getPlayer(trade.getPartner().getObjectId()) == null)
			{
				// Trade partner not found, cancel trade
				player.cancelActiveTrade();
				session.fail(SystemMessageId.TARGET_IS_NOT_FOUND_IN_THE_GAME);
				return;
			}
			
			if (trade.getOwner().getActiveEnchantItem() != null || trade.getPartner().getActiveEnchantItem() != null)
			{
				session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
				return;
			}
			
			if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
			{
				player.cancelActiveTrade();
				session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
				return;
			}
			
			if (!player.isSameInstance(trade.getPartner()))
			{
				player.cancelActiveTrade();
				session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
				return;
			}
			
			trade.confirm();
		}
		else
			player.cancelActiveTrade();
		
		session.actionFailed();
	}
}
