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

import static com.l2jfree.gameserver.network.packets.client.EnchantRules.*;

import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ExPutEnchantTargetItemResult;

/**
 * @author evill33t
 * 
 */
public record RequestExTryToPutEnchantTargetItem(int objectId)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final String _C__D0_78_REQUESTEXTRYTOPUTENCHANTTARGETITEM =
			"[C] D0 4F RequestExTryToPutEnchantTargetItem";
	
	public static RequestExTryToPutEnchantTargetItem read(PacketReader in)
	{
		int objectId = 0;
		objectId = in.readD();
		return new RequestExTryToPutEnchantTargetItem(objectId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (objectId == 0)
		{
			if (_log.isDebugEnabled())
				_log.info("ENCHANT: Nonexisting item dragged on. Bye.");
			session.actionFailed();
			return;
		}
		
		if (activeChar.isEnchanting())
		{
			if (_log.isDebugEnabled())
				_log.info("ENCHANT: Item dragged on while enchanting. Bye.");
			session.fail(SystemMessageId.ENCHANTMENT_ALREADY_IN_PROGRESS);
			return;
		}
		
		L2ItemInstance item = (L2ItemInstance)L2World.getInstance().findObject(objectId);
		if (_log.isDebugEnabled())
			_log.info("ENCHANT: Trying to insert " + item + " to enchanting slot.");
		L2ItemInstance scroll = activeChar.getActiveEnchantItem();
		
		if (item == null || scroll == null)
		{
			if (_log.isDebugEnabled())
				_log.info("ENCHANT: Slot item is null. Bye.");
			session.fail(SystemMessageId.INAPPROPRIATE_ENCHANT_CONDITION);
			return;
		}
		
		// template for scroll
		EnchantScroll scrollTemplate = getEnchantScroll(scroll);
		if (!scrollTemplate.isValid(item) || !isEnchantable(item))
		{
			if (_log.isDebugEnabled())
				_log.info("ENCHANT: Slot item is invalid. Bye.");
			session.send(SystemMessageId.DOES_NOT_FIT_SCROLL_CONDITIONS);
			activeChar.setActiveEnchantItem(null);
			activeChar.sendPacket(new ExPutEnchantTargetItemResult(0));
			return;
		}
		if (_log.isDebugEnabled())
			_log.info("Item added to enchanting slot: " + item);
		activeChar.setIsEnchanting(true);
		activeChar.setActiveEnchantTimestamp(System.currentTimeMillis());
		activeChar.sendPacket(new ExPutEnchantTargetItemResult(objectId));
		
		session.actionFailed();
	}
}
