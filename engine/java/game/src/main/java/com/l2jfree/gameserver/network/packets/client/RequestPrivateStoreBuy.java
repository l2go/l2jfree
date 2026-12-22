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

import static com.l2jfree.gameserver.gameobjects.L2Npc.INTERACTION_DISTANCE;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.TradeList;
import com.l2jfree.gameserver.model.items.ItemRequest;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;
import com.l2jfree.gameserver.util.Util;

/**
 * This class ...
 *
 */
public record RequestPrivateStoreBuy(int storePlayerId, ItemRequest[] items)
{
	private static final int BATCH_LENGTH = 20;
	
	public static RequestPrivateStoreBuy read(PacketReader in)
	{
		ItemRequest[] items = null;
		int storePlayerId = in.readD();
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestPrivateStoreBuy(storePlayerId, items);
		}
		items = new ItemRequest[count];
		
		for (int i = 0; i < count; i++)
		{
			int objectId = in.readD();
			long cnt = in.readQ();
			long price = in.readQ();
			
			if (objectId < 1 || cnt < 1 || price < 0)
			{
				items = null;
				return new RequestPrivateStoreBuy(storePlayerId, items);
			}
			items[i] = new ItemRequest(objectId, cnt, price);
		}
		return new RequestPrivateStoreBuy(storePlayerId, items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		else if (!FloodProtector.tryPerformAction(player, Protected.TRANSACTION))
			return;
		
		if (items == null)
		{
			session.actionFailed();
			return;
		}
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		L2Object object = null;
		
		// Get object from target
		if (player.getTargetId() == storePlayerId)
			object = player.getTarget();
		
		// Get object from world
		if (object == null)
			object = L2World.getInstance().getPlayer(storePlayerId);
		
		if (!(object instanceof L2Player))
		{
			session.fail(SystemMessageId.TARGET_IS_INCORRECT);
			return;
		}
		
		L2Player storePlayer = (L2Player)object;
		
		if (!player.isInsideRadius(storePlayer, INTERACTION_DISTANCE, true, false))
		{
			session.actionFailed();
			return;
		}
		
		if (!player.isSameInstance(storePlayer))
		{
			session.actionFailed();
			return;
		}
		
		if (!(storePlayer.getPrivateStoreType() == L2Player.STORE_PRIVATE_SELL || storePlayer.getPrivateStoreType() == L2Player.STORE_PRIVATE_PACKAGE_SELL))
		{
			session.actionFailed();
			return;
		}
		
		TradeList storeList = storePlayer.getSellList();
		if (storeList == null)
		{
			session.actionFailed();
			return;
		}
		
		if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		
		if (storePlayer.getPrivateStoreType() == L2Player.STORE_PRIVATE_PACKAGE_SELL)
		{
			if (storeList.getItemCount() > items.length)
			{
				String msgErr =
						"[RequestPrivateStoreBuy] player " + session.client().getActiveChar().getName()
								+ " tried to buy less items then sold by package-sell, ban this player for bot-usage!";
				Util.handleIllegalPlayerAction(session.client().getActiveChar(), msgErr, Settings.current().options().defaultPunish());
				return;
			}
		}
		
		if (!storeList.privateStoreBuy(player, items))
		{
			session.actionFailed();
			return;
		}
		
		if (storeList.getItemCount() == 0)
		{
			storePlayer.setPrivateStoreType(L2Player.STORE_PRIVATE_NONE);
			storePlayer.broadcastUserInfo();
		}
		
		session.actionFailed();
	}
}
