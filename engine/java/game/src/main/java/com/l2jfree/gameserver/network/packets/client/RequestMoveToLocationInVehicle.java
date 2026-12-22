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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.gameobjects.instance.L2BoatInstance;
import com.l2jfree.gameserver.instancemanager.BoatManager;
import com.l2jfree.gameserver.model.L2CharPosition;
import com.l2jfree.gameserver.model.items.templates.L2WeaponType;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.tools.geometry.Point3D;

/** [C] 75 RequestMoveToLocationInVehicle */
public record RequestMoveToLocationInVehicle(Point3D pos, Point3D origin_pos, int boatId)
{
	public static RequestMoveToLocationInVehicle read(PacketReader in)
	{
		int x, y, z;
		int boatId = in.readD(); //objectId of boat
		x = in.readD();
		y = in.readD();
		z = in.readD();
		Point3D pos = new Point3D(x, y, z);
		x = in.readD();
		y = in.readD();
		z = in.readD();
		Point3D origin_pos = new Point3D(x, y, z);
		return new RequestMoveToLocationInVehicle(pos, origin_pos, boatId);
	}
	
	/* (non-Javadoc)
	 * @see com.l2jfree.gameserver.clientpackets.ClientBasePacket#runImpl()
	 */
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (activeChar.isAttackingNow() && activeChar.getActiveWeaponItem() != null
				&& (activeChar.getActiveWeaponItem().getItemType() == L2WeaponType.BOW))
		{
			activeChar.sendPacket(ActionFailed.STATIC_PACKET);
		}
		else
		{
			L2BoatInstance boat = BoatManager.getInstance().getBoat(boatId);
			if (boat == null)
				return;
			activeChar.setBoat(boat);
			activeChar.setInBoatPosition(pos);
			activeChar.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO_IN_A_BOAT,
					new L2CharPosition(pos.getX(), pos.getY(), pos.getZ(), 0),
					new L2CharPosition(origin_pos.getX(), origin_pos.getY(), origin_pos.getZ(), 0));
		}
		
	}
	
	/* (non-Javadoc)
	 * @see com.l2jfree.gameserver.BasePacket#getType()
	 */
}
