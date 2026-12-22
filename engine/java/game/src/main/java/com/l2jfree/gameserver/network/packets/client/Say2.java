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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.settings.Settings;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.handler.ChatHandler;
import com.l2jfree.gameserver.handler.IChatHandler;
import com.l2jfree.gameserver.handler.VoicedCommandHandler;
import com.l2jfree.gameserver.model.restriction.AvailableRestriction;
import com.l2jfree.gameserver.model.restriction.ObjectRestrictions;
import com.l2jfree.gameserver.model.zone.L2Zone;
import com.l2jfree.gameserver.network.SystemChatChannelId;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.util.Util;

/**
 * This class represents a packet sent by the client when a chat message is entered.
 */
public record Say2(String text, SystemChatChannelId type, String target)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final Logger _logChat = LoggerFactory.getLogger("chat");
	
	private static final String[] LINKED_ITEM = { "Type=", "ID=", "Color=", "Underline=", "Title=" };
	
	public static Say2 read(PacketReader in)
	{
		String text = in.readS();
		SystemChatChannelId type = SystemChatChannelId.getChatType(in.readD());
		String target = type == SystemChatChannelId.Chat_Tell ? in.readS() : null;
		return new Say2(text, type, target);
	}
	
	public void handle(Session session)
	{
		SystemChatChannelId type = this.type;
		String text = this.text;
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		// If no or wrong channel is used - punish/return
		switch (type)
		{
			case Chat_None:
			case Chat_Announce:
			case Chat_Critical_Announce:
			case Chat_System:
			case Chat_Custom:
				if (Settings.current().options().autoBanClientEmulators())
					Util.handleIllegalPlayerAction(activeChar, "Bot usage for chatting with wrong type by "
							+ activeChar);
				else
					session.actionFailed();
				return;
		}
		
		if (Settings.current().runtime().disableAllChat())
		{
			session.fail(SystemMessageId.GM_NOTICE_CHAT_DISABLED);
			return;
		}
		
		switch (type)
		{
			case Chat_GM_Pet:
			case Chat_User_Pet:
			case Chat_Tell:
				break;
			default:
				// If player is chat banned
				if (ObjectRestrictions.getInstance().checkRestriction(activeChar, AvailableRestriction.PlayerChat))
				{
					session.fail(SystemMessageId.CHATTING_IS_CURRENTLY_PROHIBITED);
					return;
				}
		}
		
		if (activeChar.isCursedWeaponEquipped())
		{
			switch (type)
			{
				case Chat_Shout:
				case Chat_Market:
					session.fail(SystemMessageId.SHOUT_AND_TRADE_CHAT_CANNOT_BE_USED_WHILE_POSSESSING_CURSED_WEAPON);
					return;
			}
		}
		
		switch (type)
		{
			case Chat_GM_Pet:
			case Chat_User_Pet:
			case Chat_Normal:
				break;
			default:
				// If player is jailed
				if ((activeChar.isInJail() || activeChar.isInsideZone(L2Zone.FLAG_JAIL)) && Settings.current().other().jailDisableChat()
						&& !activeChar.isGM())
				{
					session.fail(SystemMessageId.REPORTED_CHAT_NOT_ALLOWED);
					return;
				}
		}
		
		// If Petition and GM use GM_Petition Channel
		if (type == SystemChatChannelId.Chat_User_Pet && activeChar.isGM())
			type = SystemChatChannelId.Chat_GM_Pet;
		
		switch (type)
		{
			case Chat_Normal:
			case Chat_Shout:
			case Chat_Market:
				if (!Settings.current().gm().chatInvisible() && activeChar.getAppearance().isInvisible())
				{
					session.fail(SystemMessageId.NOT_CHAT_WHILE_INVISIBLE);
					return;
				}
		}
		
		if (text.isEmpty())
		{
			if (Settings.current().options().autoBanClientEmulators())
				Util.handleIllegalPlayerAction(activeChar, "Bot usage for chatting with empty messages by "
						+ activeChar);
			else
				session.actionFailed();
			
			_log.warn(activeChar.getName() + ": sending empty text. Possible packet hack!");
			return;
		}
		
		//Under no circumstances the official client will send a 400 character message
		//If there are no linked items in the message, you can only input 105 characters
		if (text.length() > 400 || (text.length() > 105 && !containsLinkedItems()))
		{
			if (Settings.current().options().autoBanClientEmulators())
				Util.handleIllegalPlayerAction(activeChar, "Bot usage for chatting with too long messages by "
						+ activeChar);
			else
				session.fail(SystemMessageId.DONT_SPAM);
			//prevent crashing official clients
			return;
		}
		
		int oldLength = text.length();
		
		text = text.replaceAll("\\\\n", "");
		
		if (oldLength != text.length())
			activeChar.sendPacket(SystemMessageId.DONT_SPAM);
		
		// Say Filter implementation
		if (Settings.current().options().useSayFilter())
			for (Pattern pattern : Settings.current().sayFilter().patterns())
				text = pattern.matcher(text).replaceAll("-_-");
		
		if (VoicedCommandHandler.getInstance().useVoicedCommand(text, activeChar))
		{
			session.actionFailed();
			return;
		}
		
		// Some custom implementation to show how to add channels
		// (for me Chat_System is used for emotes - further informations
		// in ChatSystem.java)
		//		text.length() >= 5 &&
		//		type == SystemChatChannelId.Chat_Normal)
		//
		
		// Log chat to file
		if (Settings.current().options().logChat())
		{
			if (type == SystemChatChannelId.Chat_Tell)
				_logChat.info(type.getName() + "[" + activeChar.getName() + " to " + target + "] " + text);
			else
				_logChat.info(type.getName() + "[" + activeChar.getName() + "] " + text);
		}
		
		IChatHandler ich = ChatHandler.getInstance().getChatHandler(type);
		if (ich != null)
			ich.useChatHandler(activeChar, target, type, text);
		
		session.actionFailed();
	}
	
	private boolean containsLinkedItems()
	{
		for (int i = 0; i < LINKED_ITEM.length; i++)
			if (!text.contains(LINKED_ITEM[i]))
				return false;
		return true;
	}
}
