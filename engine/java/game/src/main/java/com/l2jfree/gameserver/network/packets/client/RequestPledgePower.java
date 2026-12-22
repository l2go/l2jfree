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

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.clan.L2Clan;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ManagePledgePower;

/** [C] CC RequestPledgePower c[ddd] */
public record RequestPledgePower(int rank, int action, int privs)
{
	public static RequestPledgePower read(PacketReader in)
	{
		int rank = in.readD();
		int action = in.readD();
		if (action == 2)
			int privs = in.readD();
		else
			privs = 0;
		return new RequestPledgePower(rank, action, privs);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		L2Clan clan = player.getClan();
		if (action == 2)
		{
			if (L2Clan.checkPrivileges(player, L2Clan.CP_CL_MANAGE_RANKS))
				clan.setRankPrivs(rank, privs);
			else
				session.send(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
		}
		else
			session.send(new ManagePledgePower(clan, action, rank));
	}
}
