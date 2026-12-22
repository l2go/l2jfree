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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.zone.L2Zone;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExValidateLocationInAirShip;
import com.l2jfree.gameserver.network.packets.server.ValidateLocation;
import com.l2jfree.gameserver.network.packets.server.ValidateLocationInVehicle;
import com.l2jfree.gameserver.settings.Settings;

/**
 * Sent by client during movement.
 */
public record ValidatePosition(int x, int y, int z, int heading)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	// usually 0
	//private int _unk;
	
	public static ValidatePosition read(PacketReader in)
	{
		int x = in.readD();
		int y = in.readD();
		int z = in.readD();
		int heading = in.readD();
		/*_unk = */in.readD();
		return new ValidatePosition(x, y, z, heading);
	}
	
	public void handle(Session session)
	{
		final L2Player activeChar = session.player();
		if (activeChar == null || activeChar.isTeleporting() || activeChar.isDead())
			return;
		
		final int realX = activeChar.getX();
		final int realY = activeChar.getY();
		final int realZ = activeChar.getZ();
		
		if (x == 0 && y == 0)
		{
			if (realX != 0) // in this case this seems like a client error
				return;
		}
		
		final double dx = x - realX;
		final double dy = y - realY;
		final double dz = z - realZ;
		final double diffSq = (dx * dx + dy * dy);
		
		if (Settings.current().options().developer())
		{
			_log.info("client pos: " + x + " " + y + " " + z + " head " + heading);
			_log.info("server pos: " + realX + " " + realY + " " + realZ + " head " + activeChar.getHeading());
		}
		
		if (activeChar.isFlying() || activeChar.isInsideZone(L2Zone.FLAG_WATER))
		{
			activeChar.getPosition().setXYZ(realX, realY, z);
			if (diffSq > 90000) // validate packet, may also cause z bounce if close to land
			{
				if (activeChar.isInBoat())
					session.send(new ValidateLocationInVehicle(activeChar));
				else if (activeChar.isInAirShip())
					session.send(new ExValidateLocationInAirShip(activeChar));
				else
					session.send(new ValidateLocation(activeChar));
			}
		}
		else if (diffSq < 250000) // if too large, messes observation
		{
			if (Settings.current().options().coordSynchronize() == -1) // Only Z coordinate synced to server, mainly used when no geodata but can be used also with geodata
			{
				activeChar.getPosition().setXYZ(realX, realY, z);
			}
			else if (Settings.current().options().coordSynchronize() == 1) // Trusting also client x, y coordinates (should not be used with geodata)
			{
				if (!activeChar.isMoving() || !activeChar.validateMovementHeading(heading)) // Heading changed on client = possible obstacle
				{
					// character is not moving, take coordinates from client
					if (diffSq < 2500) // 50*50 - attack won't work fluently if even small differences are corrected
						activeChar.getPosition().setXYZ(realX, realY, z);
					else
						activeChar.getPosition().setXYZ(x, y, z);
				}
				else
					activeChar.getPosition().setXYZ(realX, realY, z);
				activeChar.setHeading(heading);
			}
			// Sync 2 (or other),
			// intended for geodata. Sends a validation packet to client
			// when too far from server calculated true coordinate.
			// Due to geodata/zone errors, some Z axis checks are made. (maybe a temporary solution)
			// Important: this code part must work together with L2Creature.updatePosition
			else if (Settings.current().geodata().geoData() > 0 && (diffSq > 10000 || Math.abs(dz) > 200))
			{
				if (Math.abs(dz) > 200 && Math.abs(dz) < 1500 && Math.abs(z - activeChar.getClientZ()) < 800)
				{
					activeChar.getPosition().setXYZ(realX, realY, z);
				}
				else
				{
					if (Settings.current().options().developer())
						_log.info(activeChar.getName() + ": Synchronizing position Server --> Client");
					if (activeChar.isInBoat())
						session.send(new ValidateLocationInVehicle(activeChar));
					else if (activeChar.isInAirShip())
						session.send(new ExValidateLocationInAirShip(activeChar));
					else
						session.send(new ValidateLocation(activeChar));
				}
			}
		}
		
		activeChar.setClientX(x);
		activeChar.setClientY(y);
		activeChar.setClientZ(z);
		activeChar.setClientHeading(heading); // No real need to validate heading.
	}
}
