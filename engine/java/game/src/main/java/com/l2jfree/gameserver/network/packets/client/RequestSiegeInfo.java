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

import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/**
 * Format: (c)
 * (no data, trigger)
 * @author  -Wooden-
 * 
 */
public record RequestSiegeInfo()
{
	public static RequestSiegeInfo read(PacketReader in)
	{
		// trigger
		return new RequestSiegeInfo();
	}
	
	public void handle(Session session)
	{
		// TODO this
		session.fail(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
	}
}
