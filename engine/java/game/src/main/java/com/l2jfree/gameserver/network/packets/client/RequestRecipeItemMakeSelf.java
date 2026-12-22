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
import com.l2jfree.gameserver.datatables.RecipeTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * @author Administrator
 */
public record RequestRecipeItemMakeSelf(int id)
{
	/**
	 * packet type id 0xac
	 * format:		cd
	 * @param decrypt
	 */
	public static RequestRecipeItemMakeSelf read(PacketReader in)
	{
		int id = in.readD();
		return new RequestRecipeItemMakeSelf(id);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.CREATEITEM))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		else if (activeChar.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.PRIVATE_STORE_UNDER_WAY);
			return;
		}
		else if (activeChar.isInCraftMode())
		{
			session.actionFailed();
			return;
		}
		
		RecipeTable.getInstance().requestMakeItem(activeChar, id);
		
		session.actionFailed();
	}
}
