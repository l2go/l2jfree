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
package com.l2jfree.gameserver.event;

import java.util.List;

import com.l2jfree.gameserver.gameobjects.L2Attackable;
import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Playable;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.L2Summon;
import com.l2jfree.gameserver.gameobjects.instance.L2PetInstance;
import com.l2jfree.gameserver.network.SystemMessageId;

/**
 * Something that happened in the world. The rules say what happened; who is told, and in which words of the protocol, is
 * the business of whoever listens.
 */
public sealed interface WorldEvent
{
	/** What a player asked for did not happen. */
	record ActionRefused(L2Creature actor) implements WorldEvent
	{
	}
	
	/** A fixed message to one creature. */
	record Notice(L2Creature to, SystemMessageId message) implements WorldEvent
	{
	}
	
	/** One hit of a swing, as the world decided it. */
	record Hit(L2Creature target, int damage, boolean miss, boolean critical, byte shield)
	{
	}
	
	/** A creature swung at its target; the hits land later. */
	record Swung(L2Creature attacker, L2Creature target, boolean soulshot, int soulshotGrade, List<Hit> hits)
			implements WorldEvent
	{
	}
	
	/** A player draws a bow or loads a crossbow, and can not shoot again for {@code millis}. */
	record ShotPreparing(L2Creature shooter, boolean crossbow, int millis) implements WorldEvent
	{
	}
	
	record AttackStanceStarted(L2Creature actor) implements WorldEvent
	{
	}
	
	record AttackStanceEnded(L2Creature actor) implements WorldEvent
	{
	}
	
	record AttackWentAstray(L2Playable attacker, L2Player owner) implements WorldEvent
	{
	}
	
	record AttackEvaded(L2Playable defender, L2Creature attacker) implements WorldEvent
	{
	}
	
	record CriticalHit(L2Playable attacker, L2Player owner) implements WorldEvent
	{
	}
	
	record AttackBlocked(L2Player owner) implements WorldEvent
	{
	}
	
	record DamageDealt(L2Playable attacker, L2Creature target, int damage, L2Player owner) implements WorldEvent
	{
	}
	
	record PlayerDamaged(L2Player victim, L2Creature attacker, int damage) implements WorldEvent
	{
	}
	
	record SummonDamaged(L2Summon victim, L2Creature attacker, int damage) implements WorldEvent
	{
	}
	
	record PetDamaged(L2PetInstance victim, L2Creature attacker, int damage) implements WorldEvent
	{
	}
	
	record Died(L2Creature creature) implements WorldEvent
	{
	}
	
	record ExperienceGained(L2Player player, long experience, int skillPoints) implements WorldEvent
	{
	}
	
	record PetExperienceGained(L2PetInstance pet, long experience) implements WorldEvent
	{
	}
	
	record OverHitBonus(L2Player player, int experience) implements WorldEvent
	{
	}
	
	/** A boss let an item fall: everyone around hears of it. */
	record BossDroppedItem(L2Attackable boss, int itemId, long count) implements WorldEvent
	{
	}
	
	record RaidDefeated(L2Creature boss) implements WorldEvent
	{
	}
	
	record CastleGateBroken(L2Creature gate) implements WorldEvent
	{
	}
	
	/** A creature says something to those around it. */
	record Said(L2Creature speaker, String text) implements WorldEvent
	{
	}
}
