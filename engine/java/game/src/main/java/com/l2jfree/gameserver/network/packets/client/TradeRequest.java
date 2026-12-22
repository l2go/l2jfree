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
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.BlockList;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SendTradeRequest;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.settings.Settings;

/**
 *
 * This class ...
 *
 */
public record TradeRequest(int objectId)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static TradeRequest read(PacketReader in)
	{
		int objectId = in.readD();
		return new TradeRequest(objectId);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		
		L2Object obj = null;
		
		// Get object from target
		if (player.getTargetId() == objectId)
			obj = player.getTarget();
		
		// Get object from world
		if (obj == null)
		{
			obj = L2World.getInstance().getPlayer(objectId);
		}
		
		if (!(obj instanceof L2Player) || obj.getObjectId() == player.getObjectId())
		{
			session.fail(SystemMessageId.TARGET_IS_INCORRECT);
			return;
		}
		
		L2Player partner = (L2Player)obj;
		
		// cant trade with players from other instance except from multivers
		if (!player.isSameInstance(partner))
		{
			session.actionFailed();
			return;
		}
		
		if (partner.isInOlympiadMode() || player.isInOlympiadMode())
		{
			session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
			return;
		}
		
		if (BlockList.isBlocked(partner, player))
		{
			session.fail(new SystemMessage(SystemMessageId.C1_HAS_ADDED_YOU_TO_IGNORE_LIST).addCharName(partner));
			return;
		}
		
		if (player.getDistanceSq(partner) > 22500) // 150
		{
			session.fail(SystemMessageId.TARGET_TOO_FAR);
			return;
		}
		
		// Alt game - Karma punishment
		if (!Settings.current().alt().karmaPlayerCanTrade())
		{
			if (player.getKarma() > 0)
			{
				session.fail(SystemMessageId.TRADE_ATTEMPT_FAILED);
				return;
			}
			else if (partner.getKarma() > 0)
			{
				session.fail(SystemMessageId.CANT_TRADE_WITH_TARGET);
				return;
			}
		}
		
		if (player.getPrivateStoreType() != 0 || partner.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.CANNOT_TRADE_DISCARD_DROP_ITEM_WHILE_IN_SHOPMODE);
			return;
		}
		
		if (player.isProcessingTransaction())
		{
			if (_log.isDebugEnabled())
				_log.debug("already trading with someone");
			session.fail(SystemMessageId.ALREADY_TRADING);
			return;
		}
		
		if (partner.isProcessingRequest() || partner.isProcessingTransaction())
		{
			if (_log.isDebugEnabled())
				_log.debug("transaction already in progress.");
			session.fail(new SystemMessage(SystemMessageId.C1_IS_BUSY_TRY_LATER).addString(partner.getName()));
			return;
		}
		
		if (partner.getTradeRefusal())
		{
			session.fail(SystemMessageId.CANT_TRADE_WITH_TARGET);
			return;
		}
		
		player.onTransactionRequest(partner);
		partner.sendPacket(new SendTradeRequest(player.getObjectId()));
		SystemMessage sm = new SystemMessage(SystemMessageId.REQUEST_C1_FOR_TRADE);
		sm.addString(partner.getName());
		player.sendPacket(sm);
		
		session.actionFailed();
	}
}
