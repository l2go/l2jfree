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
package com.l2jfree.gameserver.network;

/**
 * A command that the client sends when a player clicks a link of a dialog, as the grammar of the commands. The text
 * is cut here and nowhere else; what a command is allowed to do stays with the one that handles it.
 */
public sealed interface Bypass
{
	/** The text the client sent, which the player must have been offered. */
	String command();
	
	/** {@code admin_...}: a command of the administration. */
	record Admin(String command) implements Bypass
	{
	}
	
	/** {@code come_here}: a game master calls the NPC that is targeted. */
	record ComeHere(String command) implements Bypass
	{
	}
	
	/** {@code show_clan_info <clan>}: the window of an alliance asks for the roster of a clan. */
	record ShowClanInfo(String command, String clanName) implements Bypass
	{
	}
	
	/** {@code player_help <path>}: a page of the help. */
	record PlayerHelp(String command, String path) implements Bypass
	{
	}
	
	/** {@code npc_<objectId>[_<action>]}: a link of an NPC. The action is null when the link has none. */
	record NpcLink(String command, int objectId, String action) implements Bypass
	{
	}
	
	/** {@code summon_<objectId>[_<action>]}: a link of a merchant summon. The action is null when the link has none. */
	record SummonLink(String command, int objectId, String action) implements Bypass
	{
	}
	
	/** An {@code npc_} or {@code summon_} link whose object id is not a number. */
	record MalformedLink(String command) implements Bypass
	{
	}
	
	/**
	 * A menu of the targeted NPC: the symbol menu and the manor menu. Only the symbol it draws is checked against the
	 * links the player was offered.
	 */
	record TargetMenu(String command, boolean offered) implements Bypass
	{
	}
	
	/** {@code Quest <name> [<event>]}: an event of a quest. */
	record QuestEvent(String command, String quest, String event) implements Bypass
	{
	}
	
	/** {@code OlympiadArenaChange...}: the choice of an arena of the Olympiad. */
	record OlympiadArena(String command) implements Bypass
	{
	}
	
	/** {@code _herolist}: the list of heroes. */
	record HeroList(String command) implements Bypass
	{
	}
	
	/** A command that no rule knows. */
	record Unknown(String command) implements Bypass
	{
	}
	
	/**
	 * Cuts a command. The rules are tried in the order below and the first that matches is the command, as the
	 * handler has always done; no input throws.
	 *
	 * @param command the text of the client
	 * @return the command
	 */
	static Bypass parse(String command)
	{
		if (command.startsWith("admin_"))
			return new Admin(command);
		if (command.equals("come_here"))
			return new ComeHere(command);
		if (command.startsWith("show_clan_info "))
			return new ShowClanInfo(command, command.substring(15));
		if (command.startsWith("player_help "))
			return new PlayerHelp(command, command.substring(12));
		if (command.startsWith("npc_"))
		{
			int end = command.indexOf('_', 5);
			Integer id = objectId(end > 0 ? command.substring(4, end) : command.substring(4));
			if (id == null)
				return new MalformedLink(command);
			return new NpcLink(command, id, end > 0 ? command.substring(end + 1) : null);
		}
		if (command.startsWith("summon_"))
		{
			int end = command.indexOf('_', 8);
			Integer id = objectId(end > 0 ? command.substring(7, end) : command.substring(7));
			if (id == null)
				return new MalformedLink(command);
			return new SummonLink(command, id, end > 0 ? command.substring(end + 1) : null);
		}
		if (command.equals("menu_select?ask=-16&reply=1"))
			return new TargetMenu(command, true);
		if (command.equals("menu_select?ask=-16&reply=2") || command.startsWith("manor_menu_select?"))
			return new TargetMenu(command, false);
		if (command.startsWith("Quest "))
		{
			String rest = command.substring(6).trim();
			int space = rest.indexOf(' ');
			if (space < 0)
				return new QuestEvent(command, rest, "");
			return new QuestEvent(command, rest.substring(0, space), rest.substring(space).trim());
		}
		if (command.startsWith("OlympiadArenaChange"))
			return new OlympiadArena(command);
		if (command.startsWith("_herolist"))
			return new HeroList(command);
		return new Unknown(command);
	}
	
	private static Integer objectId(String text)
	{
		try
		{
			return Integer.valueOf(text);
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}
}
