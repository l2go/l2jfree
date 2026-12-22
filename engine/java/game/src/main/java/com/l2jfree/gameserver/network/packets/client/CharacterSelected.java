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

import com.l2jfree.gameserver.ThreadPoolManager;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.model.world.L2World;
import com.l2jfree.gameserver.network.Disconnection;
import com.l2jfree.gameserver.network.L2Client.GameClientState;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.gameserver.network.packets.server.CharSelected;
import com.l2jfree.gameserver.settings.Settings;

/** [C] 0D CharacterSelected */
public record CharacterSelected(int charSlot)
{
	private static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	
	public static CharacterSelected read(PacketReader in)
	{
		int charSlot = in.readD();
		/*_unk1 = */in.readH();
		/*_unk2 = */in.readD();
		/*_unk3 = */in.readD();
		/*_unk4 = */in.readD();
		return new CharacterSelected(charSlot);
	}
	
	public void handle(Session session)
	{
		// should always be null
		// but if not then this is repeated packet and nothing should be done here
		final int token = session.client().beginCharacterLoad();
		if (token == 0)
			return;
		
		final int slot = charSlot;
		ThreadPoolManager.getInstance().executeLongRunning(() -> {
			if (!session.client().characterLoadOpen(token))
				return;
			
			final L2Player cha;
			try
			{
				ThreadPoolManager.enterBackgroundJdbc();
				if (!session.client().characterLoadOpen(token))
					return;
				cha = session.client().loadCharFromDisk(slot, token);
			}
			catch (RuntimeException e)
			{
				session.client().abandonCharacterLoad(token);
				throw e;
			}
			ThreadPoolManager.getInstance().runOnWorld(() -> enterWorld(session, cha, token));
		});
	}
	
	private void enterWorld(Session session, L2Player cha, int token)
	{
		if (!session.client().claimCharacterLoad(token))
		{
			if (cha != null)
				cha.stopAllTimers();
			return;
		}
		
		if (cha == null)
		{
			_log.error(session.client() + ": character couldn't be loaded (slot:" + charSlot + ")");
			session.send(ActionFailed.STATIC_PACKET);
			return;
		}
		
		if ((cha.getAccessLevel() < 0) || (Settings.current().options().serverGMOnly() && cha.getAccessLevel() <= 0))
		{
			new Disconnection(session.client(), cha).defaultSequenceInBackground(false);
			return;
		}
		
		// preinitialize some values for each login
		cha.setRunning(); // running is default
		cha.standUp(); // standing is default
		
		// the char & skills are fully loaded, so update
		cha.refreshOverloaded();
		// refresh expertise already done when loading character (after loading inv)
		cha.setOnlineStatus(true);
		
		L2World.getInstance().storeObject(cha);
		L2World.getInstance().addOnlinePlayer(cha);
		
		cha.setClient(session.client());
		session.client().setActiveChar(cha);
		
		session.client().setState(GameClientState.IN_GAME);
		session.send(new CharSelected(cha, session.client().getSessionId().playOk1()));
		session.send(ActionFailed.STATIC_PACKET);
	}
}
