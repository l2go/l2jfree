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
import com.l2jfree.gameserver.model.L2ShortCut;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ShortCutRegister;

/**
 * This class ...
 * 
 */
public record RequestShortCutReg(int type, int id, int slot, int page, int lvl, int characterType)
{
	/**
	 * packet type id 0x33
	 * format:		cdddd
	 * @param rawPacket
	 */
	public static RequestShortCutReg read(PacketReader in)
	{
		int type = in.readD();
		int position = in.readD();
		int id = in.readD();
		int lvl = in.readD();
		int characterType = in.readD();
		
		int slot = position % 12;
		int page = position / 12;
		return new RequestShortCutReg(type, id, slot, page, lvl, characterType);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (page > 10 || page < 0)
		{
			session.actionFailed();
			return;
		}
		
		switch (type)
		{
			case 0x01: // item
			case 0x02: // skill
			case 0x03: // action
			case 0x04: // macro
			case 0x05: // recipe
			case 0x06: // Teleport Bookmark
			{
				L2ShortCut sc = new L2ShortCut(slot, page, type, id, lvl, characterType);
				session.send(new ShortCutRegister(sc));
				activeChar.registerShortCut(sc);
				break;
			}
		}
		
		session.actionFailed();
	}
}
