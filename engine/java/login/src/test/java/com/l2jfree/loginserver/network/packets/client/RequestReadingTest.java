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
package com.l2jfree.loginserver.network.packets.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.BufferOverflowException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.jupiter.api.Test;

/** How the requests of a login client are read: the values, the bytes taken and a packet that is too short. */
class RequestReadingTest
{
	@Test
	void theSessionOfAuthGameGuardIsFollowedByThirtyFiveBytes()
	{
		final ByteBuffer in = buffer(4 + 35).putInt(0, 0x01020304);
		
		assertThat(AuthGameGuard.read(in).sessionId()).isEqualTo(0x01020304);
		assertThat(in.remaining()).isZero();
		assertThatThrownBy(() -> AuthGameGuard.read(buffer(4 + 34))).isInstanceOf(BufferUnderflowException.class);
	}
	
	@Test
	void theServerListRequestCarriesTwoKeys()
	{
		final ByteBuffer in = buffer(8 + 23).putInt(0, 7).putInt(4, -8);
		
		assertThat(RequestServerList.read(in)).isEqualTo(new RequestServerList(7, -8));
		assertThat(in.remaining()).isZero();
		assertThatThrownBy(() -> RequestServerList.read(buffer(8 + 22))).isInstanceOf(BufferUnderflowException.class);
	}
	
	@Test
	void theServerLoginRequestCarriesTwoKeysAndAnUnsignedServer()
	{
		final ByteBuffer in = buffer(9 + 22).putInt(0, 7).putInt(4, -8).put(8, (byte)200);
		
		assertThat(RequestServerLogin.read(in)).isEqualTo(new RequestServerLogin(7, -8, 200));
		assertThat(in.remaining()).isZero();
		assertThatThrownBy(() -> RequestServerLogin.read(buffer(9 + 21))).isInstanceOf(BufferUnderflowException.class);
	}
	
	@Test
	void theLoginRequestKeepsItsEncryptedBlock()
	{
		final ByteBuffer in = buffer(128 + 47).put(0, (byte)5).put(127, (byte)6);
		
		final byte[] raw = RequestAuthLogin.read(in).raw();
		
		assertThat(raw).hasSize(128).startsWith((byte)5).endsWith((byte)6);
		assertThat(in.remaining()).isZero();
		assertThatThrownBy(() -> RequestAuthLogin.read(buffer(128 + 46))).isInstanceOf(BufferUnderflowException.class);
	}
	
	@Test
	void theCardRequestIsExactlyItsSize()
	{
		assertThat(RequestSubmitCardNo.read(buffer(151)).raw()).hasSize(151);
		assertThatThrownBy(() -> RequestSubmitCardNo.read(buffer(150))).isInstanceOf(BufferOverflowException.class);
		assertThatThrownBy(() -> RequestSubmitCardNo.read(buffer(152))).isInstanceOf(BufferOverflowException.class);
	}
	
	private static ByteBuffer buffer(int size)
	{
		return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
	}
}
