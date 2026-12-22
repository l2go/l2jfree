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
 * This packet is sent by the client once the player confirms
 * a new clan name in a dialog opened by ExNeedToChangeName.
 * @author savormix
 */
@SuppressWarnings("unused")
/** RequestExChangeName */
public record RequestExChangeName(int unk1, int unk2, String name)
{
	public static RequestExChangeName read(PacketReader in)
	{
		int unk1 = in.readD(); // always 1?
		String name = in.readS(); // new name
		int unk2 = in.readD(); // always 0?
		return new RequestExChangeName(unk1, unk2, name);
	}
	
	public void handle(Session session)
	{
		session.fail(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
	}
}
