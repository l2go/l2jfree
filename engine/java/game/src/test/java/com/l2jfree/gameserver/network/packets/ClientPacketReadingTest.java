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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.network.packets.client.ProtocolVersion;
import com.l2jfree.network.PacketBuffers;

/**
 * What the client packets read from the bytes of a client. A packet is the contract with the client, and a refactoring
 * must not change how one byte of it is understood. Every concrete client packet reads each of a few fixed inputs; how
 * many bytes it took, what it threw and the values it holds, in the order they are declared, are compared with
 * {@code golden/client/<Packet>.txt}. New cases may be added; a recorded case never changes.
 * <p>
 * A first record is explicit: with a {@code RECORD} marker in {@code golden/client/} the test writes the cases to
 * {@code target/references/golden/client/} and fails, so the pipeline keeps them as an artifact.
 */
class ClientPacketReadingTest
{
	private static final Path DIRECTORY = Path.of("src/test/resources/golden/client");
	
	private static final Path RECORDED = Path.of("target/references/golden/client");
	
	/** How many elements of an array or a collection are written out. */
	private static final int SHOWN = 16;
	
	@Test
	void everyClientPacketReadsTheSameValues() throws Exception
	{
		Map<String, String> now = new TreeMap<>();
		for (Class<?> type : packetClasses())
			now.put(type.getSimpleName(), cases(type));
		assertThat(now).as("client packets").hasSizeGreaterThan(200);
		
		if (Files.exists(DIRECTORY.resolve("RECORD")))
		{
			Files.createDirectories(RECORDED);
			for (Map.Entry<String, String> entry : now.entrySet())
				Files.writeString(RECORDED.resolve(entry.getKey() + ".txt"), entry.getValue(), StandardCharsets.UTF_8);
			fail("recorded " + now.size() + " packets, commit " + RECORDED.toAbsolutePath());
		}
		
		List<String> different = new ArrayList<>();
		for (Map.Entry<String, String> entry : now.entrySet())
		{
			Path file = DIRECTORY.resolve(entry.getKey() + ".txt");
			if (!Files.exists(file) || !same(Files.readString(file, StandardCharsets.UTF_8), entry.getValue()))
				different.add(entry.getKey() + "\n" + entry.getValue());
		}
		assertThat(different).as("packets that read something else than golden/client has").isEmpty();
	}
	
	/**
	 * A packet that threw is never run, and a request that threw holds nothing, so of such a case only the bytes read and
	 * what was thrown are compared.
	 */
	private static boolean same(String recorded, String actual)
	{
		return recorded.lines().map(ClientPacketReadingTest::comparable).toList()
				.equals(actual.lines().map(ClientPacketReadingTest::comparable).toList());
	}
	
	private static String comparable(String line)
	{
		return line.contains(" threw ") ? line.substring(0, line.indexOf('(')) : line;
	}
	
	private static String cases(Class<?> type) throws ReflectiveOperationException
	{
		StringBuilder text = new StringBuilder();
		for (Map.Entry<String, byte[]> input : inputs().entrySet())
		{
			ByteBuffer buffer = ByteBuffer.wrap(input.getValue()).order(ByteOrder.LITTLE_ENDIAN);
			String thrown = "";
			String values = "()";
			if (type.isRecord())
			{
				try
				{
					Object request = type.getMethod("read", PacketReader.class).invoke(null, new PacketReader(buffer));
					values = components(Objects.requireNonNull(request));
				}
				catch (InvocationTargetException e)
				{
					thrown = " threw " + Objects.requireNonNull(e.getCause()).getClass().getSimpleName();
				}
			}
			else
			{
				Constructor<?> constructor = type.getDeclaredConstructor();
				constructor.setAccessible(true);
				L2ClientPacket packet = (L2ClientPacket)constructor.newInstance();
				try
				{
					PacketBuffers.read(packet, buffer);
				}
				catch (RuntimeException e)
				{
					thrown = " threw " + e.getClass().getSimpleName();
				}
				values = fields(packet, L2ClientPacket.class);
			}
			text.append(input.getKey()).append(": read ").append(buffer.position()).append(thrown).append(' ')
					.append(values).append('\n');
		}
		return text.toString();
	}
	
