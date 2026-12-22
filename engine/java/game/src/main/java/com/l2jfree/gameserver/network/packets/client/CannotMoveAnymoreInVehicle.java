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
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.StopMoveInVehicle;
import com.l2jfree.gameserver.util.Broadcast;
import com.l2jfree.tools.geometry.Point3D;

/**
 * Similarly to CannotMoveAnymore, this one is sent when a character is on a boat.
 * 
 * @author Maktakien
 */
public record CannotMoveAnymoreInVehicle(int x, int y, int z, int heading, int boatId)
{
	public static CannotMoveAnymoreInVehicle read(PacketReader in)
	{
		int boatId = in.readD();
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		int heading = in.readD();
		return new CannotMoveAnymoreInVehicle(x, y, z, heading, boatId);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (player.isInBoat() && player.getBoat().getObjectId() == boatId)
		{
			player.setInBoatPosition(new Point3D(x, y, z));
			player.getPosition().setHeading(heading);
			StopMoveInVehicle stop = new StopMoveInVehicle(player, boatId);
			Broadcast.toSelfAndKnownPlayers(player, stop);
			//XXX: is PartyMemberPosition necessary here or it's auto when on boat?
		}
		
		session.actionFailed();
	}
}
