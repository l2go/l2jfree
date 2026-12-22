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

import com.l2jfree.gameserver.datatables.PetDataTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.instancemanager.CursedWeaponsManager;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.restriction.global.GlobalRestrictions;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.persistence.item.ItemRepository;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;
import com.l2jfree.gameserver.util.Util;

/**
 * This class represents a packet sent by the client when a player drags an item over the
 * recycle bin
 * 
 */
public record RequestDestroyItem(int objectId, long count)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	public static RequestDestroyItem read(PacketReader in)
	{
		int objectId = in.readD();
		long count = in.readQ();
		return new RequestDestroyItem(objectId, count);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		else if (!FloodProtector.tryPerformAction(activeChar, Protected.TRANSACTION))
			return;
		
		if (count < 1)
		{
			session.fail(SystemMessageId.CANNOT_DESTROY_NUMBER_INCORRECT);
			return;
		}
		
		if (activeChar.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.CANNOT_TRADE_DISCARD_DROP_ITEM_WHILE_IN_SHOPMODE);
			return;
		}
		
		L2ItemInstance itemToRemove = activeChar.getInventory().getItemByObjectId(objectId);
		
		if (itemToRemove == null)
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return;
		}
		
		// Cannot discard item that the skill is consuming
		else if (activeChar.isCastingNow() && activeChar.getCurrentSkill() != null
				&& activeChar.getCurrentSkill().getSkill().getItemConsumeId() == itemToRemove.getItemId())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return;
		}
		
		// Cannot discard item that the skill is consuming
		else if (activeChar.isCastingSimultaneouslyNow() && activeChar.getLastSimultaneousSkillCast() != null
				&& activeChar.getLastSimultaneousSkillCast().getItemConsumeId() == itemToRemove.getItemId())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return;
		}
		
		int itemId = itemToRemove.getItemId();
		
		if (Settings.current().alt().strictHeroSystem() && itemToRemove.isHeroItem() && !activeChar.isGM())
		{
			session.fail(SystemMessageId.HERO_WEAPONS_CANT_DESTROYED);
			return;
		}
		else if (itemToRemove.isWear()
				|| ((!itemToRemove.isDestroyable() || CursedWeaponsManager.getInstance().isCursed(itemId)) && !activeChar
						.isGM()))
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_THIS_ITEM);
			return;
		}
		
		if (!itemToRemove.isStackable() && count > 1)
		{
			session.actionFailed();
			Util.handleIllegalPlayerAction(activeChar,
					"[RequestDestroyItem] count > 1 but item is not stackable! oid: " + objectId + " owner: "
							+ activeChar.getName(), Settings.current().options().defaultPunish());
			return;
		}
		
		if (count > itemToRemove.getCount())
		{
			session.fail(SystemMessageId.CANNOT_DESTROY_NUMBER_INCORRECT);
			return;
		}
		
		if (!GlobalRestrictions.canDestroyItem(activeChar, itemId, itemToRemove))
		{
			session.actionFailed();
			return;
		}
		
		if (itemToRemove.isEquipped())
		{
			L2ItemInstance[] unequiped =
					activeChar.getInventory().unEquipItemInSlotAndRecord(itemToRemove.getLocationSlot());
			InventoryUpdate iu = new InventoryUpdate();
			for (L2ItemInstance element : unequiped)
				iu.addModifiedItem(element);
			session.send(iu);
			activeChar.broadcastUserInfo();
		}
		
		if (PetDataTable.isPetItem(itemId))
		{
			try
			{
				if (activeChar.getPet() != null && activeChar.getPet().getControlItemId() == objectId)
				{
					session.fail(SystemMessageId.PET_SUMMONED_MAY_NOT_DESTROYED);
					return;
				}
				
				ItemRepository.getInstance().deletePet(objectId);
			}
			catch (Exception e)
			{
				_log.warn("Could not delete pet. ObjectId: ", e);
			}
		}
		
		if (itemToRemove.isTimeLimitedItem())
			itemToRemove.endOfLife();
		L2ItemInstance removedItem =
				activeChar.getInventory().destroyItem("Destroy", objectId, count, activeChar, null);
		if (removedItem == null)
		{
			session.actionFailed();
			return;
		}
		activeChar.getInventory().updateInventory(removedItem);
		L2World.getInstance().removeObject(removedItem);
		
		session.actionFailed();
	}
}
