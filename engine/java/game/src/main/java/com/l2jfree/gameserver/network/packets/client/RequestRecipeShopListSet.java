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

import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.MAX_ADENA;

import com.l2jfree.gameserver.settings.Settings;
import org.apache.commons.lang3.ArrayUtils;

import com.l2jfree.gameserver.datatables.RecipeTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.manufacture.L2ManufactureItem;
import com.l2jfree.gameserver.model.items.manufacture.L2ManufactureList;
import com.l2jfree.gameserver.model.items.recipe.L2RecipeList;
import com.l2jfree.gameserver.model.zone.L2Zone;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.RecipeShopMsg;

/** [C] b2 RequestRecipeShopListSet */
public record RequestRecipeShopListSet(Recipe[] items)
{
	private static final int BATCH_LENGTH = 12;
	
	public static RequestRecipeShopListSet read(PacketReader in)
	{
		Recipe[] items = null;
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestRecipeShopListSet(items);
		}
		
		items = new Recipe[count];
		for (int i = 0; i < count; i++)
		{
			int id = in.readD();
			long cost = in.readQ();
			if (cost < 0)
			{
				items = null;
				return new RequestRecipeShopListSet(items);
			}
			items[i] = new Recipe(id, cost);
		}
		return new RequestRecipeShopListSet(items);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null)
		{
			player.setPrivateStoreType(L2Player.STORE_PRIVATE_NONE);
			player.broadcastUserInfo();
			session.actionFailed();
			return;
		}
		
		if (player.isInDuel())
		{
			session.fail(SystemMessageId.CANT_CRAFT_DURING_COMBAT);
			return;
		}
		
		// Prevents player to start a craft shop inside a nostore zone. By heX1r0
		if (player.isInsideZone(L2Zone.FLAG_NOSTORE))
		{
			session.fail(SystemMessageId.NO_PRIVATE_WORKSHOP_HERE);
			return;
		}
		
		L2ManufactureList createList = new L2ManufactureList();
		
		L2RecipeList[] dwarven = player.getDwarvenRecipeBook();
		L2RecipeList[] common = player.getCommonRecipeBook();
		
		for (Recipe i : items)
		{
			L2RecipeList list = RecipeTable.getInstance().getRecipeList(i.getRecipeId());
			
			if (!ArrayUtils.contains(dwarven, list) && !ArrayUtils.contains(common, list))
			{
				session.fail(SystemMessageId.RECIPE_INCORRECT);
				return;
			}
			
			if (!i.addToList(createList))
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
		}
		
		createList.setStoreName(player.getCreateList() != null ? player.getCreateList().getStoreName() : "");
		player.setCreateList(createList);
		
		player.setPrivateStoreType(L2Player.STORE_PRIVATE_MANUFACTURE);
		player.sitDown();
		player.broadcastUserInfo();
		session.send(new RecipeShopMsg(player));
		player.broadcastPacket(new RecipeShopMsg(player));
		
		session.actionFailed();
	}
	
	private static class Recipe
	{
		private final int _recipeId;
		private final long _cost;
		
		public Recipe(int id, long c)
		{
			_recipeId = id;
			_cost = c;
		}
		
		public boolean addToList(L2ManufactureList list)
		{
			if (_cost > MAX_ADENA)
				return false;
			list.add(new L2ManufactureItem(_recipeId, _cost));
			return true;
		}
		
		public int getRecipeId()
		{
			return _recipeId;
		}
	}
}
