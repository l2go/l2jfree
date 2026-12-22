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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * This class ...
 * 
 */
public record RequestUnEquipItem(int slot)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	// cd
	
	/**
	 * packet type id 0x11
	 * format:		cd
	 * @param decrypt
	 */
	public static RequestUnEquipItem read(PacketReader in)
	{
		int slot = in.readD();
		return new RequestUnEquipItem(slot);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (_log.isDebugEnabled())
			_log.debug("request unequip slot " + slot);
		
		L2ItemInstance item = activeChar.getInventory().getPaperdollItemByL2ItemId(slot);
		if (item == null
				|| item.isWear()
				|| // Wear-items are not to be unequipped
				item.getItemId() == 9819
				|| // Fortress siege combat flags can't be unequipped
				// Prevent player from unequipping items in special conditions
				activeChar.isStunned() || activeChar.isSleeping() || activeChar.isParalyzed()
				|| activeChar.isAlikeDead())
		{
			session.actionFailed();
			return;
		}
		
		// Prevent of unequiping a cursed weapon
		else if (slot == L2Item.SLOT_LR_HAND && activeChar.isCursedWeaponEquipped())
		{
			session.actionFailed();
			return;
		}
		
		else if (activeChar.isCastingNow() || activeChar.isCastingSimultaneouslyNow())
		{
			session.fail(SystemMessageId.CANNOT_USE_ITEM_WHILE_USING_MAGIC);
			return;
		}
		
		L2ItemInstance[] unequiped = activeChar.getInventory().unEquipItemInBodySlotAndRecord(slot);
		
		for (L2ItemInstance element : unequiped)
			activeChar.getInventory().updateInventory(element);
		activeChar.broadcastUserInfo();
		
		// this can be 0 if the user pressed the right mouse button twice very fast
		if (unequiped.length > 0)
		{
			SystemMessage sm = null;
			if (unequiped[0].getEnchantLevel() > 0)
			{
				sm = new SystemMessage(SystemMessageId.EQUIPMENT_S1_S2_REMOVED);
				sm.addNumber(unequiped[0].getEnchantLevel());
				sm.addItemName(unequiped[0]);
			}
			else
			{
				sm = new SystemMessage(SystemMessageId.S1_DISARMED);
				sm.addItemName(unequiped[0]);
			}
			session.send(sm);
		}
		
		session.actionFailed();
	}
}
