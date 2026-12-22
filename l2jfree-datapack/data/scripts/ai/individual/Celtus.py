# Author: Psycho(killer1888) / L2jFree

import sys
from l2api import HellboundManager
from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest
from l2api import SystemMessage
from l2api import SystemMessageId
from l2api import Rnd

class Celtus(JQuest):
	def __init__(self,id,name,descr):
		JQuest.__init__(self,id,name,descr)

	def onKill (self,npc,player,isPet):
		if npc.getQuestDropable() == True and not isPet:
			amount = Rnd.get(1,5)
			player.addItem("Celtus", 9682, amount, player, True, True)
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

QUEST = Celtus(-1, "Celtus", "ai")
QUEST.addKillId(22353)
QUEST.addSpawnId(22353)
QUEST.addSkillSeeId(22353)
