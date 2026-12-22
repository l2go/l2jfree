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
import com.l2jfree.gameserver.network.packets.server.TradeOtherAdd;
import com.l2jfree.gameserver.network.packets.server.TradeOwnAdd;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet that is sent by the client when you are adding an item
 * to the trade window.
 */
public record AddTradeItem(int tradeId, int objectId, long count)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static AddTradeItem read(PacketReader in)
	{
		int tradeId = in.readD();
		int objectId = in.readD();
		long count = in.readQ();
		return new AddTradeItem(tradeId, objectId, count);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			player.cancelActiveTrade();
			return;
		}
		
		TradeList trade = player.getActiveTradeList();
		if (trade == null)
		{
			_log.warn("Character: " + player.getName() + " requested item:" + objectId
					+ " add without active tradelist:" + tradeId);
			session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
			return;
		}
		
		L2Player partner = trade.getPartner();
		if (partner == null || L2World.getInstance().getPlayer(partner.getObjectId()) == null
				|| partner.getActiveTradeList() == null)
		{
			// Trade partner not found, cancel trade
			if (trade.getPartner() != null)
				_log.warn("Character:" + player.getName() + " requested invalid trade object: " + objectId);
			session.fail(SystemMessageId.TARGET_IS_NOT_FOUND_IN_THE_GAME);
			player.cancelActiveTrade();
			return;
		}
		
		if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			trade.getPartner().sendPacket(SystemMessageId.CANT_TRADE_WITH_TARGET);
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			player.cancelActiveTrade();
			return;
		}
		
		if (trade.isConfirmed() || trade.getPartner().getActiveTradeList().isConfirmed())
		{
			session.fail(SystemMessageId.CANNOT_ADJUST_ITEMS_AFTER_TRADE_CONFIRMED);
			return;
		}
		
		if (!player.validateItemManipulation(objectId, "trade") && !player.isGM())
		{
			session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
			return;
		}
		
		final TradeList.TradeItem item = trade.addItem(objectId, count);
		if (item != null)
		{
			session.send(new TradeOwnAdd(item));
			trade.getPartner().sendPacket(new TradeOtherAdd(item));
		}
		
		session.actionFailed();
	}
}
