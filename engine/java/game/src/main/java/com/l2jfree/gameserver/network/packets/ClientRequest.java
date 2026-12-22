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

import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.l2jfree.network.InvalidPacketException;

/** A packet of a client as the network sees it: it reads a request and later hands it to the handler. */
public final class ClientRequest<R> extends L2ClientPacket
{
	private final Class<R> _type;
	private final Function<PacketReader, R> _reader;
	private final RequestHandler<R> _handler;
	
	private @Nullable R _request;
	
	public ClientRequest(Class<R> type, Function<PacketReader, R> reader, RequestHandler<R> handler)
	{
		_type = type;
		_reader = reader;
		_handler = handler;
	}
	
	public Class<R> requestType()
	{
		return _type;
	}
	
	@Override
	protected void readImpl()
	{
		_request = _reader.apply(new PacketReader(getByteBuffer()));
	}
	
	@Override
	protected void runImpl() throws InvalidPacketException
	{
		_handler.handle(Objects.requireNonNull(_request), new Session(getClient()));
	}
	
	@Override
	public String getType()
	{
		return _type.getSimpleName();
	}
}
