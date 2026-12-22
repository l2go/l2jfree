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
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.GMHennaInfo;
import com.l2jfree.gameserver.network.packets.server.GMViewCharacterInfo;
import com.l2jfree.gameserver.network.packets.server.GMViewItemList;
import com.l2jfree.gameserver.network.packets.server.GMViewPledgeInfo;
import com.l2jfree.gameserver.network.packets.server.GMViewQuestInfo;
import com.l2jfree.gameserver.network.packets.server.GMViewSkillInfo;
import com.l2jfree.gameserver.network.packets.server.GMViewWarehouseWithdrawList;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet that is sent whenever a GM clicks something
 * player-related in the ALT+G menu.
 */
public record RequestGMCommand(String targetName, int command)
{
	//private final int _unknown;
	
	public static RequestGMCommand read(PacketReader in)
	{
		String targetName = in.readS();
		int command = in.readD();
		/*_unknown  = */in.readD();
		return new RequestGMCommand(targetName, command);
	}
	
	public void handle(Session session)
	{
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		if (activeChar.getAccessLevel() < Settings.current().gm().canAltG())
		{
			session.actionFailed();
			return;
		}
		
		L2Player player = L2World.getInstance().getPlayer(targetName);
		if (player == null)
		{
			session.fail(SystemMessageId.TARGET_IS_NOT_FOUND_IN_THE_GAME);
			return;
		}
		
		switch (command)
		{
			case 1: // player status
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewCharacterInfo())
				{
					session.send(new GMViewCharacterInfo(player));
					session.send(new GMHennaInfo(player));
				}
				break;
			}
			case 2: // player clan
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewClanInfo() && player.getClan() != null)
					session.send(new GMViewPledgeInfo(player.getClan(), player));
				break;
			}
			case 3: // player skills
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewSkillInfo())
					session.send(new GMViewSkillInfo(player));
				break;
			}
			case 4: // player quests
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewQuestList())
					session.send(new GMViewQuestInfo(player));
				break;
			}
			case 5: // player inventory
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewItemList())
				{
					session.send(new GMViewItemList(player));
					session.send(new GMHennaInfo(player));
				}
				break;
			}
			case 6: // player warehouse
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().viewWarehouseWithdrawList())
					session.send(new GMViewWarehouseWithdrawList(player));
				break;
			}
		}
		
		session.actionFailed();
	}
}
