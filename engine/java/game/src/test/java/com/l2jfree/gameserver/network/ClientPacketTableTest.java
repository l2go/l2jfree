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

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.network.L2Client.GameClientState;
import com.l2jfree.gameserver.network.packets.ClientRequest;
import com.l2jfree.gameserver.network.packets.L2ClientPacket;
import com.l2jfree.gameserver.network.packets.client.ProtocolVersion;
import com.l2jfree.gameserver.network.packets.client.RequestBookMarkSlotInfo;
import com.l2jfree.gameserver.network.packets.client.RequestExCubeGameChangeTeam;
import com.l2jfree.gameserver.settings.OptionsSettings;
import com.l2jfree.gameserver.settings.Settings;

class ClientPacketTableTest
{
	private final ClientPacketTable _table = ClientPacketTable.create();
	private final List<int[]> _unknown = new ArrayList<>();
	private Settings _settings = Settings.current();
	
	@BeforeEach
	void allowTheWarehouse()
	{
		_settings = Settings.current();
		L2Properties operator = new L2Properties().setLog(false);
		operator.setProperty("AllowWarehouse", "true");
		WorldServices.publish(settings -> settings.withOptions(OptionsSettings.from(operator)));
	}
	
	@AfterEach
	void restore()
	{
		WorldServices.publish(settings -> _settings);
	}
	
	@Test
	@DisplayName("every client packet of the server has an opcode")
	void everyPacketIsRegistered() throws Exception
	{
		Set<Class<?>> registered = _table.factories().stream().map(factory -> {
			L2ClientPacket packet = factory.get();
			assertThat(packet).isNotNull();
			return packet instanceof ClientRequest<?> request ? request.requestType() : packet.getClass();
		}).collect(Collectors.toSet());
		
		assertThat(registered).containsExactlyInAnyOrderElementsOf(packetClasses());
	}
	
	@Test
	@DisplayName("an opcode makes the packet of its state")
	void anOpcodeMakesItsPacket()
	{
		assertThat(create(GameClientState.CONNECTED, 0x0e)).extracting(packet -> ((ClientRequest<?>)packet).requestType()).isEqualTo(ProtocolVersion.class);
		assertThat(create(GameClientState.IN_GAME, 0xd0, 0x51, 0x00, 0x00, 0x00, 0x00, 0x00))
				.isInstanceOf(RequestBookMarkSlotInfo.class);
		assertThat(create(GameClientState.IN_GAME, 0xd0, 0x5a, 0x00))
				.as("a third opcode that was not sent counts as zero").isInstanceOf(RequestExCubeGameChangeTeam.class);
		assertThat(_unknown).isEmpty();
	}
	
	@Test
	@DisplayName("an unknown opcode is reported with every opcode read, a skipped one is not")
	void anUnknownOpcodeIsReported()
	{
		assertThat(create(GameClientState.CONNECTED, 0x00)).isNull();
		assertThat(create(GameClientState.IN_GAME, 0xd0, 0xff, 0x7f)).isNull();
		assertThat(create(GameClientState.IN_GAME, 0xd0)).isNull();
		assertThat(create(GameClientState.IN_GAME, 0x10)).isNull();
		
		assertThat(_unknown).containsExactly(new int[] { 0x00 }, new int[] { 0xd0, 0x7fff }, new int[] { 0xd0, -1 });
	}
	
	/** The opcode and the bytes that follow it. */
	private @Nullable L2ClientPacket create(GameClientState state, int opcode, int... rest)
	{
		ByteBuffer buf = ByteBuffer.allocate(rest.length).order(ByteOrder.LITTLE_ENDIAN);
		for (int value : rest)
			buf.put((byte)value);
		buf.flip();
		return _table.create(state, opcode, buf, (unknownState, opcodes) -> _unknown.add(opcodes));
	}
	
	/** A packet class of its own, or a request that reads itself. */
	private static boolean isPacket(Class<?> type)
	{
		if (type.isRecord())
			return Stream.of(type.getDeclaredMethods()).anyMatch(method -> method.getName().equals("read"));
		return L2ClientPacket.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers());
	}
	
	private static List<Class<?>> packetClasses() throws IOException, URISyntaxException, ClassNotFoundException
	{
		String name = ProtocolVersion.class.getPackageName();
		Path directory = Path.of(Objects.requireNonNull(ProtocolVersion.class.getResource("ProtocolVersion.class"))
				.toURI()).resolveSibling(".");
		List<Class<?>> classes = new ArrayList<>();
		try (Stream<Path> files = Files.list(directory))
		{
			for (Path file : files.toList())
			{
				String simple = file.getFileName().toString().replace(".class", "");
				if (simple.contains("$"))
					continue;
				Class<?> type = Class.forName(name + "." + simple, false, ProtocolVersion.class.getClassLoader());
				if (isPacket(type))
					classes.add(type);
			}
		}
		return classes;
	}
}