	/** The inputs: nothing, zeros, small numbers, numbers that tell the positions apart, short strings. */
	private static Map<String, byte[]> inputs()
	{
		Map<String, byte[]> inputs = new LinkedHashMap<>();
		inputs.put("empty", new byte[0]);
		inputs.put("zeros", new byte[256]);
		inputs.put("ones", ints(64, 1, 0));
		inputs.put("counting", ints(64, 1, 1));
		// a count and exactly so many numbers after it, for the packets that check the length of a list
		for (int count = 1; count <= 2; count++)
			for (int rest = 1; rest <= 8; rest++)
			{
				ByteBuffer buffer = ByteBuffer.wrap(ints(1 + count * rest, 1, 1)).order(ByteOrder.LITTLE_ENDIAN);
				buffer.putInt(0, count);
				inputs.put("list of " + count + " by " + rest, buffer.array());
			}
		ByteBuffer strings = ByteBuffer.allocate(256).order(ByteOrder.LITTLE_ENDIAN);
		for (int i = 0; strings.remaining() >= 4; i++)
			strings.putChar((char)('a' + i % 26)).putChar('\0');
		inputs.put("strings", strings.array());
		return inputs;
	}
	
	private static byte[] ints(int count, int first, int step)
	{
		ByteBuffer buffer = ByteBuffer.allocate(count * Integer.BYTES).order(ByteOrder.LITTLE_ENDIAN);
		for (int i = 0; i < count; i++)
			buffer.putInt(first + i * step);
		return buffer.array();
	}
	
	/** The values of the instance fields, those of the superclasses below {@code top} first. */
	private static String fields(Object object, Class<?> top) throws ReflectiveOperationException
	{
		List<Field> fields = new ArrayList<>();
		for (Class<?> type = object.getClass(); type != null && type != top; type = type.getSuperclass())
		{
			List<Field> declared = new ArrayList<>();
			for (Field field : type.getDeclaredFields())
				if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic())
					declared.add(field);
			fields.addAll(0, declared);
		}
		StringJoiner values = new StringJoiner(", ", "(", ")");
		for (Field field : fields)
		{
			field.setAccessible(true);
			values.add(value(field.get(object)));
		}
		return values.toString();
	}
	
	/** The components of a request, written as the fields of a packet are. */
	private static String components(Object request) throws ReflectiveOperationException
	{
		StringJoiner values = new StringJoiner(", ", "(", ")");
		for (RecordComponent component : request.getClass().getRecordComponents())
			values.add(value(component.getAccessor().invoke(request)));
		return values.toString();
	}
	
	private static String value(@Nullable Object value) throws ReflectiveOperationException
	{
		if (value == null || value instanceof Number || value instanceof Boolean || value instanceof Enum<?>)
			return String.valueOf(value);
		if (value instanceof CharSequence || value instanceof Character)
			return quoted(value.toString());
		if (value.getClass().isArray())
		{
			int length = Array.getLength(value);
			StringJoiner values = new StringJoiner(", ", length + "[", "]");
			for (int i = 0; i < Math.min(length, SHOWN); i++)
				values.add(value(Array.get(value, i)));
			return values.toString();
		}
		if (value instanceof Collection<?> collection)
			return value(collection.toArray());
		assertThat(value.getClass().getName()).as("a value of a packet").startsWith("com.l2jfree.");
		return fields(value, Object.class);
	}
	
	private static String quoted(String text)
	{
		StringBuilder quoted = new StringBuilder("\"");
		text.chars().forEach(c -> {
			if (c >= ' ' && c < 127 && c != '"' && c != '\\')
				quoted.append((char)c);
			else
				quoted.append(String.format("\\u%04x", c));
		});
		return quoted.append('"').toString();
	}
	
	private static List<Class<?>> packetClasses()
			throws IOException, URISyntaxException, ClassNotFoundException
	{
		String name = ProtocolVersion.class.getPackageName();
		Path directory = Path.of(Objects.requireNonNull(ProtocolVersion.class.getResource("ProtocolVersion.class"))
				.toURI()).resolveSibling(".");
		List<Class<?>> classes = new ArrayList<>();
		try (Stream<Path> files = Files.list(directory))
		{
			for (Path file : files.sorted().toList())
			{
				String simple = file.getFileName().toString().replace(".class", "");
				if (simple.contains("$"))
					continue;
				Class<?> type = Class.forName(name + "." + simple, true, ProtocolVersion.class.getClassLoader());
				if (type.isRecord() ? Stream.of(type.getDeclaredMethods()).anyMatch(method -> method.getName().equals("read"))
						: L2ClientPacket.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers()))
					classes.add(type);
			}
		}
		return classes;
	}
}
