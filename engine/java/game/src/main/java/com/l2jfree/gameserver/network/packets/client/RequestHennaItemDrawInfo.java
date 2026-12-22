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

import com.l2jfree.gameserver.datatables.HennaTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.items.templates.L2Henna;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.HennaItemDrawInfo;

/**
 * RequestHennaItemDrawInfo
 * Format cd
 */
public record RequestHennaItemDrawInfo(int symbolId)
{
	public static RequestHennaItemDrawInfo read(PacketReader in)
	{
		int symbolId = in.readD();
		return new RequestHennaItemDrawInfo(symbolId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null || symbolId == 0) // 0 = player closed window
			return;
		
		L2Henna template = HennaTable.getInstance().getTemplate(symbolId);
		if (template == null)
		{
			session.fail(SystemMessageId.SYMBOL_NOT_FOUND);
			return;
		}
		
		session.send(new HennaItemDrawInfo(template, activeChar));
		
		session.actionFailed();
	}
}
