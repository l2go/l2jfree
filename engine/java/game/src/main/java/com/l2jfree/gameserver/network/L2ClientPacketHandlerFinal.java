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
package com.l2jfree.gameserver.network;

import java.nio.ByteBuffer;

import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.L2ServerPacket;
import com.l2jfree.network.mmocore.PacketHandler;

/** Turns the opcodes of a client into packets, by {@link ClientPacketTable}. */
public final class L2ClientPacketHandlerFinal implements PacketHandler<L2Client, L2ClientPacket, L2ServerPacket>
{
	private final ClientPacketTable _table = ClientPacketTable.create();
	
	@Override
	public L2ClientPacket handlePacket(ByteBuffer buf, L2Client client, final int opcode)
	{
		return _table.create(client.getState(), opcode, buf,
				(state, opcodes) -> L2ClientSelectorThread.getInstance().printDebug(buf, client, opcodes));
	}
}
