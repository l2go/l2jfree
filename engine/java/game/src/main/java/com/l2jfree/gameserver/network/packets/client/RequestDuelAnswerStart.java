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
import com.l2jfree.gameserver.instancemanager.DuelManager;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/**
 * Format:(ch) ddd
 * @author  -Wooden-
 */
public record RequestDuelAnswerStart(int partyDuel, int response)
{
	//private int _unk1;
	
	public static RequestDuelAnswerStart read(PacketReader in)
	{
		int partyDuel = in.readD();
		/*_unk1 = */in.readD();
		int response = in.readD();
		return new RequestDuelAnswerStart(partyDuel, response);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		L2Player requestor = player.getActiveRequester();
		if (requestor == null)
		{
			session.actionFailed();
			return;
		}
		
		if (response == 1)
		{
			SystemMessage msg1 = null, msg2 = null;
			if (requestor.isInDuel())
			{
				msg1 = new SystemMessage(SystemMessageId.C1_CANNOT_DUEL_BECAUSE_C1_IS_ALREADY_ENGAGED_IN_A_DUEL);
				msg1.addString(requestor.getName());
				session.fail(msg1);
				return;
			}
			else if (player.isInDuel())
			{
				session.fail(SystemMessageId.YOU_ARE_UNABLE_TO_REQUEST_A_DUEL_AT_THIS_TIME);
				return;
			}
			
			if (partyDuel == 1)
			{
				msg1 = new SystemMessage(SystemMessageId.YOU_ACCEPTED_C1_CHALLENGE_TO_PARTY_DUEL);
				msg1.addString(requestor.getName());
				
				msg2 = new SystemMessage(SystemMessageId.C1_ACCEPTED_YOUR_CHALLENGE_TO_A_PARTY_DUEL);
				msg2.addString(player.getName());
			}
			else
			{
				msg1 =
						new SystemMessage(
								SystemMessageId.YOU_HAVE_ACCEPTED_C1_CHALLENGE_TO_A_DUEL_THE_DUEL_WILL_BEGIN_IN_A_FEW_MOMENTS);
				msg1.addString(requestor.getName());
				
				msg2 =
						new SystemMessage(
								SystemMessageId.C1_HAS_ACCEPTED_YOUR_CHALLENGE_TO_A_DUEL_THE_DUEL_WILL_BEGIN_IN_A_FEW_MOMENTS);
				msg2.addString(player.getName());
			}
			
			session.send(msg1);
			requestor.sendPacket(msg2);
			
			DuelManager.getInstance().addDuel(requestor, player, partyDuel);
		}
		else
		{
			SystemMessage msg;
			if (partyDuel == 1)
				msg = SystemMessageId.THE_OPPOSING_PARTY_HAS_DECLINED_YOUR_CHALLENGE_TO_A_DUEL.getSystemMessage();
			else
			{
				msg = new SystemMessage(SystemMessageId.C1_HAS_DECLINED_YOUR_CHALLENGE_TO_A_DUEL);
				msg.addString(player.getName());
			}
			requestor.sendPacket(msg);
		}
		
		session.actionFailed();
		
		player.setActiveRequester(null);
		requestor.onTransactionResponse();
	}
}
