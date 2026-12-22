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
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.settings.Settings;

/**
 * Sent when a player confirms Change Name Color dialog.
 * 
 * @author savormix
 */
public record RequestChangeNicknameColor(int color, String title)
{
	public static final int COLOR_NAME_1 = 13021;
	public static final int COLOR_NAME_2 = 13307;
	private static final int[] COLOR_CHOICES = {
			// colors harvested from client, do not modify
			0x9292fc, // pink
			0x7c49fc, // rose pink
			0x98f8fc, // lemon yellow
			0xfa9aee, // lilac
			0xfc5c92, // cobalt violet
			0x00fca0, // mint green
			0xa2a800, // peacock green
			0x7797ad, // yellow ochre
			0x4a669d, // chocolate
			0x999a9a // silver
			};
	
	// Name Color
	// Ennoble = fail translated entitle (see a dictionary)
	
	//private int				_unk;
	
	public static RequestChangeNicknameColor read(PacketReader in)
	{
		int color = in.readD();
		String title = in.readS();
		/*_unk = */in.readD(); // 202611200 ???
		return new RequestChangeNicknameColor(color, title);
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		if (!player.destroyItemByItemId("ChangeNickColor", COLOR_NAME_1, 1, player, true)
				&& !player.destroyItemByItemId("ChangeNickColor", COLOR_NAME_2, 1, player, true))
		{
			session.actionFailed();
			return;
		}
		
		if (Settings.current().server().titleTemplate().matcher(title).matches())
			player.setTitle(title);
		else
			player.setTitle(""); // as in description
		session.send(SystemMessageId.TITLE_CHANGED);
		
		if (0 <= color && color < COLOR_CHOICES.length)
			player.getAppearance().setNickColor(COLOR_CHOICES[color]);
		else
			player.getAppearance().setNickColor(-1);
		player.broadcastUserInfo();
		
		session.actionFailed();
	}
}
