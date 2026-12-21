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
package com.l2jfree.gameserver.handler.voicedcommands;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory;
import com.l2jfree.gameserver.handler.IVoicedCommandHandler;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class trades Gold Bars for Adena and vice versa.
 *
 * @author Ahmed
 */
public class Banking implements IVoicedCommandHandler
{
	private static final String[] _voicedCommands = { "bank", "withdraw", "deposit" };
	
	/**
	 * 
	 * @see com.l2jfree.gameserver.handler.IVoicedCommandHandler#useVoicedCommand(java.lang.String, L2Player.sf.l2j.gameserver.model.actor.instance.L2Player, java.lang.String)
	 */
	@Override
	public boolean useVoicedCommand(String command, L2Player activeChar, String target)
	{
		if (!Settings.current().other().bankingEnabled())
			return false;
		
		if (command.equalsIgnoreCase("bank"))
		{
			activeChar.sendMessage(".deposit (" + Settings.current().other().bankingAdenaCount() + " Adena = "
					+ Settings.current().other().bankingGoldbarCount() + " Goldbar) / .withdraw (" + Settings.current().other().bankingGoldbarCount()
					+ " Goldbar = " + Settings.current().other().bankingAdenaCount() + " Adena)");
			return true;
		}
		else if (command.equalsIgnoreCase("deposit"))
		{
			if (activeChar.getInventory().getInventoryItemCount(PlayerInventory.ADENA_ID, 0) >= Settings.current().other().bankingAdenaCount())
			{
				InventoryUpdate iu = new InventoryUpdate();
				activeChar.getInventory().reduceAdena("Goldbar", Settings.current().other().bankingAdenaCount(), activeChar, null);
				activeChar.getInventory().addItem("Goldbar", 3470, Settings.current().other().bankingGoldbarCount(), activeChar, null);
				
				// No need to update every item in the inventory
				
				activeChar.sendPacket(iu);
				activeChar.sendMessage("Thank you, you now have " + Settings.current().other().bankingGoldbarCount()
						+ " Goldbar(s), and " + Settings.current().other().bankingAdenaCount() + " less adena.");
			}
			else
			{
				activeChar.sendMessage("You do not have enough Adena to convert to Goldbar(s), you need "
						+ Settings.current().other().bankingAdenaCount() + " Adena.");
			}
			return true;
		}
		else if (command.equalsIgnoreCase("withdraw"))
		{
			if (activeChar.getInventory().getInventoryItemCount(3470, 0) >= Settings.current().other().bankingGoldbarCount())
			{
				InventoryUpdate iu = new InventoryUpdate();
				activeChar.getInventory().destroyItemByItemId("Adena", 3470, Settings.current().other().bankingGoldbarCount(),
						activeChar, null);
				activeChar.getInventory().addAdena("Adena", Settings.current().other().bankingAdenaCount(), activeChar, null);
				
				// No need to update every item in the inventory
				
				activeChar.sendPacket(iu);
				activeChar.sendMessage("Thank you, you now have " + Settings.current().other().bankingAdenaCount() + " Adena, and "
						+ Settings.current().other().bankingGoldbarCount() + " less Goldbar(s).");
			}
			else
			{
				activeChar.sendMessage("You do not have any Goldbars to turn into " + Settings.current().other().bankingAdenaCount()
						+ " Adena.");
			}
			return true;
		}
		
		return false;
	}
	
	/**
	 * 
	 * @see com.l2jfree.gameserver.handler.IVoicedCommandHandler#getVoicedCommandList()
	 */
	@Override
	public String[] getVoicedCommandList()
	{
		return _voicedCommands;
	}
}
