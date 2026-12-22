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

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.network.packets.server.TradeDone;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet sent by the client when a player clicks either "Yes"
 * or "No" in the trade request dialog.
 */
public record AnswerTradeRequest(boolean accepted)
{
	public static AnswerTradeRequest read(PacketReader in)
	{
		boolean accepted = (in.readD() == 1);
		return new AnswerTradeRequest(accepted);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player(), partner = null;
		if (player == null)
			return;
		
		try
		{
			if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
			{
				session.send(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
				return;
			}
			
			partner = player.getActiveRequester();
			if (partner == null || L2World.getInstance().getPlayer(partner.getObjectId()) == null)
			{
				// Trade partner not found, cancel trade
				session.send(TradeDone.CANCELLED);
				session.send(SystemMessageId.TARGET_IS_NOT_FOUND_IN_THE_GAME);
				return;
			}
			
			//possible exploit fix
			if (player.getActiveTradeList() != null)
			{
				partner.sendPacket(new SystemMessage(SystemMessageId.C1_ALREADY_TRADING).addString(player.getName()));
				session.send(SystemMessageId.ALREADY_TRADING);
				return;
			}
			else if (partner.getActiveTradeList() != null)
			{
				partner.sendPacket(SystemMessageId.ALREADY_TRADING);
				session.send(new SystemMessage(SystemMessageId.C1_ALREADY_TRADING).addString(partner.getName()));
				return;
			}
			
			if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
			{
				partner.sendPacket(SystemMessageId.CANT_TRADE_WITH_TARGET);
				session.send(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
				return;
			}
			
			if (accepted && !partner.isRequestExpired())
				player.startTrade(partner);
			else
				partner.sendPacket(new SystemMessage(SystemMessageId.C1_DENIED_TRADE_REQUEST).addString(player
						.getName()));
		}
		finally
		{
			clearRequestStatus(player, partner);
			session.actionFailed();
		}
	}
	
	private final void clearRequestStatus(L2Player player, L2Player partner)
	{
		if (player != null)
			player.setActiveRequester(null);
		if (partner != null)
			partner.onTransactionResponse();
	}
}
