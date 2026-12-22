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
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.clan.L2ClanMember;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet sent by the client when a player/clan leader requests a
 * new title.
 * 
 */
public record RequestGiveNickName(String target, String title)
{
	public static RequestGiveNickName read(PacketReader in)
	{
		String target = in.readS();
		String title = in.readS();
		return new RequestGiveNickName(target, title);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		if (activeChar.getName().equals(target) && (activeChar.isGM() || activeChar.isNoble()))
		{
			setTitle(session, activeChar);
			session.actionFailed();
			return;
		}
		else if (!L2Clan.checkPrivileges(activeChar, L2Clan.CP_CL_GIVE_TITLE))
		{
			session.fail(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
			return;
		}
		else if (activeChar.getClan().getLevel() < 3)
		{
			session.fail(SystemMessageId.CLAN_LVL_3_NEEDED_TO_ENDOWE_TITLE);
			return;
		}
		else if (!Settings.current().server().titleTemplate().matcher(title).matches() || title.length() > 128)
		{
			session.fail(SystemMessageId.PLEASE_INPUT_TITLE_LESS_128_CHARACTERS);
			return;
		}
		
		L2ClanMember targetMember = activeChar.getClan().getClanMember(target);
		if (targetMember == null)
		{
			session.fail(SystemMessageId.TARGET_MUST_BE_IN_CLAN);
			return;
		}
		L2Player target = targetMember.getPlayerInstance();
		if (target == null)
		{
			session.fail(SystemMessageId.TARGET_IS_NOT_FOUND_IN_THE_GAME);
			return;
		}
		
		setTitle(session, target);
		
		session.actionFailed();
	}
	
	private final void setTitle(Session session, L2Player target)
	{
		target.setTitle(title);
		target.sendPacket(SystemMessageId.TITLE_CHANGED);
		target.broadcastTitleInfo();
		if (target != session.player())
		{
			SystemMessage sm = new SystemMessage(SystemMessageId.CLAN_MEMBER_C1_TITLE_CHANGED_TO_S2);
			sm.addString(target.getName());
			sm.addString(target.getTitle());
			session.send(sm);
		}
	}
}
