# Author: Psycho(killer1888) / L2jFree

import sys
from l2api import HellboundManager
from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest
from l2api import SystemMessage
from l2api import SystemMessageId
from l2api import Rnd

LIFE_FORCES = [9680,9681]
CHIMERA     = [22349,22350,22351,22352]

class Chimera(JQuest):
	def __init__(self,id,name,descr):
		JQuest.__init__(self,id,name,descr)

	def onKill (self,npc,player,isPet):
		if npc.getQuestDropable() == True and not isPet and Rnd.get(100) <= 70:
			reward = LIFE_FORCES[Rnd.get(len(LIFE_FORCES))]
			player.addItem("Chimera", reward, 1, player, True, True)
		return

	def onSkillSee(self,npc,caster,skill,targets,isPet):
		if HellboundManager.getInstance().getHellboundLevel() >= 7:
			skillId = skill.getId()
			if skillId != 2359:
				return
			if not npc in targets:
				return
			percent = npc.getStatus().getCurrentHp() / npc.getMaxHp() * 100
			if percent <= 10:
				npc.setMagicBottled(True, percent)
			else:
				npc.setQuestDropable(False)
				caster.sendPacket(SystemMessage(SystemMessageId.NOTHING_HAPPENED))
				return
		return

	def onSpawn (self,npc):
		npc.setQuestDropable(False)
		npc.setMagicBottled(False, 100)
		return

QUEST = Chimera(-1, "Chimera", "ai")

for mob in CHIMERA:	
	QUEST.addKillId(mob)
	QUEST.addSpawnId(mob)
	QUEST.addSkillSeeId(mob)
