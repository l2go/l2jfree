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

import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;

/**
 * Format: (c) ddd
 * d: dx
 * d: dy
 * d: dz
 * @author -Wooden-
 */
public record MoveWithDelta()
{
	//	private int _dx;
	//	private int _dy;
	//	private int _dz;
	
	public static MoveWithDelta read(PacketReader in)
	{
		/*_dx =*/in.readD();
		/*_dy =*/in.readD();
		/*_dz =*/in.readD();
		return new MoveWithDelta();
	}
	
	public void handle(Session session)
	{
		// TODO: implement (no message since this packet is sent while moving?)
		session.send(ActionFailed.STATIC_PACKET);
	}
}
