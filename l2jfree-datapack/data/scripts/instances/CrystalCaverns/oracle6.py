# Script by Psychokiller1888

import sys
from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest
from l2api import InstanceManager
from l2api import Instance

ORACLE_GUIDE = 32278
DOOR1        = 24220061
DOOR2        = 24220023

class PyObject:
	pass

def openDoor(doorId,instanceId):
	for door in InstanceManager.getInstance().getInstance(instanceId).getDoors():
		if door.getDoorId() == doorId:
			door.openMe()

class oracle6(JQuest):
	def __init__(self,id,name,descr):
		self.isSpawned = False
		JQuest.__init__(self,id,name,descr)

	def onFirstTalk (self,npc,player):
		npcId = npc.getNpcId()
		if npcId == ORACLE_GUIDE:
			instanceId = npc.getInstanceId()
			openDoor(DOOR1,instanceId)
			openDoor(DOOR2,instanceId)

QUEST = oracle6(-1, "oracle6", "ai")
QUEST.addStartNpc(ORACLE_GUIDE)
QUEST.addFirstTalkId(ORACLE_GUIDE)