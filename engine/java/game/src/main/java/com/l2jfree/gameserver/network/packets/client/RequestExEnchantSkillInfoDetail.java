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

import com.l2jfree.gameserver.datatables.SkillTreeTable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ExEnchantSkillInfoDetail;

/**
 * Format (ch) ddd
 * c: (id) 0xD0
 * h: (subid) 0x31
 * d: skill id
 * d: skill lvl ?
 * d: ?
 * @author -Wooden-
 *
 */
public record RequestExEnchantSkillInfoDetail(int type, int skillLvl)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	private static final int TYPE_NORMAL_ENCHANT = 0;
	private static final int TYPE_SAFE_ENCHANT = 1;
	private static final int TYPE_UNTRAIN_ENCHANT = 2;
	private static final int TYPE_CHANGE_ENCHANT = 3;
	
	//private int _skillId;
	
	public static RequestExEnchantSkillInfoDetail read(PacketReader in)
	{
		int type = in.readD();
		/*_skillId = */in.readD();
		int skillLvl = in.readD();
		return new RequestExEnchantSkillInfoDetail(type, skillLvl);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		int bookId = 0;
		long reqCount = 0;
		// require book for first level
		int enchantLevel = skillLvl % 100;
		// OR going to Original level(untraining)
		// OR changing route - then require book
		if ((skillLvl > 100 && enchantLevel == 1) || (skillLvl < 100) || type == TYPE_CHANGE_ENCHANT
				|| type == TYPE_SAFE_ENCHANT || type == TYPE_UNTRAIN_ENCHANT)
		{
			switch (type)
			{
				case TYPE_NORMAL_ENCHANT:
					bookId = SkillTreeTable.NORMAL_ENCHANT_BOOK;
					reqCount = 1;
					break;
				case TYPE_SAFE_ENCHANT:
					bookId = SkillTreeTable.SAFE_ENCHANT_BOOK;
					reqCount = 1;
					break;
				case TYPE_UNTRAIN_ENCHANT:
					bookId = SkillTreeTable.UNTRAIN_ENCHANT_BOOK;
					reqCount = 1;
					break;
				case TYPE_CHANGE_ENCHANT:
					bookId = SkillTreeTable.CHANGE_ENCHANT_BOOK;
					reqCount = 1;
					break;
				default:
					_log.error("Unknown skill enchant type: " + type);
					session.send(ActionFailed.STATIC_PACKET);
					return;
			}
		}
		
		// send skill enchantment detail
		session.send(new ExEnchantSkillInfoDetail(bookId, reqCount));
		session.send(ActionFailed.STATIC_PACKET);
	}
}
