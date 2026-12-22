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
import com.l2jfree.gameserver.gameobjects.instance.L2BoatInstance;
import com.l2jfree.gameserver.instancemanager.BoatManager;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.GetOnVehicle;
import com.l2jfree.tools.geometry.Point3D;

/**
 * This class ...
 * 
 */
public record RequestGetOnVehicle(int id, int x, int y, int z)
{
	public static RequestGetOnVehicle read(PacketReader in)
	{
		int id = in.readD();
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		return new RequestGetOnVehicle(id, x, y, z);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2BoatInstance boat = BoatManager.getInstance().getBoat(id);
		if (boat != null)
		{
			GetOnVehicle gon = new GetOnVehicle(activeChar, boat, x, y, z);
			activeChar.setInBoatPosition(new Point3D(x, y, z));
			activeChar.getPosition().setXYZ(boat.getPosition().getX(), boat.getPosition().getY(),
					boat.getPosition().getZ());
			activeChar.broadcastPacket(gon);
			activeChar.revalidateZone(true);
		}
		
		session.send(ActionFailed.STATIC_PACKET);
	}
}
