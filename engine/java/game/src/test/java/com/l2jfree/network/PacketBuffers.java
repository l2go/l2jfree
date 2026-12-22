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
package com.l2jfree.network;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.Consumer;

/**
 * Lets a test write or read a packet in a buffer it owns, without a connection: the buffer of a packet is private to
 * this package, so the test reaches it from here.
 */
public final class PacketBuffers
{
	private PacketBuffers()
	{
	}
	
	/**
	 * Runs the writer with a little-endian buffer attached to the current thread, as the network does, and returns the
	 * bytes that were written.
	 */
	public static byte[] written(Consumer<ByteBuffer> writer)
	{
		ByteBuffer buffer = ByteBuffer.allocate(1 << 16).order(ByteOrder.LITTLE_ENDIAN);
		ByteBuffer previous = SendablePacket.attachBuffer(buffer);
		try
		{
			writer.accept(buffer);
		}
		finally
		{
			SendablePacket.restoreBuffer(previous);
		}
		byte[] bytes = new byte[buffer.position()];
		buffer.flip();
		buffer.get(bytes);
		return bytes;
	}
	
	/** Lets the packet read the buffer, as it does with what came from the network. */
	public static void read(ReceivablePacket<?, ?, ?> packet, ByteBuffer buffer)
	{
		packet.setByteBuffer(buffer);
		packet.read();
	}
}
