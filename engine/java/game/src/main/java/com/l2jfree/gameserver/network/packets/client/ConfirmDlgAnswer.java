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
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.network.InvalidPacketException;

/** [C] C6 ConfirmDlg c[ddd] */
public record ConfirmDlgAnswer(int messageId, int answer, int requesterId)
{
	public static ConfirmDlgAnswer read(PacketReader in)
	{
		int messageId = in.readD();
		int answer = in.readD();
		int requesterId = in.readD();
		return new ConfirmDlgAnswer(messageId, answer, requesterId);
	}
	
	public void handle(Session session) throws InvalidPacketException
	{
		L2Player cha = session.player();
		if (cha == null)
			return;
		
		final AnswerHandler handler = cha.setAnswerHandler(null);
		
		if (handler != null)
		{
			if (handler.requesterId == requesterId)
				handler.handle(answer != 0);
			else
				throw new InvalidPacketException("Wrong requesterId for ConfirmDlgAnswer: messageId=" + messageId
						+ ", answer=" + answer + ", requesterId=" + requesterId);
		}
		else
			throw new InvalidPacketException("Missing handler for ConfirmDlgAnswer: messageId=" + messageId
					+ ", answer=" + answer + ", requesterId=" + requesterId);
		
		session.actionFailed();
	}
	
	public static abstract class AnswerHandler
	{
		public abstract void handle(boolean answer);
		
		private int requesterId;
		
		public final void setRequesterId(int requesterId)
		{
			this.requesterId = requesterId;
		}
	}
}
