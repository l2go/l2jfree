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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.datatables.SkillSpellbookTable;
import com.l2jfree.gameserver.datatables.SkillTable;
import com.l2jfree.gameserver.datatables.SkillTreeTable;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2NpcInstance;
import com.l2jfree.gameserver.gameobjects.instance.L2TransformManagerInstance;
import com.l2jfree.gameserver.model.quest.Quest;
import com.l2jfree.gameserver.model.skills.L2Skill;
import com.l2jfree.gameserver.model.skills.learn.L2CertificationSkillsLearn;
import com.l2jfree.gameserver.model.skills.learn.L2PledgeSkillLearn;
import com.l2jfree.gameserver.model.skills.learn.L2SkillLearn;
import com.l2jfree.gameserver.model.skills.learn.L2TransformSkillLearn;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.AcquireSkillInfo;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.settings.Settings;

/**
 * This class represents a packet that is sent by the client when a player selects a
 * skill to be learnt.
 * 
 */
public record RequestAquireSkillInfo(int id, int level, int skillType)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	/**
	 * packet type id 0x6b packet
	 * format rev650 cddd
	 */
	public static RequestAquireSkillInfo read(PacketReader in)
	{
		int id = in.readD();
		int level = in.readD();
		int skillType = in.readD();
		return new RequestAquireSkillInfo(id, level, skillType);
	}
	
	public void handle(Session session)
	{
		final L2Player activeChar = session.client().getActiveChar();
		if (activeChar == null)
			return;
		
		final L2Npc trainer = activeChar.getLastFolkNPC();
		if (!(trainer instanceof L2NpcInstance))
			return;
		
		if (!trainer.canInteract(activeChar) && !activeChar.isGM())
		{
			session.fail(SystemMessageId.TOO_FAR_FROM_NPC);
			return;
		}
		
		final L2Skill skill = SkillTable.getInstance().getInfo(id, level);
		
		boolean canteach = false;
		
		if (skill == null)
		{
			if (_log.isDebugEnabled())
				_log.info("skill id " + id + " level " + level + " is undefined. aquireSkillInfo failed.");
			session.actionFailed();
			return;
		}
		
		if (skillType == 0)
		{
			if (trainer instanceof L2TransformManagerInstance && L2TransformSkillLearn.isTransformSkill(id))
			{
				int itemId = 0;
				L2TransformSkillLearn[] skillst = SkillTreeTable.getInstance().getAvailableTransformSkills(activeChar);
				
				for (L2TransformSkillLearn s : skillst)
				{
					if (s.getId() == id && s.getLevel() == level)
					{
						canteach = true;
						itemId = s.getItemId();
						break;
					}
				}
				
				if (!canteach)
				{
					session.send(ActionFailed.STATIC_PACKET);
					return; // cheater
				}
				
				int requiredSp = 0;
				AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), requiredSp, 0);
				asi.addRequirement(1, itemId, 1, 0);
				session.send(asi);
				return;
			}
			else if (trainer instanceof L2TransformManagerInstance
					&& L2CertificationSkillsLearn.isCertificationSkill(id))
			{
				int itemId = 0;
				L2CertificationSkillsLearn[] skillss =
						SkillTreeTable.getInstance().getAvailableCertificationSkills(activeChar);
				
				for (L2CertificationSkillsLearn s : skillss)
				{
					if (s.getId() == id && s.getLevel() == level)
					{
						canteach = true;
						itemId = s.getItemId();
						break;
					}
				}
				
				if (!canteach)
				{
					session.send(ActionFailed.STATIC_PACKET);
					return; // cheater
				}
				
				int requiredSp = 0;
				AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), requiredSp, 0);
				asi.addRequirement(1, itemId, 1, 0);
				session.send(asi);
				return;
			}
			if (!trainer.getTemplate().canTeach(activeChar.getSkillLearningClassId()))
			{
				session.send(ActionFailed.STATIC_PACKET);
				return; // cheater
			}
			
			L2SkillLearn[] skills =
					SkillTreeTable.getInstance().getAvailableSkills(activeChar, activeChar.getSkillLearningClassId());
			
			for (L2SkillLearn s : skills)
			{
				if (s.getId() == id && s.getLevel() == level)
				{
					canteach = true;
					break;
				}
			}
			
			if (!canteach)
			{
				session.send(ActionFailed.STATIC_PACKET);
				return; // cheater :)
			}
			
			int requiredSp = SkillTreeTable.getInstance().getSkillCost(activeChar, skill);
			
			AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), requiredSp, 0);
			int spbId = -1;
			if (skill.getId() == L2Skill.SKILL_DIVINE_INSPIRATION && Settings.current().alt().divineInspirationSpBookNeeded())
				spbId = SkillSpellbookTable.getInstance().getBookForSkill(skill, level);
			else if (Settings.current().alt().spBookNeeded() && level == 1)
				spbId = SkillSpellbookTable.getInstance().getBookForSkill(skill);
			
			if (spbId > -1)
				asi.addRequirement(99, spbId, 1, 50);
			session.send(asi);
			asi = null;
		}
		else if (skillType == 2)
		{
			int requiredRep = 0;
			int itemId = 0;
			long itemCount = 0;
			L2PledgeSkillLearn[] skills = SkillTreeTable.getInstance().getAvailablePledgeSkills(activeChar);
			
			for (L2PledgeSkillLearn s : skills)
			{
				if (s.getId() == id && s.getLevel() == level)
				{
					canteach = true;
					requiredRep = s.getRepCost();
					itemId = s.getItemId();
					itemCount = s.getItemCount();
					break;
				}
			}
			
			if (!canteach)
			{
				session.send(ActionFailed.STATIC_PACKET);
				return; // cheater :)
			}
			
			AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), requiredRep, 2);
			if (Settings.current().alt().lifeCrystalNeeded())
				asi.addRequirement(1, itemId, (int)itemCount, 0);
			session.send(asi);
			asi = null;
		}
		else if (skillType == 4)
		{
			Quest[] qlst = trainer.getTemplate().getEventQuests(Quest.QuestEventType.ON_SKILL_LEARN);
			if ((qlst != null) && qlst.length == 1)
			{
				if (!qlst[0].notifyAcquireSkillInfo(trainer, activeChar, skill))
				{
					qlst[0].notifyAcquireSkillList(trainer, activeChar);
					return;
				}
			}
			else
			{
				return;
			}
		}
		else if (skillType == 6)
		{
			int costid = 0;
			int costcount = 0;
			L2SkillLearn[] skillsc = SkillTreeTable.getInstance().getAvailableSpecialSkills(activeChar);
			for (L2SkillLearn s : skillsc)
			{
				L2Skill sk = SkillTable.getInstance().getInfo(s.getId(), s.getLevel());
				
				if (sk == null || sk != skill)
					continue;
				
				canteach = true;
				costid = s.getIdCost();
				costcount = s.getCostCount();
			}
			
			AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), 0, 6);
			asi.addRequirement(5, costid, costcount, 0);
			session.send(asi);
		}
		else
		// Common Skills
		{
			int costid = 0;
			int costcount = 0;
			int spcost = 0;
			
			L2SkillLearn[] skillsc = SkillTreeTable.getInstance().getAvailableFishingSkills(activeChar);
			
			for (L2SkillLearn s : skillsc)
			{
				L2Skill sk = SkillTable.getInstance().getInfo(s.getId(), s.getLevel());
				
				if (sk == null || sk != skill)
					continue;
				
				canteach = true;
				costid = s.getIdCost();
				costcount = s.getCostCount();
				spcost = s.getSpCost();
			}
			
			AcquireSkillInfo asi = new AcquireSkillInfo(skill.getId(), skill.getLevel(), spcost, 1);
			asi.addRequirement(4, costid, costcount, 0);
			session.send(asi);
		}
		
		session.actionFailed();
	}
}
