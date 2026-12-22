#
# Created by DraX on 2005.08.08 modified by Ariakas on 2005.09.19
#

import sys

from l2api import State
from l2api import QuestState
from l2api import QuestJython as JQuest
from l2api import ClassId
from l2api import Race

qn = "30525_bronk_occupation_change"
HEAD_BLACKSMITH_BRONK = 30525

class Quest (JQuest) :

 def __init__(self,id,name,descr): JQuest.__init__(self,id,name,descr)

 def onAdvEvent(self,event,npc, player) :
   htmltext = "<html><body>You are either not on a quest that involves this NPC, or you don't meet this NPC's minimum quest requirements.</body></html>"
   st = player.getQuestState(qn)
   if not st : return

   Race     = st.getPlayer().getRace()
   ClassId  = st.getPlayer().getClassId()
   Level    = st.getPlayer().getLevel()

   if event == "30525-01.htm":
     return "30525-01.htm"

   if event == "30525-02.htm":
     return "30525-02.htm"

   if event == "30525-03.htm":
     return "30525-03.htm"

   if event == "30525-04.htm":
     return "30525-04.htm"

   st.exitQuest(1)
   return htmltext

 def onTalk (self,npc,player):
   st = player.getQuestState(qn)
   npcId = npc.getNpcId()

   race    = st.getPlayer().getRace()
   classId = st.getPlayer().getClassId()

   # Dwarfs got accepted
   if npcId == HEAD_BLACKSMITH_BRONK and race in [Race.Dwarf]:
     if classId in [ClassId.DwarvenFighter]:
       htmltext = "30525-01.htm"
       st.setState(State.STARTED)
       return htmltext
     if classId in [ClassId.Artisan]:
       htmltext = "30525-05.htm"
       st.exitQuest(False)
       st.exitQuest(1)
       return htmltext
     if classId in [ClassId.Warsmith]:
       htmltext = "30525-06.htm"
       st.exitQuest(False)
       st.exitQuest(1)
       return htmltext
     if classId in [ClassId.Scavenger, ClassId.BountyHunter]:
       htmltext = "30525-07.htm"
       st.exitQuest(False)
       st.exitQuest(1)
       return htmltext

   # All other Races must be out
   if npcId == HEAD_BLACKSMITH_BRONK and race in [Race.Orc, Race.Darkelf, Race.Elf, Race.Human, Race.Kamael]:
     st.exitQuest(False)
     st.exitQuest(1)
     return "30525-07.htm"

QUEST   = Quest(30525,qn,"village_master")

QUEST.addStartNpc(30525)

QUEST.addTalkId(30525)