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

/** [C] A0 RequestBlock */
public record RequestBlock(int type, String name)
{
	private final static int BLOCK = 0;
	private final static int UNBLOCK = 1;
	private final static int BLOCKLIST = 2;
	private final static int ALLBLOCK = 3;
	private final static int ALLUNBLOCK = 4;
	
	public static RequestBlock read(PacketReader in)
	{
		int type = in.readD();
		
		String name = null;
		if (type == BLOCK || type == UNBLOCK)
			name = in.readS();
		return new RequestBlock(type, name);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		switch (type)
		{
			case BLOCK:
			{
				activeChar.getBlockList().add(name);
				break;
			}
			case UNBLOCK:
			{
				activeChar.getBlockList().remove(name);
				break;
			}
			case BLOCKLIST:
			{
				activeChar.getBlockList().sendListToOwner();
				break;
			}
			case ALLBLOCK:
			{
				activeChar.getBlockList().setBlockingAll(true);
				break;
			}
			case ALLUNBLOCK:
			{
				activeChar.getBlockList().setBlockingAll(false);
				break;
			}
		}
		
		session.actionFailed();
	}
}
