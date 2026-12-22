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

import com.l2jfree.gameserver.settings.Settings;
import java.util.StringTokenizer;

import com.l2jfree.gameserver.datatables.ClanTable;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.gameobjects.instance.L2MerchantSummonInstance;
import com.l2jfree.gameserver.handler.AdminCommandHandler;
import com.l2jfree.gameserver.model.L2CharPosition;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.model.olympiad.Olympiad;
import com.l2jfree.gameserver.model.restriction.global.GlobalRestrictions;
import com.l2jfree.gameserver.network.Bypass;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.ExHeroList;
import com.l2jfree.gameserver.network.packets.server.GMViewPledgeInfo;
import com.l2jfree.gameserver.network.packets.server.NpcHtmlMessage;
import com.l2jfree.network.InvalidPacketException;

/**
 * This class represents a packet sent when player clicks a link in the chat dialog.
 * In HTML files it is <a action="bypass -h command"/>
 * 
 */
public class RequestBypassToServer extends L2ClientPacket
{
	private static final String _C__21_REQUESTBYPASSTOSERVER = "[C] 21 RequestBypassToServer";
	
	// S
	private String _command;
	
	@Override
	protected void readImpl()
	{
		_command = readS();
	}
	
	@Override
	protected void runImpl() throws InvalidPacketException
	{
		L2Player activeChar = getClient().getActiveChar();
		if (activeChar == null)
			return;
		
		switch (Bypass.parse(_command))
		{
			case Bypass.Admin admin -> AdminCommandHandler.getInstance().useAdminCommand(activeChar, admin.command());
			case Bypass.ComeHere call ->
			{
				if (activeChar.getAccessLevel() >= Settings.current().gm().accessLevel())
					comeHere(activeChar);
			}
			case Bypass.ShowClanInfo info ->
			{
				// The alliance window builds this bypass. Anyone else, and an unknown name, must not
				// receive the roster. A null clan used to throw inside the packet and drop the session.
				L2Clan clan = ClanTable.getInstance().getClanByName(info.clanName());
				if (!mayViewClanRoster(activeChar, clan))
				{
					activeChar.sendPacket(ActionFailed.STATIC_PACKET);
					return;
				}
				activeChar.sendPacket(new GMViewPledgeInfo(clan, activeChar));
			}
			case Bypass.PlayerHelp help -> playerHelp(activeChar, help.path());
			case Bypass.NpcLink link ->
			{
				activeChar.validateBypass(link.command());
				
				L2Npc npc = activeChar.getTarget(L2Npc.class, link.objectId());
				
				if (npc != null && link.action() != null
						&& activeChar.isInsideRadius(npc, L2Npc.INTERACTION_DISTANCE, false, false))
				{
					if (!GlobalRestrictions.onBypassFeedback(npc, activeChar, link.action()))
						npc.onBypassFeedback(activeChar, link.action());
				}
				
				sendPacket(ActionFailed.STATIC_PACKET);
			}
			case Bypass.SummonLink link ->
			{
				activeChar.validateBypass(link.command());
				
				L2MerchantSummonInstance summon = activeChar.getTarget(L2MerchantSummonInstance.class, link.objectId());
				
				if (summon != null && link.action() != null
						&& activeChar.isInsideRadius(summon, L2Npc.INTERACTION_DISTANCE, false, false))
				{
					summon.onBypassFeedback(activeChar, link.action());
				}
				activeChar.sendPacket(ActionFailed.STATIC_PACKET);
			}
			case Bypass.MalformedLink link -> activeChar.validateBypass(link.command());
			case Bypass.TargetMenu menu ->
			{
				// the symbol is checked against the links the player was offered, the other menus are not
				if (menu.offered())
					activeChar.validateBypass(menu.command());
				
				L2Object object = activeChar.getTarget();
				if (object instanceof L2Npc)
					((L2Npc)object).onBypassFeedback(activeChar, menu.command());
			}
			case Bypass.QuestEvent quest ->
			{
				activeChar.validateBypass(quest.command());
				activeChar.processQuestEvent(quest.quest(), quest.event());
			}
			case Bypass.OlympiadArena arena -> Olympiad.bypassChangeArena(arena.command(), activeChar);
			case Bypass.HeroList heroes -> activeChar.sendPacket(new ExHeroList());
			case Bypass.Unknown unknown ->
			{
			}
		}
		
		sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	/** A GM, or a member of the same alliance. Two clans with no alliance do not match. */
	private static boolean mayViewClanRoster(L2Player player, L2Clan clan)
	{
		if (clan == null)
			return false;
		if (player.getAccessLevel() >= Settings.current().gm().accessLevel())
			return true;
		int allyId = player.getAllyId();
		return allyId > 0 && allyId == clan.getAllyId();
	}
	
	private void comeHere(L2Player activeChar)
	{
		L2Object obj = activeChar.getTarget();
		if (obj instanceof L2Npc)
		{
			L2Npc temp = (L2Npc)obj;
			temp.setTarget(activeChar);
			temp.getAI().setIntention(CtrlIntention.AI_INTENTION_MOVE_TO,
					new L2CharPosition(activeChar.getX(), activeChar.getY(), activeChar.getZ(), 0));
		}
	}
	
	private void playerHelp(L2Player activeChar, String path)
	{
		if (path.indexOf("..") != -1)
			return;
		
		StringTokenizer st = new StringTokenizer(path);
		String[] cmd = st.nextToken().split("#");
		
		if (cmd.length > 1)
		{
			int itemId = 0;
			itemId = Integer.parseInt(cmd[1]);
			String filename = "data/html/help/" + cmd[0];
			NpcHtmlMessage html = new NpcHtmlMessage(1, itemId);
			html.setFile(filename);
			html.disableValidation();
			activeChar.sendPacket(html);
		}
		else
		{
			String filename = "data/html/help/" + path;
			NpcHtmlMessage html = new NpcHtmlMessage(1);
			html.setFile(filename);
			html.disableValidation();
			activeChar.sendPacket(html);
		}
	}
	
	@Override
	public String getType()
	{
		return _C__21_REQUESTBYPASSTOSERVER;
	}
}
