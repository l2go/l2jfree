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
package com.l2jfree.loginserver.network.packets;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.l2jfree.loginserver.network.L2Client;
import com.l2jfree.network.ReceivablePacket;

/**
 * A packet of a client of the login server: it reads a request and later hands it to the handler.
 * 
 * @author KenM
 */
public final class L2ClientPacket extends ReceivablePacket<L2Client, L2ClientPacket, L2ServerPacket>
{
	private final Exchange<?> _exchange;
	private final int _minimumLength;
	
	private L2ClientPacket(Exchange<?> exchange, int minimumLength)
	{
		_exchange = exchange;
		_minimumLength = minimumLength;
	}
	
	/** A packet of at least {@code minimumLength} bytes that carries a request of the given type. */
	public static <R> L2ClientPacket of(Class<R> type, int minimumLength, Function<ByteBuffer, R> reader,
			BiConsumer<R, L2Client> handler)
	{
		return new L2ClientPacket(new Exchange<R>(type, reader, handler), minimumLength);
	}
	
	/** The type of the request this packet carries. */
	public Class<?> requestType()
	{
		return _exchange._type;
	}
	
	@Override
	public String getType()
	{
		return requestType().getSimpleName();
	}
	
	@Override
	protected int getMinimumLength()
	{
		return _minimumLength;
	}
	
	@Override
	protected boolean read() throws BufferUnderflowException, RuntimeException
	{
		_exchange.read(getByteBuffer());
		return true;
	}
	
	@Override
	protected void runImpl()
	{
		_exchange.answer(getClient());
	}
	
	private static final class Exchange<R>
	{
		private final Class<R> _type;
		private final Function<ByteBuffer, R> _reader;
		private final BiConsumer<R, L2Client> _handler;
		
		private @Nullable R _request;
		
		Exchange(Class<R> type, Function<ByteBuffer, R> reader, BiConsumer<R, L2Client> handler)
		{
			_type = type;
			_reader = reader;
			_handler = handler;
		}
		
		void read(ByteBuffer in)
		{
			_request = _reader.apply(in);
		}
		
		void answer(L2Client client)
		{
			_handler.accept(Objects.requireNonNull(_request), client);
		}
	}
}
