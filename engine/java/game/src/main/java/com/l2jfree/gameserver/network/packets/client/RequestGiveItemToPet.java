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

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2PetInstance;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;

/**
 * This class is sent by the client when the player drags an item out of his to
 * pet's inventory.
 * 
 */
public record RequestGiveItemToPet(int objectId, long amount)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final String REQUESTCIVEITEMTOPET__C__8B = "[C] 8B RequestGiveItemToPet";
	
	public static RequestGiveItemToPet read(PacketReader in)
	{
		int objectId = in.readD();
		long amount = in.readQ();
		return new RequestGiveItemToPet(objectId, amount);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		else if (!FloodProtector.tryPerformAction(player, Protected.TRANSACTION))
			return;
		
		if (!(player.getPet() instanceof L2PetInstance))
		{
			session.fail(SystemMessageId.DONT_HAVE_PET);
			return;
		}
		else if (player.getActiveEnchantItem() != null)
		{
			session.fail(SystemMessageId.TRY_AGAIN_LATER);
			return;
		}
		else if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		else if (Settings.current().gm().disableTransaction().forbids(player.getAccessLevel()))
		{
			session.fail(SystemMessageId.ACCOUNT_CANT_TRADE_ITEMS);
			return;
		}
		// Alt game - Karma punishment
		else if (!Settings.current().alt().karmaPlayerCanTrade() && player.getKarma() > 0)
		{
			session.actionFailed();
			return;
		}
		
		else if (player.getPrivateStoreType() != 0)
		{
			session.fail(SystemMessageId.ITEMS_CANNOT_BE_DISCARDED_OR_DESTROYED_WHILE_OPERATING_PRIVATE_STORE_OR_WORKSHOP);
			return;
		}
		else if (player.isProcessingTransaction())
		{
			session.fail(SystemMessageId.CANNOT_DISCARD_OR_DESTROY_ITEM_WHILE_TRADING);
			return;
		}
		
		L2PetInstance pet = (L2PetInstance)player.getPet();
		if (pet.isDead())
		{
			session.fail(SystemMessageId.CANNOT_GIVE_ITEMS_TO_DEAD_PET);
			return;
		}
		
		if (amount <= 0)
		{
			session.fail(SystemMessageId.NOT_ENOUGH_ITEMS);
			return;
		}
		
		L2ItemInstance item = player.getInventory().getItemByObjectId(objectId);
		if (!item.isDropable() || !item.isDestroyable() || !item.isTradeable() || item.isAugmented()
				|| (Settings.current().alt().strictHeroSystem() && item.isHeroItem()))
		{
			session.fail(SystemMessageId.ITEM_NOT_FOR_PETS);
			return;
		}
		else if (!item.isAvailable(player, true, false))
		{
			session.fail(SystemMessageId.PET_CANNOT_USE_ITEM);
			return;
		}
		
		else if (!pet.getInventory().validateCapacity(item))
		{
			session.fail(SystemMessageId.YOUR_PET_CANNOT_CARRY_ANY_MORE_ITEMS);
			return;
		}
		else if (!pet.getInventory().validateWeight(item, amount))
		{
			session.fail(SystemMessageId.UNABLE_TO_PLACE_ITEM_YOUR_PET_IS_TOO_ENCUMBERED);
			return;
		}
		
		if (player.transferItem("Transfer", objectId, amount, pet.getInventory(), pet) == null)
			_log.warn("Invalid item transfer request: " + pet.getName() + "(pet) --> " + player.getName());
		
		session.actionFailed();
	}
}
