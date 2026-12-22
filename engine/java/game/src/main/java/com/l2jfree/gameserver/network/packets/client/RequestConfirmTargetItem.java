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

import static com.l2jfree.gameserver.network.packets.client.AugmentRules.*;

import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ExPutItemResultForVariationMake;

/**
 * Format:(ch) d
 * @author  -Wooden-
 */
public record RequestConfirmTargetItem(int itemObjId)
{
	public static RequestConfirmTargetItem read(PacketReader in)
	{
		int itemObjId = in.readD();
		return new RequestConfirmTargetItem(itemObjId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		L2ItemInstance item = activeChar.getInventory().getItemByObjectId(itemObjId);
		if (item == null)
		{
			session.fail(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return;
		}
		
		if (!isValid(activeChar))
		{
			session.actionFailed();
			return;
		}
		if (!isValid(activeChar, item))
		{
			// Different system message here
			if (item.isAugmented())
				session.fail(SystemMessageId.ONCE_AN_ITEM_IS_AUGMENTED_IT_CANNOT_BE_AUGMENTED_AGAIN);
			else
				session.fail(SystemMessageId.THIS_IS_NOT_A_SUITABLE_ITEM);
			return;
		}
		
		session.send(new ExPutItemResultForVariationMake(itemObjId));
		session.send(SystemMessageId.SELECT_THE_CATALYST_FOR_AUGMENTATION);
		
		session.actionFailed();
	}
}
