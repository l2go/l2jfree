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

import com.l2jfree.gameserver.datatables.ClanTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * This class ...
 * 
 */
public record RequestReplyStartPledgeWar(int answer)
{
	public static RequestReplyStartPledgeWar read(PacketReader in)
	{
		in.readS();
		int answer = in.readD();
		return new RequestReplyStartPledgeWar(answer);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		L2Player requestor = activeChar.getActiveRequester();
		if (requestor == null)
		{
			session.actionFailed();
			return;
		}
		
		if (answer == 1)
			ClanTable.getInstance().storeclanswars(requestor.getClanId(), activeChar.getClanId());
		else
			requestor.sendPacket(new SystemMessage(SystemMessageId.S1_WAR_PROCLAMATION_HAS_BEEN_REFUSED)
					.addString(activeChar.getClan().getName()));
		
		activeChar.setActiveRequester(null);
		requestor.onTransactionResponse();
		
		session.actionFailed();
	}
}
