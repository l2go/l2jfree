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

import com.l2jfree.gameserver.settings.Settings;
import java.util.List;
import java.util.concurrent.Future;

import com.l2jfree.gameserver.Shutdown;
import com.l2jfree.gameserver.Shutdown.DisableType;
import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.datatables.ItemTable;
import com.l2jfree.gameserver.datatables.TradeListTable;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2MercManagerInstance;
import com.l2jfree.gameserver.gameobjects.instance.L2MerchantInstance;
import com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory;
import com.l2jfree.gameserver.model.L2TradeList;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.network.packets.server.StatusUpdate;

/**
 * The player asks to try on items of a merchant's list.
 */
public record RequestTryOn(int listId, int[] items)
{
	public static RequestTryOn read(PacketReader in)
	{
		in.readD(); // unknown
		final int listId = in.readD();
		int count = in.readD();
		
		// a list that is too long asks for nothing
		if (count < 0 || count > 100)
			count = 0;
		
		final int[] items = new int[count];
		for (int i = 0; i < count; i++)
			items[i] = in.readD();
		
		return new RequestTryOn(listId, items);
	}
	
	public void handle(Session session)
	{
		// Get the current player and return if null
		final L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (Shutdown.isActionDisabled(DisableType.TRANSACTION))
		{
			player.cancelActiveTrade();
			session.fail(SystemMessageId.FUNCTION_INACCESSIBLE_NOW);
			return;
		}
		
		// If Alternate rule Karma punishment is set to true, forbid Wear to player with Karma
		if (!Settings.current().alt().karmaPlayerCanShop() && player.getKarma() > 0)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Check current target of the player and the INTERACTION_DISTANCE
		L2Object target = player.getTarget();
		if (!player.isGM() && (target == null // No target (ie GM Shop)
				|| !(target instanceof L2MerchantInstance || target instanceof L2MercManagerInstance) // Target not a merchant and not mercmanager
		|| !player.isInsideRadius(target, L2Npc.INTERACTION_DISTANCE, false, false) // Distance is too far
				))
		{
			session.fail(SystemMessageId.TOO_FAR_FROM_NPC);
			return;
		}
		
		L2TradeList list = null;
		
		// Get the current merchant targeted by the player
		L2MerchantInstance merchant = (target instanceof L2MerchantInstance) ? (L2MerchantInstance)target : null;
		
		List<L2TradeList> lists = TradeListTable.getInstance().getBuyListByNpcId(merchant.getNpcId());
		
		if (lists == null)
		{
			if (player.isGM())
				session.send(SystemMessageId.ID_NOT_EXIST);
			else
				session.send(SystemMessageId.NO_INVENTORY_CANNOT_PURCHASE);
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		for (L2TradeList tradeList : lists)
			if (tradeList.getListId() == listId)
				list = tradeList;
		
		if (list == null)
		{
			if (player.isGM())
				session.send(SystemMessageId.ID_NOT_EXIST);
			else
				session.send(SystemMessageId.NO_INVENTORY_CANNOT_PURCHASE);
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final int tried = list.getListId();
		
		// Check if the quantity of Item to Wear
		if (items.length < 1 || tried >= 1000000)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Total Price of the Try On
		long totalPrice = 0;
		
		// Check for buylist validity and calculates summary values
		int slots = 0;
		int weight = 0;
		
		for (int i = 0; i < items.length; i++)
		{
			int itemId = items[i];
			
			if (!list.containsItemId(itemId))
			{
				session.fail(SystemMessageId.NO_INVENTORY_CANNOT_PURCHASE);
				return;
			}
			
			L2Item template = ItemTable.getInstance().getTemplate(itemId);
			weight += template.getWeight();
			slots++;
			
			totalPrice += Settings.current().options().wearPrice();
			if (totalPrice > PlayerInventory.MAX_ADENA)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
		}
		
		// Check the weight
		if (!player.getInventory().validateWeight(weight))
		{
			session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
			return;
		}
		
		// Check the inventory capacity
		if (!player.getInventory().validateCapacity(slots))
		{
			session.fail(SystemMessageId.SLOTS_FULL);
			return;
		}
		
		// Charge buyer and add tax to castle treasury if not owned by npc clan because a Try On is not Free
		if ((totalPrice < 0) || !player.reduceAdena("Wear", (int)totalPrice, player.getLastFolkNPC(), false))
		{
			session.fail(SystemMessageId.YOU_NOT_ENOUGH_ADENA);
			return;
		}
		
		// Proceed the wear
		InventoryUpdate playerIU = new InventoryUpdate();
		for (int i = 0; i < items.length; i++)
		{
			int itemId = items[i];
			
			/* Already done. Verify and remove?
			if (!list.containsItemId(itemId))
			{
				Util.handleIllegalPlayerAction(player,"Warning!! Character "+player.getName()+" of account "+player.getAccountName()+" sent a false BuyList list_id.",Settings.current().options().defaultPunish());
				return;
			}
			*/
			
			// If player doesn't own this item : Add this L2ItemInstance to Inventory and set properties lastchanged to ADDED and _wear to True
			// If player already own this item : Return its L2ItemInstance (will not be destroy because property _wear set to False)
			L2ItemInstance item = player.getInventory().addWearItem("Wear", itemId, player, merchant);
			
			// Equip player with this item (set its location)
			player.getInventory().equipItemAndRecord(item);
			
			// Add this Item in the InventoryUpdate Server->Client Packet
			playerIU.addItem(item);
		}
		
		// Send the InventoryUpdate Server->Client Packet to the player
		// Add Items in player inventory and equip them
		session.send(playerIU);
		
		// Send the StatusUpdate Server->Client Packet to the player with new CUR_LOAD (0x0e) information
		StatusUpdate su = new StatusUpdate(player.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
		session.send(su);
		
		// Send a Server->Client packet UserInfo to this L2Player and CharInfo to all L2Player in its _knownPlayers
		player.broadcastUserInfo();
		
		// All weared items should be removed in ALLOW_WEAR_DELAY sec.
		ThreadPoolManager.getInstance().schedule(() -> player.destroyWearedItems("Wear", null, true),
				Settings.current().options().wearDelay() * 1000);
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
