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

/**
 * This class ...
 * 
 */
public record RequestPrivateStoreSell(int storePlayerId, ItemRequest[] items)
{
	private static final int BATCH_LENGTH = 28;
	
	public static RequestPrivateStoreSell read(PacketReader in)
	{
		ItemRequest[] items = null;
		int storePlayerId = in.readD();
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestPrivateStoreSell(storePlayerId, items);
		}
		items = new ItemRequest[count];
		
		for (int i = 0; i < count; i++)
		{
			int objectId = in.readD();
			int itemId = in.readD();
			in.readH(); //TODO: analyse this
			in.readH(); //TODO: analyse this
			long cnt = in.readQ();
			long price = in.readQ();
			
			if (objectId < 1 || itemId < 1 || cnt < 1 || price < 0)
			{
				items = null;
				return new RequestPrivateStoreSell(storePlayerId, items);
			}
			items[i] = new ItemRequest(objectId, itemId, cnt, price);
		}
		return new RequestPrivateStoreSell(storePlayerId, items);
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
		
		if (storePlayer.getPrivateStoreType() != L2Player.STORE_PRIVATE_BUY)
		{
			session.actionFailed();
			return;
		}
		
		TradeList storeList = storePlayer.getBuyList();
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
		
		if (!storeList.privateStoreSell(player, items))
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
