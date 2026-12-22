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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.exceptions.base.MockitoException;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.L2Client;
import com.l2jfree.network.PacketBuffers;

/**
 * The bytes of the server packets, as the Gracia Final client reads them. A packet is the contract with the client, and
 * a refactoring of the domain behind it must not change one byte. Every concrete packet of
 * {@code network.packets.server} is built through each of its public constructors from fixed values (domain objects are
 * Mockito mocks that answer with empty values), written into a buffer without a connection, and compared with
 * {@code golden/server/<Packet>/<constructor>.hex}.
 * <p>
 * A constructor that cannot be built here (it needs a running world) or whose bytes differ between two writes (a clock,
 * a random number) has no golden file, and its packet is listed by the ledger as one without a golden. New cases may be
 * added; a recorded case never changes.
 * <p>
 * A packet that reads a domain object is built a second time, as {@code <constructor>.named}, from mocks whose answers
 * follow from the method name, so that two values written in each other's place change the bytes.
 * <p>
 * A first record is explicit: with a {@code RECORD} marker in {@code golden/} the test writes the cases to
 * {@code target/references/golden/server/} and fails, so the pipeline keeps them as an artifact.
 */
class ServerPacketBytesTest
{
	private static final Path DIRECTORY = Path.of("src/test/resources/golden");
	
	private static final Path RECORDED = Path.of("target/references/golden/server");
	
	private static final String PACKAGE = "com.l2jfree.gameserver.network.packets.server";
	
	@Test
	void everyRecordedPacketKeepsItsBytes() throws Exception
	{
		Map<String, String> now = build();
		assertThat(now).as("packets that can be built here").hasSizeGreaterThan(50);
		
		if (Files.exists(DIRECTORY.resolve("RECORD")))
		{
			for (Map.Entry<String, String> entry : now.entrySet())
			{
				Path file = RECORDED.resolve(entry.getKey() + ".hex");
				Files.createDirectories(file.getParent());
				Files.writeString(file, entry.getValue() + "\n", StandardCharsets.UTF_8);
			}
			Files.writeString(RECORDED.getParent().resolve("refused.txt"), REFUSED.entrySet().stream()
					.map(e -> e.getKey() + e.getValue()).collect(Collectors.joining("\n")), StandardCharsets.UTF_8);
			fail("recorded " + now.size() + " cases, commit " + RECORDED.toAbsolutePath());
		}
		
		Path server = DIRECTORY.resolve("server");
		assertThat(server).as("golden/server (add a RECORD file to golden/ to record it)").isDirectory();
		List<String> different = new ArrayList<>();
		List<String> missing = new ArrayList<>();
		try (Stream<Path> files = Files.walk(server))
		{
			for (Path file : (Iterable<Path>)files.filter(f -> f.toString().endsWith(".hex")).sorted()::iterator)
			{
				String key = server.relativize(file).toString().replace('\\', '/');
				key = key.substring(0, key.length() - ".hex".length());
				String recorded = Files.readString(file, StandardCharsets.UTF_8).strip();
				String actual = now.get(key);
				if (actual == null)
					missing.add(key);
				else if (!actual.equals(recorded))
					different.add(key + "\n  recorded " + recorded + "\n  now      " + actual);
			}
		}
		
		assertThat(missing).as("recorded cases that can no longer be built").isEmpty();
		assertThat(different).as("cases whose bytes changed").isEmpty();
	}
	
	/** The case name of every packet that builds and writes the same bytes twice, with its hex. */
	private static Map<String, String> build() throws IOException, URISyntaxException
	{
		Map<String, String> cases = new TreeMap<>();
		for (Class<?> type : packetClasses())
		{
			List<Constructor<?>> constructors = Arrays.stream(type.getConstructors())
					.sorted((a, b) -> caseName(a).compareTo(caseName(b))).collect(Collectors.toList());
			for (Constructor<?> constructor : constructors)
			{
				String key = type.getSimpleName() + "/" + caseName(constructor);
				String empty = stable(constructor, Mockito.RETURNS_DEEP_STUBS);
				if (empty != null)
					cases.put(key, empty);
				String named = stable(constructor, NAMED);
				if (named != null && !named.equals(empty))
					cases.put(key + ".named", named);
			}
		}
		return cases;
	}
	
