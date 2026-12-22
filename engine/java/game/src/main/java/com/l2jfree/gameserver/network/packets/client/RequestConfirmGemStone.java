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
import com.l2jfree.gameserver.network.packets.server.ExPutCommissionResultForVariationMake;

/**
 * Format:(ch) dddd
 * @author  -Wooden-
 */
public record RequestConfirmGemStone(int targetItemObjId, int refinerItemObjId, int gemstoneItemObjId, long gemStoneCount)
{
	public static RequestConfirmGemStone read(PacketReader in)
	{
		int targetItemObjId = in.readD();
		int refinerItemObjId = in.readD();
		int gemstoneItemObjId = in.readD();
		long gemStoneCount = in.readQ();
		return new RequestConfirmGemStone(targetItemObjId, refinerItemObjId, gemstoneItemObjId, gemStoneCount);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2ItemInstance targetItem = activeChar.getInventory().getItemByObjectId(targetItemObjId);
		L2ItemInstance refinerItem = activeChar.getInventory().getItemByObjectId(refinerItemObjId);
		L2ItemInstance gemStoneItem = activeChar.getInventory().getItemByObjectId(gemstoneItemObjId);
		if (targetItem == null || refinerItem == null || gemStoneItem == null)
		{
			session.fail(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return;
		}
		
		if (!isValid(activeChar))
		{
			session.actionFailed();
			return;
		}
		// Make sure the item is a gemstone
		if (!isValid(activeChar, targetItem, refinerItem, gemStoneItem))
		{
			session.fail(SystemMessageId.THIS_IS_NOT_A_SUITABLE_ITEM);
			return;
		}
		
		// Check for gemstone count
		final LifeStone ls = getLifeStone(refinerItem.getItemId());
		if (ls == null)
			return;
		
		if (gemStoneCount != getGemStoneCount(targetItem.getItem().getItemGrade(), ls.getGrade()))
		{
			session.fail(SystemMessageId.GEMSTONE_QUANTITY_IS_INCORRECT);
			return;
		}
		
		session.send(new ExPutCommissionResultForVariationMake(gemstoneItemObjId, gemStoneCount,
				gemStoneItem.getItemId()));
		session.send(SystemMessageId.PRESS_THE_AUGMENT_BUTTON_TO_BEGIN);
		
		session.actionFailed();
	}
}
