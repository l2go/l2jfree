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
package com.l2jfree.gameserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2MonsterInstance;
import com.l2jfree.gameserver.instancemanager.QuestManager;
import com.l2jfree.gameserver.model.quest.Quest;
import com.l2jfree.gameserver.model.quest.QuestState;
import com.l2jfree.gameserver.model.quest.State;
import com.l2jfree.gameserver.scripting.L2ScriptEngineManager;
import com.l2jfree.gameserver.testing.WorldHarness;

/**
 * Real scripts of the datapack run over the classes of this build: what a player says to an NPC, what a kill and an
 * attack bring, what happens when a timer falls due. A script that no longer fits the server fails here.
 */
@Tag("integration")
class ScriptExecutionTest
{
	private static final int ADENA = 57;
	private static final int SWORD_OF_SOLIDARITY = 738;
	private static final int ROIENS_LETTER = 796;
	private static final int HOWTOGO_RUINS = 937;
	private static final int DIMENSION_FRAGMENT = 7079;
	
	private static final int X = -84318;
	private static final int Y = 244579;
	private static final int Z = -3730;
	
	@Test
	void theScriptsOfTheDatapackPlay() throws Exception
	{
		WorldHarness.play(7, harness -> {
			GameServer.loadWorld();
			load("quests/121_PavelTheGiants/__init__.py");
			load("quests/101_SwordOfSolidarity/__init__.py");
			load("quests/634_InSearchofDimensionalFragments/__init__.py");
			load("ai/group_template/karul_bugbear.py");
			load("ai/individual/QuarrySlave.py");
			
			final List<String> seen = WorldHarness.log();
			final L2Player player = harness.player("Hero", seen);
			player.spawnMe(X, Y, Z);
			final L2MonsterInstance npc = harness.monster(20001);
			npc.spawnMe(X + 30, Y, Z);
			
			dialogueWithAReward(player, npc);
			itemsHandedOverAndRewarded(player, npc);
			killsThatDropQuestItems(player, npc);
			
			final L2MonsterInstance bugbear = harness.monster(20600);
			bugbear.spawnMe(X + 40, Y, Z);
			seen.clear();
			for (int hit = 0; hit < 100; hit++)
				quest("karul_bugbear").notifyAttack(bugbear, player, 1, false, null);
			assertThat(seen).as("what an attacked bugbear says").contains("NpcSay");
			
			// inside the pen where the slave counts as saved
			player.getPosition().setXYZ(-5000, 251500, -3200);
			player.spawnMe(-5000, 251500, -3200);
			final L2MonsterInstance slave = harness.monster(32299);
			slave.spawnMe(-4970, 251500, -3200);
			seen.clear();
			quest("QuarrySlave").startQuestTimer("CheckIfSafe", 10_000, slave, null);
			harness.advance(Duration.ofSeconds(9));
			assertThat(slave.isVisible()).as("the slave before the timer").isTrue();
			harness.advance(Duration.ofSeconds(2));
			assertThat(slave.isVisible()).as("the slave after the timer").isFalse();
		});
	}
	
	private static void dialogueWithAReward(L2Player player, L2MonsterInstance npc)
	{
		final Quest quest = quest("121_PavelTheGiants");
		quest.newQuestState(player);
		assertThat(quest.onTalk(npc, player)).as("too young for the quest").isNotNull();
		
		final QuestState state = quest.newQuestState(player);
		assertThat(quest.onAdvEvent("31961-1.htm", npc, player)).isEqualTo("31961-1.htm");
		assertThat(state.getState()).isEqualTo(State.STARTED);
		assertThat(state.getInt("cond")).isEqualTo(1);
		
		final long experience = player.getExp();
		quest.onAdvEvent("32041-2.htm", npc, player);
		assertThat(player.getExp()).as("experience of the reward").isGreaterThan(experience);
		assertThat(state.getState()).isEqualTo(State.COMPLETED);
	}
	
	private static void itemsHandedOverAndRewarded(L2Player player, L2MonsterInstance npc)
	{
		final Quest quest = quest("101_SwordOfSolidarity");
		final QuestState state = quest.newQuestState(player);
		quest.onAdvEvent("30008-04.htm", npc, player);
		assertThat(count(player, ROIENS_LETTER)).isEqualTo(1);
		quest.onAdvEvent("30283-02.htm", npc, player);
		assertThat(count(player, ROIENS_LETTER)).isZero();
		assertThat(count(player, HOWTOGO_RUINS)).isEqualTo(1);
		quest.onAdvEvent("30283-07.htm", npc, player);
		assertThat(count(player, SWORD_OF_SOLIDARITY)).isEqualTo(1);
		assertThat(count(player, ADENA)).isPositive();
		assertThat(state.getState()).isEqualTo(State.COMPLETED);
	}
	
	private static void killsThatDropQuestItems(L2Player player, L2MonsterInstance npc)
	{
		final Quest quest = quest("634_InSearchofDimensionalFragments");
		final QuestState state = quest.newQuestState(player);
		quest.onAdvEvent("2a.htm", npc, player);
		assertThat(state.getState()).isEqualTo(State.STARTED);
		for (int kill = 0; kill < 2000; kill++)
			quest.notifyKill(npc, player, false);
		assertThat(count(player, DIMENSION_FRAGMENT)).as("fragments from the kills").isPositive();
		
		quest.onAdvEvent("5.htm", npc, player);
		assertThat(player.getQuestState(quest.getName())).as("a repeatable quest is left").isNull();
		assertThat(count(player, DIMENSION_FRAGMENT)).as("quest items are taken back").isZero();
	}
	
	private static long count(L2Player player, int item)
	{
		return player.getInventory().getInventoryItemCount(item, -1);
	}
	
	private static Quest quest(String name)
	{
		final Quest quest = QuestManager.getInstance().getQuest(name);
		assertThat(quest).as("the quest %s", name).isNotNull();
		return quest;
	}
	
	private static void load(String script) throws Exception
	{
		L2ScriptEngineManager.getInstance()
				.executeScript(new File(L2ScriptEngineManager.scriptFolder(), script));
	}
}
