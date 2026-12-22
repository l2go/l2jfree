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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.L2Macro;
import com.l2jfree.gameserver.model.L2Macro.L2MacroCmd;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] C1 RequestMakeMacro */
public record RequestMakeMacro(L2Macro macro, int commandsLenght)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final int MAX_MACRO_LENGTH = 12;
	
	/**
	 * packet type id 0xc1
	 * 
	 * sample
	 * 
	 * c1
	 * d // id
	 * S // macro name
	 * S // unknown  desc
	 * S // unknown  acronym
	 * c // icon
	 * c // count
	 * 
	 * c // entry
	 * c // type
	 * d // skill id
	 * c // shortcut id
	 * S // command name
	 * 
	 * format:		cdSSScc (ccdcS)
	 * @param decrypt
	 */
	public static RequestMakeMacro read(PacketReader in)
	{
		int commandsLenght = 0;
		int _id = in.readD();
		String _name = in.readS();
		String _desc = in.readS();
		String _acronym = in.readS();
		int _icon = in.readC();
		int _count = in.readC();
		if (_count > MAX_MACRO_LENGTH)
			_count = MAX_MACRO_LENGTH;
		
		L2MacroCmd[] commands = new L2MacroCmd[_count];
		if (_log.isDebugEnabled())
			_log.debug("Make macro id:" + _id + "\tname:" + _name + "\tdesc:" + _desc + "\tacronym:" + _acronym
					+ "\ticon:" + _icon + "\tcount:" + _count);
		for (int i = 0; i < _count; i++)
		{
			int entry = in.readC();
			int type = in.readC(); // 1 = skill, 3 = action, 4 = shortcut
			int d1 = in.readD(); // skill or page number for shortcuts
			int d2 = in.readC();
			String command = in.readS();
			commandsLenght += command.length();
			commands[i] = new L2MacroCmd(entry, type, d1, d2, command);
			if (_log.isDebugEnabled())
				_log.debug("entry:" + entry + "\ttype:" + type + "\td1:" + d1 + "\td2:" + d2 + "\tcommand:" + command);
		}
		L2Macro macro = new L2Macro(_id, _icon, _name, _desc, _acronym, commands);
		return new RequestMakeMacro(macro, commandsLenght);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		if (commandsLenght > 255)
		{
			//Invalid macro. Refer to the Help file for instructions.
			player.sendPacket(SystemMessageId.INVALID_MACRO);
			return;
		}
		if (player.getMacroses().getAllMacroses().length > 48)
		{
			// In CT1, players are able to create up to 48 macros.
			player.sendPacket(SystemMessageId.YOU_MAY_CREATE_UP_TO_48_MACROS);
			return;
		}
		if (macro.name.length() == 0)
		{
			//Enter the name of the macro.
			player.sendPacket(SystemMessageId.ENTER_THE_MACRO_NAME);
			return;
		}
		if (macro.descr.length() > 32)
		{
			//Macro descriptions may contain up to 32 characters.
			player.sendPacket(SystemMessageId.MACRO_DESCRIPTION_MAX_32_CHARS);
			return;
		}
		player.registerMacro(macro);
	}
	
	/* (non-Javadoc)
	 * @see com.l2jfree.gameserver.clientpackets.ClientBasePacket#getType()
	 */
}
