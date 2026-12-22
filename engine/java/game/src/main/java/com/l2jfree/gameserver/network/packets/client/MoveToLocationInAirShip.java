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
import com.l2jfree.gameserver.gameobjects.instance.L2AirShipInstance;
import com.l2jfree.gameserver.instancemanager.AirShipManager;
import com.l2jfree.gameserver.model.L2CharPosition;
import com.l2jfree.gameserver.model.items.templates.L2WeaponType;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.tools.geometry.Point3D;

/**
 * format: ddddddd
 * X:%d Y:%d Z:%d OriginX:%d OriginY:%d OriginZ:%d
 * @author  GodKratos
 */
public record MoveToLocationInAirShip(int shipId, Point3D pos, Point3D origin_pos)
{
	public static MoveToLocationInAirShip read(PacketReader in)
	{
		int shipId = in.readD();
		int x, y, z;
		x = in.readD();
		y = in.readD();
		z = in.readD();
		Point3D pos = new Point3D(x, y, z);
		x = in.readD();
		y = in.readD();
		z = in.readD();
		Point3D origin_pos = new Point3D(x, y, z);
		return new MoveToLocationInAirShip(shipId, pos, origin_pos);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		else if (activeChar.isAttackingNow() && activeChar.getActiveWeaponItem() != null
				&& (activeChar.getActiveWeaponItem().getItemType() == L2WeaponType.BOW))
		{
			activeChar.sendPacket(ActionFailed.STATIC_PACKET);
		}
		else
		{
			L2AirShipInstance airShip = AirShipManager.getInstance().getAirShip();
			if (airShip == null || airShip.getObjectId() != shipId)
				return;
			activeChar.setAirShip(airShip);
			activeChar.setInAirShipPosition(pos);
			activeChar.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO_IN_AIR_SHIP,
					new L2CharPosition(pos.getX(), pos.getY(), pos.getZ(), 0),
					new L2CharPosition(origin_pos.getX(), origin_pos.getY(), origin_pos.getZ(), 0));
		}
	}
	
	/* (non-Javadoc)
	 * @see net.sf.l2j.gameserver.clientpackets.ClientBasePacket#getType()
	 */
}
