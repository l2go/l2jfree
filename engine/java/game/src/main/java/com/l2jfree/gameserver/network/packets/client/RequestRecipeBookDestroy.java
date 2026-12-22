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
import com.l2jfree.gameserver.model.items.recipe.L2RecipeList;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.RecipeBookItemList;

/** [C] AD RequestRecipeBookDestroy */
public record RequestRecipeBookDestroy(int recipeId)
{
	/**
	* Unknown Packet:ad
	* 0000: ad 02 00 00 00
	*/
	public static RequestRecipeBookDestroy read(PacketReader in)
	{
		int recipeId = in.readD();
		return new RequestRecipeBookDestroy(recipeId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		L2RecipeList rp = RecipeTable.getInstance().getRecipeList(recipeId);
		if (rp == null)
		{
			session.actionFailed();
			return;
		}
		activeChar.unregisterRecipeList(recipeId);
		RecipeBookItemList response = new RecipeBookItemList(rp.isDwarvenRecipe(), activeChar.getMaxMp());
		if (rp.isDwarvenRecipe())
			response.addRecipes(activeChar.getDwarvenRecipeBook());
		else
			response.addRecipes(activeChar.getCommonRecipeBook());
		
		session.send(response);
		
		session.actionFailed();
	}
}
