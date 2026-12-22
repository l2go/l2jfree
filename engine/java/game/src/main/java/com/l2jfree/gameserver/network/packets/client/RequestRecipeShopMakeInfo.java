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

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.RecipeShopItemInfo;

/**
 * This class ...
 * cdd
 */
public record RequestRecipeShopMakeInfo(int objectId, int recipeId)
{
	public static RequestRecipeShopMakeInfo read(PacketReader in)
	{
		int objectId = in.readD();
		int recipeId = in.readD();
		return new RequestRecipeShopMakeInfo(objectId, recipeId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Object obj = null;
		
		// Get object from target
		if (activeChar.getTargetId() == objectId)
			obj = activeChar.getTarget();
		
		// Get object from world
		if (obj == null)
			obj = L2World.getInstance().getPlayer(objectId);
		
		if (!(obj instanceof L2Player))
		{
			session.fail(SystemMessageId.TARGET_IS_INCORRECT);
			return;
		}
		
		session.send(new RecipeShopItemInfo((L2Player)obj, recipeId));
		
		session.actionFailed();
	}
}
