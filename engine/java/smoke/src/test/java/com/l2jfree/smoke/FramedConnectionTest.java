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
package com.l2jfree.smoke;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FramedConnectionTest
{
	@Test
	@DisplayName("a frame cut short is reported with the bytes that arrived")
	void cutFrame() throws IOException, SmokeException
	{
		try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
				FramedConnection client = FramedConnection.open("world",
						InetAddress.getLoopbackAddress().getHostAddress(), server.getLocalPort(), Deadline.after(10)))
		{
			try (Socket peer = server.accept())
			{
				// a frame of 10 bytes, of which only the length and 3 of its 8 bytes are sent
				peer.getOutputStream().write(new byte[] { 10, 0, 1, 2, 3 });
			}
			
			assertThatThrownBy(() -> client.receive(5000L)).isInstanceOf(SmokeException.class)
					.hasMessage("the server closed the connection in the middle of a packet (3 of 8 body bytes)");
		}
	}
}
