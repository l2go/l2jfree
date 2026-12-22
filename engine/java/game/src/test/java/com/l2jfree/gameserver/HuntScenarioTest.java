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

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.gameobjects.instance.L2MonsterInstance;
import com.l2jfree.gameserver.testing.WorldHarness;

/**
 * A hunt as the client of the hunter sees it: the player sees a monster, attacks it until it dies and is rewarded. The
 * names of the packets, in order, are what golden/sequences records.
 */
@Tag("integration")
class HuntScenarioTest
{
	private static final Path SEQUENCE = Path.of("src/test/resources/golden/sequences/hunt.txt");
	
	/** Gremlin. */
	private static final int MONSTER = 20001;
	
	@Test
	void aHunterKillsAMonsterAndIsRewarded() throws Exception
	{
		final List<String> seen = WorldHarness.log();
		WorldHarness.play(42, harness -> {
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
		
		assertThat(seen).as("golden/sequences/hunt.txt, one packet a line")
				.isEqualTo(Files.exists(SEQUENCE) ? Files.readAllLines(SEQUENCE, StandardCharsets.UTF_8) : List.of());
	}
}
