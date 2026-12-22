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
package com.l2jfree.gameserver.network.packets;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;

/** The bytes of one packet of a client, read in order. */
public final class PacketReader
{
	private final ByteBuffer _buffer;
	
	public PacketReader(ByteBuffer buffer)
	{
		_buffer = buffer;
	}
	
	public int readC()
	{
		return _buffer.get() & 0xFF;
	}
	
	public int readH()
	{
		return _buffer.getShort() & 0xFFFF;
	}
	
	public int readD()
	{
		return _buffer.getInt();
	}
	
	public long readQ()
	{
		return _buffer.getLong();
	}
	
	public double readF()
	{
		return _buffer.getDouble();
	}
	
	/** A string that ends with a zero character. */
	public String readS()
	{
		StringBuilder sb = new StringBuilder();
		
		for (char c; (c = _buffer.getChar()) != 0;)
			sb.append(c);
		
		return sb.toString();
	}
	
	public void readB(byte[] destination)
	{
		_buffer.get(destination);
	}
	
	public void readB(byte[] destination, int offset, int length)
	{
		_buffer.get(destination, offset, length);
	}
	
	public int getAvaliableBytes()
	{
		return _buffer.remaining();
	}
	
	public void skip(int bytes)
	{
		if (_buffer.remaining() < bytes)
			throw new BufferUnderflowException();
		
		_buffer.position(_buffer.position() + bytes);
	}
	
	public void skipAll()
	{
		_buffer.position(_buffer.limit());
	}
}
