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

import static com.l2jfree.gameserver.gameobjects.L2Npc.INTERACTION_DISTANCE;
import static com.l2jfree.gameserver.gameobjects.itemcontainer.PlayerInventory.MAX_ADENA;

import com.l2jfree.gameserver.settings.Settings;
import java.util.ArrayList;
import java.util.List;

import com.l2jfree.gameserver.cache.HtmCache;
import com.l2jfree.gameserver.datatables.ItemTable;
import com.l2jfree.gameserver.datatables.TradeListTable;
import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Merchant;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.NpcCastle;
import com.l2jfree.gameserver.gameobjects.itemcontainer.Inventory;
import com.l2jfree.gameserver.gameobjects.instance.L2FishermanInstance;
import com.l2jfree.gameserver.gameobjects.instance.L2MerchantInstance;
import com.l2jfree.gameserver.gameobjects.instance.L2PetManagerInstance;
import com.l2jfree.gameserver.instancemanager.MercTicketManager;
import com.l2jfree.gameserver.model.L2TradeList;
import com.l2jfree.gameserver.model.items.templates.L2Item;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ItemList;
import com.l2jfree.gameserver.network.packets.server.NpcHtmlMessage;
import com.l2jfree.gameserver.network.packets.server.StatusUpdate;
import com.l2jfree.gameserver.util.Util;

/**
 * This class represents a packet sent by the client when the player confirms his item
 * selection in a general shop (not exchange shop)
 * 
 */
