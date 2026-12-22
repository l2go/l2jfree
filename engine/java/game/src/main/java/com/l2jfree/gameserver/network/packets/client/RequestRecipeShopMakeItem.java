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

import com.l2jfree.gameserver.datatables.RecipeTable;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.util.Util;

/** [C] B6 RequestRecipeShopMakeItem */
public record RequestRecipeShopMakeItem(int id, int recipeId)
{
	//private long _unknown;
	
	/**
	 * packet type id 0xac
	 * format:		cd
	 * @param decrypt
	 */
	public static RequestRecipeShopMakeItem read(PacketReader in)
	{
		int id = in.readD();
		int recipeId = in.readD();
		/*_unknown = */in.readQ();
		return new RequestRecipeShopMakeItem(id, recipeId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Object object = null;
		
		// Get object from target
		if (activeChar.getTargetId() == id)
			object = activeChar.getTarget();
		
		// Get object from world
		if (object == null)
			object = L2World.getInstance().getPlayer(id);
		
		if (!(object instanceof L2Player))
		{
			session.fail(SystemMessageId.TARGET_IS_INCORRECT);
			return;
		}
		
		L2Player manufacturer = (L2Player)object;
		
		if (!activeChar.isSameInstance(manufacturer))
		{
			session.actionFailed();
			return;
		}
		
		if (activeChar.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.PRIVATE_STORE_UNDER_WAY);
			return;
		}
		if (manufacturer.getPrivateStoreType() != 5)
		{
			session.actionFailed();
			return;
		}
		
		if (activeChar.isInCraftMode() || manufacturer.isInCraftMode())
		{
			session.actionFailed();
			return;
		}
		if (manufacturer.isInDuel() || activeChar.isInDuel())
		{
			session.fail(SystemMessageId.CANT_CRAFT_DURING_COMBAT);
			return;
		}
		
		if (Util.checkIfInRange(150, activeChar, manufacturer, true))
			RecipeTable.getInstance().requestManufactureItem(manufacturer, recipeId, activeChar);
		else
			session.send(SystemMessageId.TARGET_TOO_FAR);
		
		session.actionFailed();
	}
}