	private static String caseName(Constructor<?> constructor)
	{
		if (constructor.getParameterCount() == 0)
			return "noargs";
		return Arrays.stream(constructor.getParameterTypes()).map(type -> type.getSimpleName().replace("[]", "Array"))
				.collect(Collectors.joining("-"));
	}
	
	/** The bytes, when two builds give the same ones. */
	private static String stable(Constructor<?> constructor, Answer<Object> answer)
	{
		String first = write(constructor, answer);
		return first != null && first.equals(write(constructor, answer)) ? first : null;
	}
	
	/** A number that follows from the method name, the name itself for text, and the same kind of mock further on. */
	private static final Answer<Object> NAMED = new Answer<>()
	{
		@Override
		public Object answer(InvocationOnMock invocation)
		{
			String name = invocation.getMethod().getName();
			Class<?> type = invocation.getMethod().getReturnType();
			int number = 1 + Math.floorMod(name.hashCode(), 100);
			if (type == void.class)
				return null;
			// a morphed character is looked up in the NPC table, which takes a database
			if (name.equals("isMorphed"))
				return false;
			if (type == String.class || type == CharSequence.class)
				return name;
			if (type.isPrimitive() || type.getPackageName().equals("java.lang") && !type.isArray())
				return primitive(type, number);
			if (type.isEnum())
				return type.getEnumConstants()[number % type.getEnumConstants().length];
			if (type.isArray())
				return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
			if (type.getPackageName().startsWith("java."))
				return defaults(invocation);
			try
			{
				return mock(type, this);
			}
			catch (MockitoException e)
			{
				return null;
			}
		}
	};
	
	private static Object defaults(InvocationOnMock invocation)
	{
		try
		{
			return Mockito.RETURNS_DEFAULTS.answer(invocation);
		}
		catch (Throwable e)
		{
			return null;
		}
	}
	
	private static Object primitive(Class<?> type, int number)
	{
		if (type == int.class || type == Integer.class)
			return number;
		if (type == long.class || type == Long.class)
			return (long)number;
		if (type == short.class || type == Short.class)
			return (short)number;
		if (type == byte.class || type == Byte.class)
			return (byte)number;
		if (type == char.class || type == Character.class)
			return 'x';
		if (type == double.class || type == Double.class)
			return number + 0.5;
		if (type == float.class || type == Float.class)
			return number + 0.5f;
		if (type == boolean.class || type == Boolean.class)
			return number % 2 == 0;
		return null;
	}
	
	/** The packet written through the constructor, or null when it cannot be built or written here. */
	private static String write(Constructor<?> constructor, Answer<Object> answer)
	{
		try
		{
			Object[] arguments = new Object[constructor.getParameterCount()];
			Type[] generic = constructor.getGenericParameterTypes();
			for (int i = 0; i < arguments.length; i++)
				arguments[i] = value(constructor.getParameterTypes()[i], generic[i], i, answer);
			L2ServerPacket packet = (L2ServerPacket)constructor.newInstance(arguments);
			
			L2Player player = mock(L2Player.class, answer);
			L2Client client = mock(L2Client.class);
			when(client.getActiveChar()).thenReturn(player);
			byte[] bytes = PacketBuffers.written(buffer -> packet.writeImpl(client, player));
			return HexFormat.of().formatHex(bytes);
		}
		catch (Throwable e)
		{
			if (answer == NAMED)
				REFUSED.put(constructor.getDeclaringClass().getSimpleName() + "/" + caseName(constructor), reason(e));
			return null;
		}
	}
	
	/** Why a packet could not be built from named mocks, kept with a record. */
	private static final Map<String, String> REFUSED = new TreeMap<>();
	
