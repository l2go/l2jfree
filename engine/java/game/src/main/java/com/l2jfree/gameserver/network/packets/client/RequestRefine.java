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
import com.l2jfree.gameserver.datatables.AugmentationData;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.L2Augmentation;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ExVariationResult;
import com.l2jfree.gameserver.network.packets.server.InventoryUpdate;
import com.l2jfree.gameserver.network.packets.server.StatusUpdate;

/**
 * Format:(ch) dddd
 * @author  -Wooden-
 */
public record RequestRefine(int targetItemObjId, int refinerItemObjId, int gemStoneItemObjId, long gemStoneCount)
{
	public static RequestRefine read(PacketReader in)
	{
		int targetItemObjId = in.readD();
		int refinerItemObjId = in.readD();
		int gemStoneItemObjId = in.readD();
		long gemStoneCount = in.readQ();
		return new RequestRefine(targetItemObjId, refinerItemObjId, gemStoneItemObjId, gemStoneCount);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2ItemInstance targetItem = activeChar.getInventory().getItemByObjectId(targetItemObjId);
		L2ItemInstance refinerItem = activeChar.getInventory().getItemByObjectId(refinerItemObjId);
		L2ItemInstance gemStoneItem = activeChar.getInventory().getItemByObjectId(gemStoneItemObjId);
		
		if (targetItem == null || refinerItem == null || gemStoneItem == null
				|| !isValid(activeChar, targetItem, refinerItem, gemStoneItem))
		{
			session.send(new ExVariationResult(0, 0, 0));
			session.fail(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return;
		}
		
		final LifeStone ls = getLifeStone(refinerItem.getItemId());
		if (ls == null)
			return;
		final int lifeStoneLevel = ls.getLevel();
		final int lifeStoneGrade = ls.getGrade();
		if (gemStoneCount != getGemStoneCount(targetItem.getItem().getItemGrade(), lifeStoneGrade))
		{
			session.send(new ExVariationResult(0, 0, 0));
			session.fail(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return;
		}
		
		// unequip item
		if (targetItem.isEquipped())
		{
			L2ItemInstance[] unequiped =
					activeChar.getInventory().unEquipItemInSlotAndRecord(targetItem.getLocationSlot());
			InventoryUpdate iu = new InventoryUpdate();
			for (L2ItemInstance itm : unequiped)
				iu.addModifiedItem(itm);
			session.send(iu);
			activeChar.broadcastUserInfo();
		}
		
		boolean fail = false;
		if (!activeChar.destroyItem("RequestRefine", refinerItem, 1, null, false))
			fail = true;
		if (!fail && !activeChar.destroyItem("RequestRefine", gemStoneItem, gemStoneCount, null, false))
			fail = true;
		if (fail)
		{
			session.send(new ExVariationResult(0, 0, 0));
			session.fail(SystemMessageId.AUGMENTATION_FAILED_DUE_TO_INAPPROPRIATE_CONDITIONS);
			return;
		}
		
		final L2Augmentation aug =
				AugmentationData.getInstance().generateRandomAugmentation(lifeStoneLevel, lifeStoneGrade,
						targetItem.getItem().getBodyPart());
		targetItem.setAugmentation(aug);
		
		final int stat12 = 0x0000FFFF & aug.getAugmentationId();
		final int stat34 = aug.getAugmentationId() >> 16;
		session.send(new ExVariationResult(stat12, stat34, 1));
		session.send(SystemMessageId.THE_ITEM_WAS_SUCCESSFULLY_AUGMENTED);
		InventoryUpdate iu = new InventoryUpdate();
		iu.addModifiedItem(targetItem);
		session.send(iu);
		StatusUpdate su = new StatusUpdate(activeChar.getObjectId());
		su.addAttribute(StatusUpdate.CUR_LOAD, activeChar.getCurrentLoad());
		session.send(su);
		
		session.actionFailed();
	}
}
