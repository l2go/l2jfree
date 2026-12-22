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
import java.util.Objects;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.gameserver.network.SystemMessageId;
import com.l2jfree.gameserver.network.packets.server.ActionFailed;
import com.l2jfree.network.InvalidPacketException;
import com.l2jfree.network.ReceivablePacket;

/**
 * Packets received by the game server from clients
 * 
 * @author KenM
 */
public class L2ClientPacket extends ReceivablePacket<L2Client, L2ClientPacket, L2ServerPacket>
{
	protected static final Logger _log = LoggerFactory.getLogger(L2ClientPacket.class);
	
	/** The request this packet carries; a subclass that reads and runs itself has none. */
	private final @Nullable Exchange<?> _exchange;
	
	protected L2ClientPacket()
	{
		_exchange = null;
	}
	
	private L2ClientPacket(Exchange<?> exchange)
	{
		_exchange = exchange;
	}
	
	/** A packet that reads a request and later hands it to the handler. */
	public static <R> L2ClientPacket of(Class<R> type, Function<PacketReader, R> reader, RequestHandler<R> handler)
	{
		return new L2ClientPacket(new Exchange<>(type, reader, handler));
	}
	
	/** The type of the request this packet carries, or the class of a packet that has none. */
	public final Class<?> requestType()
	{
		return _exchange == null ? getClass() : _exchange._type;
	}
	
	@Override
	public String getType()
	{
		return requestType().getSimpleName();
	}
	
	@Override
	protected final boolean read() throws BufferUnderflowException, RuntimeException
	{
		readImpl();
		return true;
	}
	
	protected void readImpl() throws BufferUnderflowException, RuntimeException
	{
		Objects.requireNonNull(_exchange).read(new PacketReader(getByteBuffer()));
	}
	
	/**
	 * Spawn protect removal moved to subclasses, take care of it.<br>
	 * <ul>
	 * <li>Action (if it's the second click on the target)</li>
	 * <li>AttackRequest</li>
	 * <li>MoveBackwardToLocation</li>
	 * <li>RequestActionUse</li>
	 * <li>RequestMagicSkillUse</li>
	 * </ul>
	 * It could include pickup and talk too, but less is better.
	 */
	@Override
	protected void runImpl() throws InvalidPacketException, RuntimeException
	{
		Objects.requireNonNull(_exchange).answer(new Session(getClient()));
	}
	
	protected final void sendPacket(SystemMessageId sm)
	{
		getClient().sendPacket(sm.getSystemMessage());
	}
	
	protected final L2Player getActiveChar()
	{
		return getClient().getActiveChar();
	}
	
	protected final void requestFailed(SystemMessageId sm)
	{
		requestFailed(sm.getSystemMessage());
	}
	
	protected final void requestFailed(L2ServerPacket gsp)
	{
		sendPacket(gsp);
		sendAF();
	}
	
	protected final void sendAF()
	{
		sendPacket(ActionFailed.STATIC_PACKET);
	}
	
	protected final long readCompQ()
	{
		return readQ();
	}
	
	private static final class Exchange<R>
	{
		private final Class<R> _type;
		private final Function<PacketReader, R> _reader;
		private final RequestHandler<R> _handler;
		
		private @Nullable R _request;
		
		Exchange(Class<R> type, Function<PacketReader, R> reader, RequestHandler<R> handler)
		{
			_type = type;
			_reader = reader;
			_handler = handler;
		}
		
		void read(PacketReader in)
		{
			_request = _reader.apply(in);
		}
		
		void answer(Session session) throws InvalidPacketException
		{
			_handler.handle(Objects.requireNonNull(_request), session);
		}
	}
}