	private static String reason(Throwable e)
	{
		StringBuilder text = new StringBuilder();
		for (Throwable cause = e; cause != null; cause = cause.getCause())
		{
			text.append(" | ").append(cause.getClass().getSimpleName()).append(": ").append(cause.getMessage());
			Arrays.stream(cause.getStackTrace()).filter(f -> f.getClassName().startsWith("com.l2jfree")).limit(3)
					.forEach(f -> text.append(" @ ").append(f.getFileName()).append(':').append(f.getLineNumber()));
		}
		return text.toString().replace('\n', ' ');
	}
	
	/** A fixed value for a parameter: the same on every run, different for each position. */
	private static Object value(Class<?> type, Type generic, int index, Answer<Object> answer)
	{
		int number = 10 + index;
		if (type == int.class || type == Integer.class)
			return number;
		if (type == long.class || type == Long.class)
			return (long)number;
		if (type == short.class || type == Short.class)
			return (short)number;
		if (type == byte.class || type == Byte.class)
			return (byte)number;
		if (type == char.class || type == Character.class)
			return 'x';
		if (type == double.class || type == Double.class)
			return number + 0.5;
		if (type == float.class || type == Float.class)
			return number + 0.5f;
		if (type == boolean.class || type == Boolean.class)
			return index % 2 == 0;
		if (type == String.class || type == CharSequence.class)
			return "text" + index;
		if (type.isEnum())
			return type.getEnumConstants()[0];
		if (type.isArray())
		{
			Class<?> component = type.getComponentType();
			Object array = java.lang.reflect.Array.newInstance(component, 2);
			for (int i = 0; i < 2; i++)
				java.lang.reflect.Array.set(array, i, value(component, component, index + i, answer));
			return array;
		}
		if (Collection.class.isAssignableFrom(type))
		{
			Object element = element(generic, index, answer);
			if (element == null)
				return type.isAssignableFrom(Set.class) ? Set.of() : List.of();
			return type.isAssignableFrom(Set.class) ? Set.of(element) : new ArrayList<>(List.of(element));
		}
		if (Map.class.isAssignableFrom(type))
			return new TreeMap<>();
		// the domain classes that are final, L2Player among them, are mocked only for the named case: a recorded case
		// with empty values was written with no object there
		if (type.isInterface() || !Modifier.isFinal(type.getModifiers())
				|| answer == NAMED && type.getName().startsWith("com.l2jfree."))
			return mock(type, answer);
		return null;
	}
	
	private static Object element(Type generic, int index, Answer<Object> answer)
	{
		if (generic instanceof ParameterizedType parameterized && parameterized.getActualTypeArguments().length == 1)
		{
			Type argument = parameterized.getActualTypeArguments()[0];
			if (argument instanceof Class<?> type)
				return value(type, type, index, answer);
			if (argument instanceof GenericArrayType)
				return null;
		}
		return null;
	}
	
	private static List<Class<?>> packetClasses() throws IOException, URISyntaxException
	{
		Path root = Path.of(L2ServerPacket.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		Path directory = root.resolve(PACKAGE.replace('.', '/'));
		assertThat(directory).as("compiled server packets").isDirectory();
		List<Class<?>> classes = new ArrayList<>();
		try (Stream<Path> files = Files.list(directory))
		{
			for (Path file : (Iterable<Path>)files.filter(f -> f.toString().endsWith(".class")).sorted()::iterator)
			{
				String name = file.getFileName().toString();
				if (name.contains("$"))
					continue;
				try
				{
					Class<?> type = Class.forName(PACKAGE + "." + name.substring(0, name.length() - ".class".length()));
					if (L2ServerPacket.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers())
							&& Modifier.isPublic(type.getModifiers()))
						classes.add(type);
				}
				catch (ClassNotFoundException | LinkageError e)
				{
					// a class that cannot be loaded here has no golden, and the ledger counts it
				}
			}
		}
		return classes;
	}
}
