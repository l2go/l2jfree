/*
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 */
package com.l2jfree.gameserver.model.skills;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.l2jfree.gameserver.settings.Settings;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Npc;

/**
 * The primary target of an area skill that an NPC casts must be in sight, as the target of a single-target skill is.
 * With the geodata off, "in sight" is the height rule of {@code GeoData}: a target a thousand or more units above or
 * below is hidden.
 */
class AreaSkillSightTest
{
	@Test
	@DisplayName("an NPC does not cast an area skill at a target it cannot see")
	void npcCasterNeedsSightOfThePrimaryTarget()
	{
		assertThat(Settings.current().geodata().geoData()).isZero();
		L2Npc npc = creature(L2Npc.class, 0);
		
		assertThat(L2Skill.isHiddenFromNpcCaster(npc, creature(L2Creature.class, 1000))).isTrue();
		assertThat(L2Skill.isHiddenFromNpcCaster(npc, creature(L2Creature.class, -1000))).isTrue();
		assertThat(L2Skill.isHiddenFromNpcCaster(npc, creature(L2Creature.class, 999))).isFalse();
	}
	
	@Test
	@DisplayName("a caster that is not an NPC (a player), a self-centred cast and a missing target are left alone")
	void othersAreNotChanged()
	{
		L2Creature far = creature(L2Creature.class, 5000);
		L2Npc npc = creature(L2Npc.class, 0);
		
		assertThat(L2Skill.isHiddenFromNpcCaster(creature(L2Creature.class, 0), far)).isFalse();
		assertThat(L2Skill.isHiddenFromNpcCaster(npc, npc)).isFalse();
		assertThat(L2Skill.isHiddenFromNpcCaster(npc, null)).isFalse();
	}
	
	private static <T extends L2Creature> T creature(Class<T> type, int z)
	{
		T creature = mock(type);
		when(creature.getZ()).thenReturn(z);
		return creature;
	}
}
