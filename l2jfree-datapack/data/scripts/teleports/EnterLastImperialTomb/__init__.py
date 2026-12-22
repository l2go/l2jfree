#Author: Psycho(killer1888) / L2jFree
import sys
from com.l2jfree.gameserver.scripting.api import LastImperialTomb
from l2api import LastImperialTombManager
from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest

qn = "ImperialTombGuide"

class Quest (JQuest) :

    def __init__(self,id,name,descr): 
        JQuest.__init__(self,id,name,descr)
 
    def onTalk (self,npc,player):
        if LastImperialTomb.registrationMode() == 0:
            if LastImperialTombManager.getInstance().tryRegistrationCc(player):
                LastImperialTombManager.getInstance().registration(player, npc)
        elif LastImperialTomb.registrationMode() == 1:
            if LastImperialTombManager.getInstance().tryRegistrationPt(player):
                LastImperialTombManager.getInstance().registration(player, npc)
        else:
            if LastImperialTombManager.getInstance().tryRegistrationPc(player):
                LastImperialTombManager.getInstance().registration(player, npc)
        return

QUEST = Quest(-1, qn, "Teleports")

QUEST.addStartNpc(32011)
QUEST.addTalkId(32011)