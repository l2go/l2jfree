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
import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.MAX_ADENA;

import com.l2jfree.gameserver.settings.Settings;
import java.util.ArrayList;
import java.util.List;

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2CastleChamberlainInstance;
import com.l2jfree.gameserver.instancemanager.CastleManager;
import com.l2jfree.gameserver.instancemanager.CastleManorManager;
import com.l2jfree.gameserver.instancemanager.CastleManorManager.SeedProduction;
import com.l2jfree.gameserver.model.L2Manor;
import com.l2jfree.gameserver.model.ManorOrderLimits;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.entity.Castle;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * Format: (ch) dd [ddd]
 * @author -Wooden-
 *
 * d - manor id
 * d - size
 * [
 * d - seed id
 * d - sales
 * d - price
 * ]
 * @author l3x
 * 
 */
public record RequestSetSeed(int manorId, Seed[] items)
{
	private static final int BATCH_LENGTH = 20;
	
	public static RequestSetSeed read(PacketReader in)
	{
		Seed[] items = null;
		int manorId = in.readD();
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestSetSeed(manorId, items);
		}
		
		items = new Seed[count];
		for (int i = 0; i < count; i++)
		{
			int itemId = in.readD();
			long sales = in.readQ();
			long price = in.readQ();
			if (itemId < 1 || sales < 0 || price < 0)
			{
				items = null;
				return new RequestSetSeed(manorId, items);
			}
			items[i] = new Seed(itemId, sales, price);
		}
		return new RequestSetSeed(manorId, items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null || player.getClan() == null)
		{
			session.actionFailed();
			return;
		}
		
		// check player privileges
		if (!L2Clan.checkPrivileges(player, L2Clan.CP_CS_MANOR_ADMIN))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		// check castle owner
		Castle currentCastle = CastleManager.getInstance().getCastleById(manorId);
		if (currentCastle.getOwnerId() != player.getClanId())
		{
			session.actionFailed();
			return;
		}
		
		L2Object manager = player.getTarget();
		
		if (!(manager instanceof L2CastleChamberlainInstance))
			manager = player.getLastFolkNPC();
		
		if (!(manager instanceof L2CastleChamberlainInstance))
		{
			session.actionFailed();
			return;
		}
		
		if (((L2CastleChamberlainInstance)manager).getCastle() != currentCastle)
		{
			session.actionFailed();
			return;
		}
		
		if (!player.isInsideRadius(manager, INTERACTION_DISTANCE, true, false))
		{
			session.fail(SystemMessageId.TOO_FAR_FROM_NPC);
			return;
		}
		
		List<SeedProduction> seeds = new ArrayList<SeedProduction>(items.length);
		for (Seed i : items)
		{
			SeedProduction s = i.getSeed(manorId);
			if (s == null)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			seeds.add(s);
		}
		
		CastleManager.getInstance().getCastleById(manorId).setSeedProduction(seeds, CastleManorManager.PERIOD_NEXT);
		if (Settings.current().alt().manorSaveAllActions())
			CastleManager.getInstance().getCastleById(manorId).saveSeedData(CastleManorManager.PERIOD_NEXT);
		
		session.actionFailed();
	}
	
	private static class Seed
	{
		private final int _itemId;
		private final long _sales;
		private final long _price;
		
		public Seed(int id, long s, long p)
		{
			_itemId = id;
			_sales = s;
			_price = p;
		}
		
		public SeedProduction getSeed(int manorId)
		{
			L2Manor manor = L2Manor.getInstance();
			if (!manor.getSeedsForCastle(manorId).contains(_itemId))
				return null;
			if (!ManorOrderLimits.allows(_sales, _price, manor.getSeedSaleLimit(_itemId), manor.getSeedBasicPrice(_itemId),
					MAX_ADENA))
				return null;
			
			return CastleManorManager.getInstance().getNewSeedProduction(_itemId, _sales, _price, _sales);
		}
	}
}
