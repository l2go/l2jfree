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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.gameobjects.instance.L2MonsterInstance;
import com.l2jfree.gameserver.geodata.SyntheticWall;
import com.l2jfree.gameserver.testing.WorldHarness;

/**
 * A hunt as the client of the hunter sees it: the player sees a monster, attacks it until it dies and is rewarded. The
 * names of the packets, in order, are what golden/sequences records; the names of the events of the world, golden/events.
 */
@Tag("integration")
class HuntScenarioTest
{
	/** Gremlin. */
	private static final int MONSTER = 20001;
	
	@Test
	void aHunterKillsAMonsterAndIsRewarded() throws Exception
	{
		final List<String> seen = WorldHarness.log();
		final List<String> events = WorldHarness.log();
		WorldHarness.play(42, harness -> {
			harness.record(events);
			final L2Player hunter = harness.player("Hunter", seen);
			hunter.spawnMe(-84318, 244579, -3730);
			final L2MonsterInstance monster = harness.monster(MONSTER);
			monster.spawnMe(-84290, 244579, -3730);
			
			hunter.getAI().setIntention(CtrlIntention.AI_INTENTION_ATTACK, monster);
			for (int second = 0; second < 600 && !monster.isDead(); second++)
				harness.advance(Duration.ofSeconds(1));
			
			assertThat(monster.isDead()).as("the monster is dead").isTrue();
			assertThat(hunter.getExp()).as("experience").isPositive();
		});
		
		assertSequence("sequences", "hunt", seen);
		assertSequence("events", "hunt", events);
	}
	
	@Test
	void aWallStopsTheChase(@TempDir Path geodata) throws Exception
	{
		final List<String> seen = WorldHarness.log();
		final List<String> events = WorldHarness.log();
		WorldHarness.play(42, harness -> {
			harness.record(events);
			SyntheticWall.install(geodata);
			final L2Player hunter = harness.player("Hunter", seen);
			hunter.spawnMe(SyntheticWall.WEST_SIDE - 100, 1000, SyntheticWall.GROUND);
			final L2MonsterInstance monster = harness.monster(MONSTER);
			monster.spawnMe(SyntheticWall.WEST_SIDE + 100, 1000, SyntheticWall.GROUND);
			
			hunter.getAI().setIntention(CtrlIntention.AI_INTENTION_ATTACK, monster);
			harness.advance(Duration.ofSeconds(30));
			
			assertThat(monster.isDead()).as("the monster is dead").isFalse();
			assertThat(hunter.getX()).as("where the hunter stopped").isLessThan(SyntheticWall.WEST_SIDE + 16);
		});
		assertSequence("sequences", "wall", seen);
		assertSequence("events", "wall", events);
	}
	
	private static void assertSequence(String kind, String name, List<String> seen) throws IOException
	{
		final Path file = Path.of("src/test/resources/golden", kind, name + ".txt");
		assertThat(seen).as("golden/%s/%s.txt, one name a line", kind, name)
				.isEqualTo(Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of());
	}
}
