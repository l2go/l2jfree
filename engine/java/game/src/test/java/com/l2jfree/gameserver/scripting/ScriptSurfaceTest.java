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
package com.l2jfree.gameserver.scripting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * The surface of the game that the Jython scripts of the datapack call. A script is compiled without a Java compiler,
 * so a renamed or removed method fails only when the script runs. This test records every signature that a script can
 * reach by a name that some script calls, and fails when a recorded signature is gone while its name is still called
 * or its class is still imported. New signatures may appear.
 * <p>
 * The surface is the public methods and constructors, declared in {@code com.l2jfree} classes, of
 * <ul>
 * <li>the classes that the scripts import,</li>
 * <li>the types of the parameters of the callbacks of a quest ({@code onTalk}, {@code onKill}, ...), and</li>
 * <li>the types that those methods return, to a depth of two,</li>
 * </ul>
 * whose name appears as {@code .name(} in a script. A signature is written {@code type#name(parameters)result}.
 * <p>
 * A first record is explicit: with a {@code RECORD} marker in {@code script-surface/} the test writes the surface to
 * {@code target/references/script-surface/} and fails, so the pipeline keeps it as an artifact.
 */
class ScriptSurfaceTest
{
	private static final Path SCRIPTS = Path.of("../../../l2jfree-datapack/data/scripts");
	
	private static final Path DIRECTORY = Path.of("src/test/resources/script-surface");
	
	private static final Path RECORDED = Path.of("target/references/script-surface");
	
	private static final Pattern FROM_IMPORT = Pattern.compile("^\\s*from\\s+(com\\.l2jfree[\\w.]*)\\s+import\\s+(.+?)\\s*$");
	
	private static final Pattern PLAIN_IMPORT = Pattern.compile("^\\s*import\\s+(com\\.l2jfree[\\w.]*)\\s*$");
	
	private static final Pattern CALL = Pattern.compile("\\.([A-Za-z_]\\w*)\\s*\\(");
	
	private static final Pattern ACCESS = Pattern.compile("\\.([A-Za-z_]\\w*)");
	
	private static final String QUEST = "com.l2jfree.gameserver.model.quest.Quest";
	
	@Test
	void everySignatureThatAScriptCallsIsStillThere() throws Exception
	{
		Scripts scripts = readScripts();
		assertThat(scripts.imported).as("classes the scripts import").hasSizeGreaterThan(50);
		assertThat(scripts.called).as("method names the scripts call").hasSizeGreaterThan(200);
		
		Set<String> current = surface(scripts);
		if (Files.exists(DIRECTORY.resolve("RECORD")))
		{
			Files.createDirectories(RECORDED);
			Files.write(RECORDED.resolve("surface.txt"), current, StandardCharsets.UTF_8);
			fail("recorded, commit it: " + RECORDED.toAbsolutePath());
		}
		
		Path file = DIRECTORY.resolve("surface.txt");
		assertThat(file).as("surface.txt (add a RECORD file to script-surface/ to record it)").isRegularFile();
		List<String> missing = new ArrayList<>();
		for (String line : Files.readAllLines(file, StandardCharsets.UTF_8))
		{
			if (line.isBlank() || line.startsWith("#"))
				continue;
			String signature = renamed(line);
			if (current.contains(signature))
				continue;
			String type = signature.substring(0, signature.indexOf('#'));
			int end = signature.indexOf('(') >= 0 ? signature.indexOf('(') : signature.indexOf(':');
			String name = signature.substring(signature.indexOf('#') + 1, end);
			if (scripts.accessed.contains(name) || scripts.imported.contains(type))
				missing.add(line);
		}
		
		assertThat(missing).as("signatures that scripts still call and that the code no longer has "
				+ "(a moved class is listed in ledger/renames.tsv of the platform module)").isEmpty();
	}
	
	/** The callbacks that scripts override are not called by scripts, so the surface cannot find them: they are listed. */
	@Test
	void aQuestStillHasTheCallbacksThatScriptsOverride() throws Exception
	{
		Class<?> quest = load(QUEST).orElseThrow();
		Map<String, Integer> callbacks = Map.ofEntries(Map.entry("onAttack/4", 4), Map.entry("onAttack/5", 5),
				Map.entry("onDeath/3", 3), Map.entry("onAdvEvent/3", 3), Map.entry("onEvent/2", 2), Map.entry("onKill/3", 3),
				Map.entry("onTalk/2", 2), Map.entry("onFirstTalk/2", 2), Map.entry("onAcquireSkillList/2", 2),
				Map.entry("onAcquireSkillInfo/3", 3), Map.entry("onAcquireSkill/3", 3), Map.entry("onSkillSee/5", 5),
				Map.entry("onSpellFinished/3", 3), Map.entry("onSpawn/1", 1), Map.entry("onFactionCall/4", 4),
				Map.entry("onAggroRangeEnter/3", 3), Map.entry("onEnterWorld/1", 1), Map.entry("onEnterZone/2", 2),
				Map.entry("onExitZone/2", 2), Map.entry("onArrived/1", 1));
		Set<String> declared = Arrays.stream(quest.getDeclaredMethods())
				.map(method -> method.getName() + "/" + method.getParameterCount()).collect(Collectors.toSet());
		
		assertThat(declared).containsAll(callbacks.keySet());
	}
	
	private static Set<String> surface(Scripts scripts) throws Exception
	{
		Set<Class<?>> types = new LinkedHashSet<>();
		for (String name : scripts.imported)
			load(name).ifPresent(types::add);
		
		Class<?> quest = load(QUEST).orElseThrow();
		for (Method method : quest.getDeclaredMethods())
			if (method.getName().startsWith("on") && !Modifier.isPrivate(method.getModifiers()))
				for (Class<?> parameter : method.getParameterTypes())
					if (ours(parameter))
						types.add(parameter);
		types.add(quest);
		
		Set<Class<?>> reached = new LinkedHashSet<>(types);
		Set<Class<?>> frontier = new LinkedHashSet<>(types);
		for (int depth = 0; depth < 2; depth++)
		{
			Set<Class<?>> next = new LinkedHashSet<>();
			for (Class<?> type : frontier)
				for (Method method : surfaceMethods(type, scripts))
					if (ours(method.getReturnType()) && reached.add(method.getReturnType()))
						next.add(method.getReturnType());
			frontier = next;
		}
		
		Set<String> lines = new TreeSet<>();
		for (Class<?> type : reached)
		{
			for (Method method : surfaceMethods(type, scripts))
				lines.add(type.getName() + "#" + method.getName() + "(" + names(method.getParameterTypes()) + ")"
						+ method.getReturnType().getName());
			if (scripts.imported.contains(type.getName()))
				for (java.lang.reflect.Field field : type.getFields())
					if (ours(field.getDeclaringClass()) && scripts.accessed.contains(field.getName()))
						lines.add(type.getName() + "#" + field.getName() + ":" + field.getType().getName());
			if (scripts.imported.contains(type.getName()))
				for (Constructor<?> constructor : type.getConstructors())
					if (ours(constructor.getDeclaringClass()))
						lines.add(type.getName() + "#<init>(" + names(constructor.getParameterTypes()) + ")void");
		}
		return lines;
	}
	
	/** The public methods declared by our code whose name some script calls. */
	private static List<Method> surfaceMethods(Class<?> type, Scripts scripts)
	{
		return Arrays.stream(type.getMethods()).filter(method -> ours(method.getDeclaringClass()) && !method.isSynthetic()
				&& scripts.called.contains(method.getName())).toList();
	}
	
	private static boolean ours(Class<?> type)
	{
		return !type.isPrimitive() && !type.isArray() && type.getName().startsWith("com.l2jfree.");
	}
	
	private static String names(Class<?>[] types)
	{
		return Arrays.stream(types).map(Class::getName).collect(Collectors.joining(","));
	}
	
	private static java.util.Optional<Class<?>> load(String name)
	{
		try
		{
			return java.util.Optional.of(Class.forName(name, false, ScriptSurfaceTest.class.getClassLoader()));
		}
		catch (ClassNotFoundException | LinkageError e)
		{
			return java.util.Optional.empty();
		}
	}
	
	/** A recorded line with the classes that moved or were renamed since, from the list of the platform module. */
	private static String renamed(String line) throws IOException
	{
		Path renames = Path.of("../platform/src/test/resources/ledger/renames.tsv");
		if (!Files.exists(renames))
			return line;
		String result = line;
		for (String entry : Files.readAllLines(renames, StandardCharsets.UTF_8))
		{
			String[] parts = entry.split("\t");
			if (parts.length >= 2 && !entry.startsWith("#") && !parts[0].isBlank())
				result = result.replace(parts[0], parts[1]);
		}
		return result;
	}
	
	private static Scripts readScripts() throws IOException
	{
		Set<String> imported = new TreeSet<>();
		Set<String> called = new TreeSet<>();
		Set<String> accessed = new TreeSet<>();
		try (Stream<Path> files = Files.walk(SCRIPTS))
		{
			for (Path file : (Iterable<Path>)files.filter(f -> f.toString().endsWith(".py"))::iterator)
				for (String line : Files.readAllLines(file, StandardCharsets.ISO_8859_1))
				{
					Matcher from = FROM_IMPORT.matcher(line);
					if (from.matches())
						for (String part : from.group(2).split(","))
						{
							String name = part.strip().split("\\s+")[0];
							if (!name.isEmpty() && !name.equals("*") && !name.startsWith("("))
								imported.add(from.group(1) + "." + name);
						}
					Matcher plain = PLAIN_IMPORT.matcher(line);
					if (plain.matches())
						imported.add(plain.group(1));
					Matcher call = CALL.matcher(line);
					while (call.find())
						called.add(call.group(1));
					Matcher access = ACCESS.matcher(line);
					while (access.find())
						accessed.add(access.group(1));
				}
		}
		return new Scripts(imported, called, accessed);
	}
	
	private record Scripts(Set<String> imported, Set<String> called, Set<String> accessed)
	{
	}
}
