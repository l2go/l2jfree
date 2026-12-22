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
import com.l2jfree.gameserver.network.Disconnection;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.L2Client.GameClientState;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.CharSelectionInfo;
import com.l2jfree.gameserver.network.packets.server.RestartResponse;

/** [C] 57 RequestRestart c */
public record RequestRestart()
{
	public static RequestRestart read(PacketReader in)
	{
		// trigger packet
		return new RequestRestart();
	}
	
	public void handle(Session session)
	{
		L2Client client = session.client();
		L2Player activeChar = session.player();
		if (activeChar == null)
			return;
		
		if (!activeChar.canLogout(true) || activeChar.isIllegalWaiting())
		{
			session.actionFailed();
			return;
		}
		
		// The list below reads the characters of the account, so it follows the save.
		final Disconnection leaving = new Disconnection(client, activeChar);
		leaving.storeThen(() -> {
			leaving.deleteMe();
			
			client.setState(GameClientState.AUTHED);
			
			session.send(RestartResponse.PACKET);
			
			// send char list
			CharSelectionInfo.sendInBackground(client);
		});
	}
}
