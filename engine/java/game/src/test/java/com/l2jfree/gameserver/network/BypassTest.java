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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BypassTest
{
	@Test
	@DisplayName("an admin command is an admin command")
	void admin()
	{
		assertThat(Bypass.parse("admin_menu")).isEqualTo(new Bypass.Admin("admin_menu"));
	}
	
	@Test
	@DisplayName("come_here is a call only when it is the whole text")
	void comeHere()
	{
		assertThat(Bypass.parse("come_here")).isEqualTo(new Bypass.ComeHere("come_here"));
		assertThat(Bypass.parse("come_here now")).isEqualTo(new Bypass.Unknown("come_here now"));
	}
	
	@Test
	@DisplayName("the roster of a clan is asked by the name after the space")
	void showClanInfo()
	{
		assertThat(Bypass.parse("show_clan_info Red Hawks")).isEqualTo(new Bypass.ShowClanInfo("show_clan_info Red Hawks", "Red Hawks"));
		assertThat(Bypass.parse("show_clan_info")).isEqualTo(new Bypass.Unknown("show_clan_info"));
	}
	
	@Test
	@DisplayName("a help page is the text after the space")
	void playerHelp()
	{
		assertThat(Bypass.parse("player_help main.htm")).isEqualTo(new Bypass.PlayerHelp("player_help main.htm", "main.htm"));
	}
	
	@Test
	@DisplayName("an NPC link has the object id and the action after it")
	void npcLink()
	{
		assertThat(Bypass.parse("npc_268435456_Chat 0")).isEqualTo(new Bypass.NpcLink("npc_268435456_Chat 0", 268435456, "Chat 0"));
		assertThat(Bypass.parse("npc_268435456")).isEqualTo(new Bypass.NpcLink("npc_268435456", 268435456, null));
		assertThat(Bypass.parse("npc_268435456_")).isEqualTo(new Bypass.NpcLink("npc_268435456_", 268435456, ""));
	}
	
	@Test
	@DisplayName("a link whose id is not a number is malformed, and it is still a link that must have been offered")
	void malformedLink()
	{
		assertThat(Bypass.parse("npc_abc_Chat")).isEqualTo(new Bypass.MalformedLink("npc_abc_Chat"));
		assertThat(Bypass.parse("npc_")).isEqualTo(new Bypass.MalformedLink("npc_"));
		assertThat(Bypass.parse("summon_x")).isEqualTo(new Bypass.MalformedLink("summon_x"));
		assertThat(Bypass.parse("npc_99999999999_Chat")).isEqualTo(new Bypass.MalformedLink("npc_99999999999_Chat"));
	}
	
	@Test
	@DisplayName("a summon link has the object id and the action after it")
	void summonLink()
	{
		assertThat(Bypass.parse("summon_5_Buy 1")).isEqualTo(new Bypass.SummonLink("summon_5_Buy 1", 5, "Buy 1"));
		assertThat(Bypass.parse("summon_5")).isEqualTo(new Bypass.SummonLink("summon_5", 5, null));
	}
	
	@Test
	@DisplayName("the symbol menu is checked against the offered links and the other menus are not")
	void targetMenus()
	{
		assertThat(Bypass.parse("menu_select?ask=-16&reply=1")).isEqualTo(new Bypass.TargetMenu("menu_select?ask=-16&reply=1", true));
		assertThat(Bypass.parse("menu_select?ask=-16&reply=2")).isEqualTo(new Bypass.TargetMenu("menu_select?ask=-16&reply=2", false));
		assertThat(Bypass.parse("manor_menu_select?ask=1")).isEqualTo(new Bypass.TargetMenu("manor_menu_select?ask=1", false));
		assertThat(Bypass.parse("menu_select?ask=-16&reply=3")).isEqualTo(new Bypass.Unknown("menu_select?ask=-16&reply=3"));
	}
	
	@Test
	@DisplayName("a quest event has the quest and the event, trimmed")
	void questEvent()
	{
		assertThat(Bypass.parse("Quest q_one")).isEqualTo(new Bypass.QuestEvent("Quest q_one", "q_one", ""));
		assertThat(Bypass.parse("Quest  q_one   talk 1 ")).isEqualTo(new Bypass.QuestEvent("Quest  q_one   talk 1 ", "q_one", "talk 1"));
		assertThat(Bypass.parse("Quest ")).isEqualTo(new Bypass.QuestEvent("Quest ", "", ""));
	}
	
	@Test
	@DisplayName("the arena of the Olympiad and the list of heroes")
	void olympiadAndHeroes()
	{
		assertThat(Bypass.parse("OlympiadArenaChange 2")).isEqualTo(new Bypass.OlympiadArena("OlympiadArenaChange 2"));
		assertThat(Bypass.parse("_herolist")).isEqualTo(new Bypass.HeroList("_herolist"));
	}
	
	@Test
	@DisplayName("a text that no rule knows is unknown")
	void unknown()
	{
		assertThat(Bypass.parse("")).isEqualTo(new Bypass.Unknown(""));
		assertThat(Bypass.parse("Admin_menu")).isEqualTo(new Bypass.Unknown("Admin_menu"));
	}
	
	private static final String[] PIECES = { "admin_", "come_here", "show_clan_info ", "player_help ", "npc_", "summon_", "menu_select?ask=-16&reply=1",
			"menu_select?ask=-16&reply=2", "manor_menu_select?", "Quest ", "OlympiadArenaChange", "_herolist", "_", " ", "0", "7", "-3", "2147483648",
			"abc", "\u0000", "\uD83D\uDE00", "Chat", "..", "#" };
	
	private static String fuzz(Random random)
	{
		StringBuilder text = new StringBuilder();
		for (int i = random.nextInt(5); i >= 0; i--)
			text.append(PIECES[random.nextInt(PIECES.length)]);
		if (random.nextInt(4) == 0)
			text.append((char)random.nextInt(0x10000));
		return text.toString();
	}
	
	/** The rules of the handler as they stood before the grammar, as the name of the first rule that matches. */
	private static String firstRuleThatMatched(String command)
	{
		if (command.startsWith("admin_"))
			return "Admin";
		if (command.equals("come_here"))
			return "ComeHere";
		if (command.startsWith("show_clan_info "))
			return "ShowClanInfo";
		if (command.startsWith("player_help "))
			return "PlayerHelp";
		if (command.startsWith("npc_") || command.startsWith("summon_"))
			return command.startsWith("npc_") ? "npc" : "summon";
		if (command.equals("menu_select?ask=-16&reply=1") || command.equals("menu_select?ask=-16&reply=2")
				|| command.startsWith("manor_menu_select?"))
			return "TargetMenu";
		if (command.startsWith("Quest "))
			return "QuestEvent";
		if (command.startsWith("OlympiadArenaChange"))
			return "OlympiadArena";
		if (command.startsWith("_herolist"))
			return "HeroList";
		return "Unknown";
	}
	
	@Test
	@DisplayName("no text throws, and the rule that cuts a text is the first rule that matched it")
	void everyTextIsCutByTheFirstRuleThatMatchedIt()
	{
		Random random = new Random(20261216L);
		for (int i = 0; i < 50_000; i++)
		{
			String command = fuzz(random);
			assertThatCode(() -> Bypass.parse(command)).as(command).doesNotThrowAnyException();
			Bypass parsed = Bypass.parse(command);
			assertThat(parsed.command()).isEqualTo(command);
			
			String rule = firstRuleThatMatched(command);
			switch (rule)
			{
				case "npc" -> assertThat(parsed).isInstanceOfAny(Bypass.NpcLink.class, Bypass.MalformedLink.class);
				case "summon" -> assertThat(parsed).isInstanceOfAny(Bypass.SummonLink.class, Bypass.MalformedLink.class);
				default -> assertThat(parsed.getClass().getSimpleName()).as(command).isEqualTo(rule);
			}
		}
	}
}
