import sys
from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest

qn = "9002_Buron"

class Quest (JQuest) :

	def __init__(self,id,name,descr): JQuest.__init__(self,id,name,descr)

	def onTalk (self,npc,player):
		item = player.getInventory().getItemByItemId(9850)
		if item:
			return "trade.htm"
		else:
			return "no.htm"

QUEST = Quest(9002,qn,"custom")

QUEST.addStartNpc(32345)
QUEST.addTalkId(32345)
