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
import com.l2jfree.gameserver.model.party.L2Party;
import com.l2jfree.gameserver.model.skills.L2Skill;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExAskJoinMPCC;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/** [C] D0:06 RequestExAskJoinMPCC ch[s] */
public record RequestExAskJoinMPCC(String name)
{
	public static RequestExAskJoinMPCC read(PacketReader in)
	{
		String name = in.readS();
		return new RequestExAskJoinMPCC(name);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		L2Player player = L2World.getInstance().getPlayer(name);
		if (player == null)
		{
			session.fail(SystemMessageId.NO_USER_INVITED_TO_COMMAND_CHANNEL);
			return;
		}
		else if (!player.isInParty())
		{
			session.actionFailed();
			return;
		}
		
		L2Party activeParty = activeChar.getParty();
		L2Party invitedParty = player.getParty();
		if (!activeChar.isInParty())
		{
			session.fail(SystemMessageId.CANNOT_INVITE_TO_COMMAND_CHANNEL);
			return;
		}
		else if (activeParty.getLeader() != activeChar)
		{
			session.fail(SystemMessageId.COMMAND_CHANNEL_ONLY_FOR_PARTY_LEADER);
			return;
		}
		// invite yourself? ;)
		else if (activeParty.equals(player.getParty()))
		{
			session.actionFailed();
			return;
		}
		else if (invitedParty.isInCommandChannel())
		{
			session.fail(new SystemMessage(SystemMessageId.C1_ALREADY_MEMBER_OF_COMMAND_CHANNEL).addString(player
					.getName()));
			return;
		}
		
		if (activeParty.isInCommandChannel())
		{
			if (!activeParty.getCommandChannel().getChannelLeader().equals(activeChar))
			{
				session.fail(SystemMessageId.CANNOT_INVITE_TO_COMMAND_CHANNEL);
				return;
			}
			else
				tryInvite(session, invitedParty, false);
		}
		else
			tryInvite(session, invitedParty, true);
		
		session.actionFailed();
	}
	
	private final void tryInvite(Session session, L2Party invited, boolean newCC)
	{
		L2Player activeChar = session.player();
		if (newCC)
		{
			if (!canCreateCC(activeChar))
			{
				session.send(SystemMessageId.CANNOT_INVITE_TO_COMMAND_CHANNEL);
				return;
			}
		}
		
		L2Player contact = invited.getLeader();
		if (!contact.isProcessingRequest())
		{
			activeChar.onTransactionRequest(contact);
			SystemMessage sm = new SystemMessage(SystemMessageId.C1_INVITING_YOU_TO_COMMAND_CHANNEL_CONFIRM);
			sm.addString(activeChar.getName());
			contact.sendPacket(sm);
			contact.sendPacket(new ExAskJoinMPCC(activeChar.getName()));
		}
		else
			session.send(new SystemMessage(SystemMessageId.C1_IS_BUSY_TRY_LATER).addString(contact.getName()));
	}
	
	private final boolean canCreateCC(L2Player creator)
	{
		if (creator == null)
			return false;
		
		for (L2Skill s : creator.getClan().getAllSkills())
			if (s.getId() == 391 && s.checkCondition(creator, creator))
				return true;
		
		// TODO: revise! 8871 Strategy Guide. Should be destroyed after successful invite?
		return creator.destroyItemByItemId("MPCC Creation", 8871, 1, creator, true);
	}
}
