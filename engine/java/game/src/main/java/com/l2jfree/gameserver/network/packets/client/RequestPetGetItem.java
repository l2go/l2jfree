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

import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.ai.CtrlIntention;
import com.l2jfree.gameserver.gameobjects.instance.L2PetInstance;
import com.l2jfree.gameserver.gameobjects.instance.L2SummonInstance;
import com.l2jfree.gameserver.model.items.L2ItemInstance;
import com.l2jfree.gameserver.model.restriction.global.GlobalRestrictions;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;

/** [C] 8F RequestPetGetItem */
public record RequestPetGetItem(int objectId)
{
	public static RequestPetGetItem read(PacketReader in)
	{
		int objectId = in.readD();
		return new RequestPetGetItem(objectId);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.client().getActiveChar();
		if (player == null)
			return;
		
		L2Object obj = player.getKnownList().getKnownObject(objectId);
		if (obj == null)
		{
			obj = L2World.getInstance().findObject(objectId);
		}
		if (!(obj instanceof L2ItemInstance))
		{
			session.actionFailed();
			return;
		}
		
		L2ItemInstance item = (L2ItemInstance)obj;
		
		if (player.getPet() == null || player.getPet() instanceof L2SummonInstance)
		{
			session.actionFailed();
			return;
		}
		
		L2PetInstance pet = (L2PetInstance)player.getPet();
		if (pet.isDead() || pet.isOutOfControl())
		{
			session.actionFailed();
			return;
		}
		
		if (!GlobalRestrictions.canPickUp(player, item, pet))
		{
			session.actionFailed();
			return;
		}
		
		pet.getAI().setIntention(CtrlIntention.AI_INTENTION_PICK_UP, item);
	}
}
