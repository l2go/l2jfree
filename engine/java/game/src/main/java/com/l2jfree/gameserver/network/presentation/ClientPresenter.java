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
package com.l2jfree.gameserver.network.presentation;

import com.l2jfree.gameserver.event.WorldEvent;
import com.l2jfree.gameserver.event.WorldEvent.Hit;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.L2Summon;
import com.l2jfree.gameserver.network.SystemChatChannelId;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.Attack;
import com.l2jfree.gameserver.network.packets.server.AutoAttackStart;
import com.l2jfree.gameserver.network.packets.server.AutoAttackStop;
import com.l2jfree.gameserver.network.packets.server.CreatureSay;
import com.l2jfree.gameserver.network.packets.server.Die;
import com.l2jfree.gameserver.network.packets.server.SetupGauge;
import com.l2jfree.gameserver.network.packets.server.SystemMessage;

/** Turns what happened in the world into the packets of the protocol, and sends them to whoever must see it. */
public final class ClientPresenter
{
	private ClientPresenter()
	{
	}
	
	public static void present(WorldEvent event)
	{
		switch (event)
		{
			case WorldEvent.ActionRefused(var actor) -> actor.sendPacket(ActionFailed.STATIC_PACKET);
			case WorldEvent.Notice(var to, var message) -> to.sendPacket(message);
			case WorldEvent.Swung swung -> swung.attacker().broadcastPacket(attack(swung));
			case WorldEvent.ShotPreparing(var shooter, var crossbow, var millis) ->
			{
				shooter.sendPacket(crossbow ? SystemMessageId.CROSSBOW_PREPARING_TO_FIRE
						: SystemMessageId.GETTING_READY_TO_SHOOT_AN_ARROW);
				shooter.sendPacket(new SetupGauge(SetupGauge.RED, millis));
			}
			case WorldEvent.AttackStanceStarted(var actor) ->
					actor.broadcastPacket(new AutoAttackStart(actor.getObjectId()));
			case WorldEvent.AttackStanceEnded(var actor) ->
					actor.broadcastPacket(new AutoAttackStop(actor.getObjectId()));
			case WorldEvent.AttackWentAstray(var attacker, var owner) -> owner.sendPacket(
					new SystemMessage(SystemMessageId.C1_ATTACK_WENT_ASTRAY).addCharName(attacker));
			case WorldEvent.AttackEvaded(var defender, var attacker) -> defender.getActingPlayer().sendPacket(
					new SystemMessage(SystemMessageId.C1_EVADED_C2_ATTACK).addCharName(defender).addCharName(attacker));
			case WorldEvent.CriticalHit(var attacker, var owner) -> owner.sendPacket(
					new SystemMessage(SystemMessageId.C1_HAD_CRITICAL_HIT).addCharName(attacker));
			case WorldEvent.AttackBlocked(var owner) ->
					owner.sendPacket(SystemMessageId.ATTACK_WAS_BLOCKED.getSystemMessage());
			case WorldEvent.DamageDealt(var attacker, var target, var damage, var owner) -> owner.sendPacket(
					new SystemMessage(SystemMessageId.C1_GAVE_C2_DAMAGE_OF_S3).addCharName(attacker)
							.addCharName(target).addNumber(damage));
			case WorldEvent.PlayerDamaged(var victim, var attacker, var damage) -> victim.sendPacket(
					new SystemMessage(SystemMessageId.C1_RECEIVED_DAMAGE_OF_S3_FROM_C2).addPcName(victim)
							.addCharName(attacker).addNumber(damage));
			case WorldEvent.SummonDamaged(var victim, var attacker, var damage) -> owner(victim).sendPacket(
					new SystemMessage(SystemMessageId.C1_RECEIVED_DAMAGE_OF_S3_FROM_C2).addCharName(victim)
							.addCharName(attacker).addNumber(damage));
			case WorldEvent.PetDamaged(var victim, var attacker, var damage) -> owner(victim).sendPacket(
					new SystemMessage(SystemMessageId.PET_RECEIVED_S2_DAMAGE_BY_C1).addCharName(attacker)
							.addNumber(damage));
			case WorldEvent.Died(var creature) -> creature.broadcastPacket(new Die(creature));
			case WorldEvent.ExperienceGained(var player, var experience, var skillPoints) ->
					player.sendPacket(gained(experience, skillPoints));
			case WorldEvent.PetExperienceGained(var pet, var experience) -> owner(pet)
					.sendPacket(new SystemMessage(SystemMessageId.PET_EARNED_S1_EXP).addNumber((int)experience));
			case WorldEvent.OverHitBonus(var player, var experience) -> player.sendPacket(
					new SystemMessage(SystemMessageId.ACQUIRED_S1_BONUS_EXPERIENCE_THROUGH_OVER_HIT)
							.addNumber(experience));
			case WorldEvent.BossDroppedItem(var boss, var itemId, var count) -> boss.broadcastPacket(
					new SystemMessage(SystemMessageId.C1_DIED_DROPPED_S3_S2).addCharName(boss).addItemName(itemId)
							.addItemNumber(count));
			case WorldEvent.RaidDefeated(var boss) ->
					boss.broadcastPacket(SystemMessageId.RAID_WAS_SUCCESSFUL.getSystemMessage());
			case WorldEvent.CastleGateBroken(var gate) ->
					gate.broadcastPacket(SystemMessageId.CASTLE_GATE_BROKEN_DOWN.getSystemMessage());
			case WorldEvent.Said(var speaker, var text) -> speaker.broadcastPacket(
					new CreatureSay(speaker.getObjectId(), SystemChatChannelId.Chat_Normal, speaker.getName(), text));
		}
	}
	
	private static L2Player owner(L2Summon summon)
	{
		return summon.getOwner();
	}
	
	private static Attack attack(WorldEvent.Swung swung)
	{
		final Attack attack = new Attack(swung.attacker(), swung.target(), swung.soulshot(), swung.soulshotGrade());
		for (Hit hit : swung.hits())
			attack.hit(attack.createHit(hit.target(), hit.damage(), hit.miss(), hit.critical(), hit.shield()));
		return attack;
	}
	
	private static SystemMessage gained(long experience, int skillPoints)
	{
		if (experience == 0 && skillPoints > 0)
			return new SystemMessage(SystemMessageId.ACQUIRED_S1_SP).addNumber(skillPoints);
		if (experience > 0 && skillPoints == 0)
			return new SystemMessage(SystemMessageId.EARNED_S1_EXPERIENCE).addExpNumber(experience);
		return new SystemMessage(SystemMessageId.YOU_EARNED_S1_EXP_AND_S2_SP).addExpNumber(experience)
				.addNumber(skillPoints);
	}
}