public record RequestBuyItem(int listId, Item[] items)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final int BATCH_LENGTH = 12;
	
	/**
	 * packet type id 0x1f<br>
	 * <br>
	 * sample<br>
	 * <br>
	 * 1f<br>
	 * 44 22 02 01 // list id<br>
	 * 02 00 00 00 // items to buy<br>
	 * <br>
	 * 27 07 00 00 // item id<br>
	 * 06 00 00 00 // count<br>
	 * <br>
	 * 83 06 00 00<br>
	 * 01 00 00 00<br>
	 * <br>
	 * format: cdd (dd)
	 */
	public static RequestBuyItem read(PacketReader in)
	{
		Item[] items = null;
		int listId = in.readD();
		
		int count = in.readD();
		if (count <= 0 || count > Settings.current().other().maxItemInPacket()
				|| count * BATCH_LENGTH != in.getAvaliableBytes())
		{
			return new RequestBuyItem(listId, items);
		}
		
		items = new Item[count];
		for (int i = 0; i < count; i++)
		{
			int itemId = in.readD();
			long cnt = in.readQ();
			
			if (itemId < 1 || cnt < 1)
			{
				items = null;
				return new RequestBuyItem(listId, items);
			}
			items[i] = new Item(itemId, cnt);
		}
		return new RequestBuyItem(listId, items);
	}
	
	public void handle(Session session)
	{
		// replaced by the id of the list that is found
		int buyListId = listId;
		
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		if (items == null)
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final L2Merchant merchant = player.getTarget(L2Merchant.class);
		final String htmlFolder;
		if (merchant instanceof L2FishermanInstance)
			htmlFolder = "fisherman";
		else if (merchant instanceof L2PetManagerInstance)
			htmlFolder = "petmanager";
		else
			htmlFolder = "merchant";
		
		if (!canShop(session, player, merchant))
		{
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		int npcId = -1;
		L2TradeList list = null;
		
		if (merchant != null)
		{
			npcId = merchant.getTemplate().getNpcId();
			
			List<L2TradeList> lists = TradeListTable.getInstance().getBuyListByNpcId(npcId);
			/*
			if (lists == null)
			{
				session.send(ActionFailed.STATIC_PACKET);
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName()
						+ " sent a false BuyList list_id.", Settings.current().options().defaultPunish());
				return;
			}
			*/
			
			if (!player.isGM())
			{
				if (lists == null)
				{
					Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account "
							+ player.getAccountName() + " sent a false BuyList list_id.", Settings.current().options().defaultPunish());
					return;
				}
				for (L2TradeList tradeList : lists)
				{
					if (tradeList.getListId() == buyListId)
						list = tradeList;
				}
			}
			else
				list = TradeListTable.getInstance().getBuyList(buyListId);
		}
		else
			list = TradeListTable.getInstance().getBuyList(buyListId);
		
		if (list == null)
		{
			if (!player.isGM())
			{
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account "
						+ player.getAccountName() + " sent a false BuyList list_id.", Settings.current().options().defaultPunish());
				return;
			}
			else
				player.sendMessage("Buylist " + buyListId + " empty or not exists.");
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if (list.isGm() && !player.isGM())
		{
			session.send(ActionFailed.STATIC_PACKET);
			Util.handleIllegalPlayerAction(player,
					"Warning!! Character " + player.getName() + " of account " + player.getAccountName()
							+ " sent a modified packet to buy from gmshop.", Settings.current().options().defaultPunish());
			return;
		}
		
		buyListId = list.getListId();
		
		if (buyListId > 1000000) // lease
		{
			if (npcId != -1 && npcId != buyListId / 100)
			{
				session.send(ActionFailed.STATIC_PACKET);
				return;
			}
		}
		
		double taxRate = 1.0;
		if (merchant instanceof L2MerchantInstance && ((L2MerchantInstance)merchant).getIsInTown())
			taxRate = NpcCastle.shopRate(((L2MerchantInstance)merchant).getCastle());
		
		long taxedPriceTotal = 0;
		long taxTotal = 0;
		
		// Check for buylist validity and calculates summary values
		long slots = 0;
		long weight = 0;
		for (Item i : items)
		{
			long price = -1;
			
			if (!list.containsItemId(i.getItemId()))
			{
				session.send(ActionFailed.STATIC_PACKET);
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account "
						+ player.getAccountName() + " sent a false BuyList list_id.", Settings.current().options().defaultPunish());
				return;
			}
			
			L2Item template = ItemTable.getInstance().getTemplate(i.getItemId());
			if (template == null)
				continue;
			
			if (!template.isStackable() && i.getCount() > 1)
			{
				//Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account " + player.getAccountName()
				//		+ " tried to purchase invalid quantity of items at the same time.", Settings.current().options().defaultPunish());
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			
			price = list.getPriceForItemId(i.getItemId());
			
			for (int item : MercTicketManager.getInstance().getItemIds())
			{
				if (i.getItemId() == item)
				{
					price = MercTicketManager.ratedPrice(price, Settings.current().rates().rateSiegeGuardsPrice());
					break;
				}
			}
			
			if (price < 0)
			{
				_log.warn("Error, no price found .. wrong buylist?");
				session.send(ActionFailed.STATIC_PACKET);
				return;
			}
			
			if (price == 0 && !player.isGM() && Settings.current().options().onlyGMItemsFree())
			{
				session.send(ActionFailed.STATIC_PACKET);
				Util.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " of account "
						+ player.getAccountName() + " tried buy item for 0 adena.", Settings.current().options().defaultPunish());
				return;
			}
			if ((MAX_ADENA / i.getCount()) < price)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			
			long stackPrice = price * i.getCount();
			long taxedPrice = (long)(stackPrice * taxRate);
			long tax = taxedPrice - stackPrice;
			if (taxedPrice > MAX_ADENA)
			{
				session.fail(SystemMessageId.YOU_HAVE_EXCEEDED_QUANTITY_THAT_CAN_BE_INPUTTED);
				return;
			}
			taxedPriceTotal += taxedPrice;
			taxTotal += tax;
			
			weight = Inventory.addLoad(weight, template.getWeight(), i.getCount());
			if (weight < 0)
			{
				session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
				return;
			}
			if (!template.isStackable())
				slots += i.getCount();
			else if (player.getInventory().getItemByItemId(i.getItemId()) == null)
				slots++;
		}
		
		if ((weight >= Integer.MAX_VALUE) || (weight < 0) || !player.getInventory().validateWeight((int)weight))
		{
			session.fail(SystemMessageId.WEIGHT_LIMIT_EXCEEDED);
			return;
		}
		
		if ((slots >= Integer.MAX_VALUE) || (slots < 0) || !player.getInventory().validateCapacity((int)slots))
		{
			session.fail(SystemMessageId.SLOTS_FULL);
			return;
		}
		
		// Reserve limited stock before any adena moves. A line that does not fit is not charged.
		List<Item> accepted = new ArrayList<Item>(items.length);
		synchronized (list)
		{
			for (Item i : items)
			{
				if (list.countDecrease(i.getItemId()) && !list.decreaseCount(i.getItemId(), i.getCount()))
					continue;
				accepted.add(i);
			}
		}
		if (accepted.isEmpty())
		{
			session.fail(SystemMessageId.ITEM_OUT_OF_STOCK);
			return;
		}
		taxedPriceTotal = 0;
		taxTotal = 0;
		for (Item i : accepted)
		{
			long price = list.getPriceForItemId(i.getItemId());
			for (int ticket : MercTicketManager.getInstance().getItemIds())
			{
				if (i.getItemId() == ticket)
				{
					price = (long)(price * Settings.current().rates().rateSiegeGuardsPrice());
					break;
				}
			}
			long stackPrice = price * i.getCount();
			long taxedPrice = (long)(stackPrice * taxRate);
			taxedPriceTotal += taxedPrice;
			taxTotal += taxedPrice - stackPrice;
		}
		
		boolean paid = false;
		if (!player.isGM() || (player.isGM() && (player.getAccessLevel() < Settings.current().gm().canBuyFree())))
		{
			if ((taxedPriceTotal < 0) || !player.reduceAdena("Buy", taxedPriceTotal, (L2Creature)merchant, false))
			{
				releaseReserved(list, accepted);
				session.fail(SystemMessageId.YOU_NOT_ENOUGH_ADENA);
				return;
			}
			paid = true;
		}
		
		if (!player.isGM())
		{
			//  Charge buyer and add tax to castle treasury if not owned by npc clan
			if (merchant instanceof L2MerchantInstance && ((L2MerchantInstance)merchant).getIsInTown())
				NpcCastle.addPurchaseTax(((L2MerchantInstance)merchant).getCastle(), taxTotal);
		}
		//  Check if player is GM and buying from GM shop or have proper access level
		else if (list.isGm() && (player.getAccessLevel() < Settings.current().gm().canShop()))
		{
			releaseReserved(list, accepted);
			if (paid)
				player.getInventory().addAdena("Buy", taxedPriceTotal, player, (L2Creature)merchant);
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		
		// Proceed the purchase. Stock for these lines is already reserved.
		for (Item i : accepted)
		{
			player.getInventory().addItem(list.isGm() ? "GMShop" : "Buy", i.getItemId(), i.getCount(), player,
					(L2Creature)merchant);
		}
		
		if (merchant != null)
		{
			String html =
					HtmCache.getInstance().getHtm(
							"data/html/" + htmlFolder + "/" + merchant.getTemplate().getNpcId() + "-bought.htm");
			
			if (html != null)
			{
				NpcHtmlMessage boughtMsg = new NpcHtmlMessage(merchant.getObjectId());
				boughtMsg.setHtml(html.replaceAll("%objectId%", String.valueOf(merchant.getObjectId())));
				session.send(boughtMsg);
				boughtMsg = null;
			}
		}
		
		StatusUpdate su = new StatusUpdate(player.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, player.getCurrentLoad());
		session.send(su);
		su = null;
		session.send(new ItemList(player, true));
	}
	
	/** Returns limited units reserved for lines the buyer will not be charged for. */
	private static void releaseReserved(L2TradeList list, List<Item> accepted)
	{
		synchronized (list)
		{
			for (Item i : accepted)
			{
				if (list.countDecrease(i.getItemId()))
					list.increaseCount(i.getItemId(), i.getCount());
			}
		}
	}
	
	private boolean canShop(Session session, session, Session session, L2Player player, L2Merchant target)
	{
		if (player.isGM())
			return true;
		
		if (!Settings.current().alt().karmaPlayerCanShop() && player.getKarma() > 0)
			return false;
		
		if (target == null)
			return false;
		
		L2Creature merchant = (L2Creature)target;
		if (!player.isSameInstance(merchant))
			return false;
		
		if (!player.isInsideRadius(merchant, INTERACTION_DISTANCE, false, false))
		{
			session.send(SystemMessageId.TOO_FAR_FROM_NPC);
			return false;
		}
		
		return true;
	}
	
	private static class Item
	{
		private final int _itemId;
		private final long _count;
		
		public Item(int id, long num)
		{
			_itemId = id;
			_count = num;
		}
		
		public int getItemId()
		{
			return _itemId;
		}
		
		public long getCount()
		{
			return _count;
		}
	}
}
