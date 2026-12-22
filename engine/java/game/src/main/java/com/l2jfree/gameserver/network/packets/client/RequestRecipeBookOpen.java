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
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] AC RequestRecipeBookOpen */
public record RequestRecipeBookOpen(boolean isDwarvenCraft)
{
	/**
	 * packet type id 0xac
	 * packet format rev656  cd
	 * @param decrypt
	 */
	public static RequestRecipeBookOpen read(PacketReader in)
	{
		boolean isDwarvenCraft = (in.readD() == 0);
		return new RequestRecipeBookOpen(isDwarvenCraft);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (player.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.PRIVATE_STORE_UNDER_WAY);
			return;
		}
		
		RecipeTable.getInstance().requestBookOpen(player, isDwarvenCraft);
		
		session.actionFailed();
	}
}
