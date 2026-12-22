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
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SocialAction;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.util.FloodProtector;
import com.l2jfree.gameserver.util.FloodProtector.Protected;
import com.l2jfree.gameserver.util.Util;

/**
 * This class ...
 * 
 */
public record RequestSocialAction(int actionId)
{
	// format  cd
	
	/**
	 * packet type id 0x1b
	 * format:		cd
	 * @param decrypt
	 */
	public static RequestSocialAction read(PacketReader in)
	{
		int actionId = in.readD();
		return new RequestSocialAction(actionId);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (!FloodProtector.tryPerformAction(activeChar, Protected.SOCIAL))
			return;
		
		// check if its the actionId is allowed
		else if (actionId < 2 || actionId > 14)
		{
			Util.handleIllegalPlayerAction(activeChar, "Warning!! Character " + activeChar.getName() + " of account "
					+ activeChar.getAccountName() + " requested an internal Social Action.", Settings.current().options().defaultPunish());
			session.actionFailed();
			return;
		}
		
		// You cannot do anything else while fishing
		else if (activeChar.isFishing())
		{
			session.fail(SystemMessageId.CANNOT_DO_WHILE_FISHING_3);
			return;
		}
		
		else if (activeChar.isSitting() || activeChar.getActiveRequester() != null || activeChar.isAlikeDead()
				|| activeChar.isCastingNow() || activeChar.isCastingSimultaneouslyNow()
				|| activeChar.getAI().getIntention() != CtrlIntention.AI_INTENTION_IDLE
				|| (activeChar.isAllSkillsDisabled() && !activeChar.isInDuel()))
		{
			session.actionFailed();
			return;
		}
		
		activeChar.broadcastPacket(new SocialAction(activeChar.getObjectId(), actionId));
		
		session.actionFailed();
	}
}
