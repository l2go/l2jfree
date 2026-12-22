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

import com.l2jfree.gameserver.datatables.ShotTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.L2Summon;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;

/** [C] CF RequestAutoSoulShot */
public record RequestAutoSoulShot(int shotId, int type)
{
	// format  cd
	
	/**
	 * packet type id 0xcf
	 * format: chdd
	 */
	public static RequestAutoSoulShot read(PacketReader in)
	{
		int shotId = in.readD();
		int type = in.readD();
		return new RequestAutoSoulShot(shotId, type);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		if (!Settings.current().alt().allowAutoFishShot() && ShotTable.isFishingShot(shotId))
		{
			session.actionFailed();
			return;
		}
		
		if (activeChar.getPrivateStoreType() == 0 && activeChar.getActiveRequester() == null && !activeChar.isDead())
		{
			if (type == 1)
			{
				L2ItemInstance shot = activeChar.getInventory().getItemByItemId(shotId);
				if (shot == null)
					return;
				
				if (ShotTable.isBeastShot(shotId))
				{
					L2Summon summon = activeChar.getPet();
					if (summon != null)
					{
						activeChar.getShots().addAutoSoulShot(shotId);
						summon.rechargeShot();
					}
				}
				else if (activeChar.getActiveWeaponItem() != null)
				{
					activeChar.getShots().addAutoSoulShot(shotId);
					activeChar.rechargeShot();
				}
			}
			else if (type == 0)
			{
				activeChar.getShots().removeAutoSoulShot(shotId);
			}
		}
		
		session.actionFailed();
	}
}
