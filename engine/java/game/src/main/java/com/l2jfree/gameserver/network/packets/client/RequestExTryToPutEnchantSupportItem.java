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

import static com.l2jfree.gameserver.network.packets.client.EnchantRules.*;

import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ExPutEnchantSupportItemResult;

/**
 * @author evill33t
 * 
 */
public record RequestExTryToPutEnchantSupportItem(int supportObjectId, int enchantObjectId)
{
	private static final String _C__D0_80_REQUESTEXTRYTOPUTENCHANTSUPPORTITEM =
			"[C] D0 50 RequestExTryToPutEnchantSupportItem";
	
	public static RequestExTryToPutEnchantSupportItem read(PacketReader in)
	{
		int supportObjectId = in.readD();
		int enchantObjectId = in.readD();
		return new RequestExTryToPutEnchantSupportItem(supportObjectId, enchantObjectId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (activeChar.isEnchanting())
		{
			L2ItemInstance item = (L2ItemInstance)L2World.getInstance().findObject(enchantObjectId);
			L2ItemInstance support = (L2ItemInstance)L2World.getInstance().findObject(supportObjectId);
			
			if (item == null || support == null)
				return;
			
			EnchantItem supportTemplate = getSupportItem(support);
			if (supportTemplate == null || !supportTemplate.isValid(item))
			{
				// message may be custom
				activeChar.sendPacket(SystemMessageId.INAPPROPRIATE_ENCHANT_CONDITION);
				activeChar.setActiveEnchantSupportItem(null);
				activeChar.sendPacket(new ExPutEnchantSupportItemResult(0));
				return;
			}
			activeChar.setActiveEnchantSupportItem(support);
			activeChar.sendPacket(new ExPutEnchantSupportItemResult(supportObjectId));
		}
	}
}
