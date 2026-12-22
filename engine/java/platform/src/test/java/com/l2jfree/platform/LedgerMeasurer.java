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
package com.l2jfree.platform;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.l2jfree.platform.LedgerFile.Metric;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * Measures what the modernization moves, from the class files of the modules and from their sources. Every measure is a
 * count per class, so that a regression names the class that caused it. Nothing here judges: the numbers are compared with
 * the ledger by {@link ModernizationLedgerTest}.
 */
final class LedgerMeasurer
{
	private static final String CONFIG = "com.l2jfree.Config";
	
	private static final String RND = "com.l2jfree.tools.random.Rnd";
	
	private static final String SERVER_PACKETS = "com.l2jfree.gameserver.network.packets.server.";
	
	private static final List<Path> SOURCE_ROOTS = List.of(Path.of("../commons/src/main/java"),
			Path.of("../login/src/main/java"), Path.of("../game/src/main/java"));
	
	private static final Path SCRIPTS = Path.of("../../../l2jfree-datapack/data/scripts");
	
	/**
	 * The recorded bytes of the server packets, and the place where a recording run of the game module writes them
	 * before they are committed: a packet that has a recording is not counted as one without.
	 */
	private static final List<Path> GOLDEN_SERVER = List.of(Path.of("../game/src/test/resources/golden/server"),
			Path.of("../game/target/references/golden/server"));
	
	/**
	 * Classes where a broad catch is the job: the point where a task of a thread pool, a selector thread or a packet
	 * handler would otherwise end its thread, and the end of the server start. Each one logs and goes on.
	 */
	private static final Map<String, String> CATCH_BOUNDARIES = Map.of(
			"com.l2jfree.gameserver.ThreadPoolManager", "a failing task must not end its worker thread",
			"com.l2jfree.gameserver.GameServer", "the start reports what failed and stops",
			"com.l2jfree.gameserver.network.L2ClientSelectorThread", "a bad client must not end the selector",
			"com.l2jfree.gameserver.network.packets.L2ClientPacket", "a failing packet closes its client, not the thread");
	
	/**
	 * Classes that write to the console on purpose: the code that runs before the logging is configured, the appender
	 * that is the console, and developer tools with a {@code main}. Each is a boundary, not a place to log.
	 */
	private static final Map<String, String> CONSOLE_BOUNDARIES = Map.of(
			"com.l2jfree.L2AutoInitialization", "runs before the logging exists and redirects the console into it",
			"com.l2jfree.util.logging.ProcessStdoutAppender", "is the appender that writes to the console",
			"com.l2jfree.tools.codec.Base64", "the main of the codec tool",
			"com.l2jfree.versionning.Locator", "the launcher that reports a missing tools.jar",
			"com.l2jfree.gameserver.util.GPLLicenseChecker", "a developer tool with a main",
			"com.l2jfree.gameserver.util.ModuleTester", "a developer tool with a main");
	
	private final JavaClasses _classes;
	
	private final Path _immutableStatics;
	
	LedgerMeasurer(Path immutableStatics)
	{
		_immutableStatics = immutableStatics;
		_classes = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
				.importPackages("com.l2jfree");
	}
	
	Map<String, Metric> measure() throws IOException
	{
		Map<String, Metric> metrics = new TreeMap<>();
		metrics.put("singletonHolders", singletonHolders());
		metrics.put("worldDoors", worldDoors());
		metrics.put("getInstanceCalls", getInstanceCalls());
		metrics.put("configAccess", configAccess());
		metrics.put("jdbcOutsidePersistence", jdbcOutsidePersistence());
		metrics.put("packetsFromDomain", packetsFromDomain());
		metrics.put("worldSynchronization", worldSynchronization());
		metrics.put("broadCatch", broadCatch());
		metrics.put("printStackTrace", printStackTrace());
		metrics.put("systemOutErr", systemOutErr());
		metrics.put("gameRandomAndClock", gameRandomAndClock());
		metrics.put("mutableStatics", mutableStatics());
		metrics.put("classLineBudget", classLineBudget());
		metrics.put("npcInstanceClasses", npcInstanceClasses());
		metrics.put("serverPacketsWithoutGolden", serverPacketsWithoutGolden());
		metrics.put("clientPacketsWithLogic", clientPacketsWithLogic());
		metrics.put("pythonFiles", pythonFiles());
		metrics.put("pythonForbiddenImports", pythonForbiddenImports());
		metrics.put("cvsTags", sourceMatches(Pattern.compile("\\$(Id|Log|Revision|Author|Date|Header|Source):")));
		metrics.put("commentedCode", commentedCode());
		metrics.put("packagesWithoutInfo", packagesWithoutInfo());
		return metrics;
	}
	
	// ---- bytecode -------------------------------------------------------------------------------------------------
	
	private Metric singletonHolders()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
		{
			// the instance in a field of the class itself, or in a nested holder class that points back to it
			boolean holds = javaClass.getFields().stream().anyMatch(field -> isStatic(field) && field.getRawType().equals(javaClass));
			if (!holds)
				holds = javaClass.getFields().stream().anyMatch(field -> isStatic(field)
						&& field.getRawType().getName().startsWith(javaClass.getName() + "$")
						&& field.getRawType().getFields().stream().anyMatch(inner -> isStatic(inner) && inner.getRawType().equals(javaClass)));
			if (holds)
				counter.addOnce(javaClass.getName());
		}
		return counter.metric();
	}
	
	private Metric worldDoors()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			for (JavaMethod method : javaClass.getMethods())
			{
				if (!method.getName().equals("getInstance") || !method.getRawParameterTypes().isEmpty()
						|| !method.getModifiers().contains(JavaModifier.STATIC))
					continue;
				boolean door = method.getMethodCallsFromSelf().stream()
						.anyMatch(call -> call.getTargetOwner().getName().equals("com.l2jfree.gameserver.WorldServices")
								&& call.getName().equals("current"));
				if (door)
					counter.add(javaClass.getName());
			}
		return counter.metric();
	}
	
	private Metric getInstanceCalls()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			javaClass.getMethodCallsFromSelf().stream()
					.filter(call -> call.getName().equals("getInstance") && call.getTarget().getRawParameterTypes().isEmpty()
							&& call.getTargetOwner().getName().startsWith("com.l2jfree."))
					.forEach(call -> counter.add(javaClass.getName()));
		return counter.metric();
	}
	
	private Metric configAccess()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			javaClass.getFieldAccessesFromSelf().stream().filter(access -> access.getTargetOwner().getName().equals(CONFIG)
					&& access.getTarget().resolveMember().map(field -> !field.getModifiers().contains(JavaModifier.PRIVATE)).orElse(true))
					.forEach(access -> counter.add(javaClass.getName()));
		return counter.metric();
	}
	
	/** The same classes the ratchet of direct database access names: java.sql or the pool, outside persistence. */
	private Metric jdbcOutsidePersistence()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : _classes)
		{
			if (!javaClass.getPackageName().startsWith("com.l2jfree.gameserver") || javaClass.getPackageName().contains(".persistence"))
				continue;
			boolean direct = javaClass.getDirectDependenciesFromSelf().stream().anyMatch(dependency -> {
				JavaClass target = dependency.getTargetClass();
				return target.getPackageName().startsWith("java.sql") || target.getFullName().equals("com.l2jfree.L2DatabaseFactory");
			});
			if (direct)
				counter.addOnce(javaClass.getName());
		}
		return counter.metric();
	}
	
	private Metric packetsFromDomain()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
		{
			if (!javaClass.getPackageName().startsWith("com.l2jfree.gameserver") || javaClass.getPackageName().contains(".network"))
				continue;
			javaClass.getMethodCallsFromSelf().stream()
					.filter(call -> call.getName().equals("sendPacket") || call.getName().startsWith("broadcastPacket"))
					.forEach(call -> counter.add(javaClass.getName()));
			javaClass.getConstructorCallsFromSelf().stream()
					.filter(call -> call.getTargetOwner().getName().startsWith(SERVER_PACKETS))
					.forEach(call -> counter.add(javaClass.getName()));
		}
		return counter.metric();
	}
	
	private Metric worldSynchronization() throws IOException
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
		{
			if (!inWorld(javaClass.getName()))
				continue;
			for (JavaField field : javaClass.getFields())
			{
				String type = field.getRawType().getName();
				if (field.getModifiers().contains(JavaModifier.VOLATILE) || type.startsWith("java.util.concurrent.atomic.Atomic")
						|| type.startsWith("java.util.concurrent.Concurrent") || type.startsWith("java.util.concurrent.CopyOnWrite"))
					counter.add(javaClass.getName());
			}
		}
		// synchronized is a modifier of a method and a keyword of a block: both are found in the source
		Pattern synchronizedKeyword = Pattern.compile("\\bsynchronized\\b");
		for (SourceFile source : sources())
			if (inWorld(source.className()))
				for (String line : source.codeLines())
					if (synchronizedKeyword.matcher(line).find())
						counter.add(source.className());
		return counter.metric();
	}
	
	private Metric broadCatch() throws IOException
	{
		Pattern broad = Pattern.compile("catch\\s*\\(\\s*(?:final\\s+)?(?:java\\.lang\\.)?(Exception|Throwable|RuntimeException)\\b");
		Counter counter = new Counter();
		for (SourceFile source : sources())
		{
			if (CATCH_BOUNDARIES.containsKey(source.className()))
				continue;
			for (String line : source.codeLines())
				if (broad.matcher(line).find())
					counter.add(source.className());
		}
		return counter.metric();
	}
	
	private Metric printStackTrace()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			javaClass.getMethodCallsFromSelf().stream().filter(call -> call.getName().equals("printStackTrace")
					&& call.getTarget().getRawParameterTypes().isEmpty()).forEach(call -> counter.add(javaClass.getName()));
		return counter.metric();
	}
	
	private Metric systemOutErr()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			if (!CONSOLE_BOUNDARIES.containsKey(javaClass.getName().replaceAll("\\$.*", "")))
				javaClass.getFieldAccessesFromSelf().stream().filter(access -> access.getTargetOwner().getName().equals("java.lang.System")
					&& (access.getName().equals("out") || access.getName().equals("err"))).forEach(access -> counter.add(javaClass.getName()));
		return counter.metric();
	}
	
	private Metric gameRandomAndClock()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
		{
			if (!inWorld(javaClass.getName()))
				continue;
			javaClass.getMethodCallsFromSelf().stream().filter(call -> call.getTargetOwner().getName().equals(RND)
					|| (call.getTargetOwner().getName().equals("java.lang.System") && call.getName().equals("currentTimeMillis")))
					.forEach(call -> counter.add(javaClass.getName()));
		}
		return counter.metric();
	}
	
	private Metric mutableStatics() throws IOException
	{
		Set<String> immutable = immutableStatics();
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			for (JavaField field : javaClass.getFields())
			{
				// the doors of the clock and the dice hold the one replaceable pair of the world on purpose
				if (javaClass.getName().startsWith("com.l2jfree.gameserver.WorldServices"))
					continue;
				if (!isStatic(field) || field.getModifiers().contains(JavaModifier.SYNTHETIC) || field.getName().startsWith("$"))
					continue;
				if (immutable.contains(javaClass.getName() + "#" + field.getName()))
					continue;
				boolean isFinal = field.getModifiers().contains(JavaModifier.FINAL);
				if (!isFinal || isMutableType(field.getRawType()))
					counter.add(javaClass.getName());
			}
		return counter.metric();
	}
	
	private static boolean isMutableType(JavaClass type)
	{
		return type.isArray() || type.isAssignableTo(Collection.class) || type.isAssignableTo(Map.class)
				|| type.getName().startsWith("java.util.concurrent.atomic.Atomic") || type.getName().equals("java.lang.StringBuilder");
	}
	
	private Set<String> immutableStatics() throws IOException
	{
		if (!Files.isRegularFile(_immutableStatics))
			return Set.of();
		Set<String> result = new java.util.HashSet<>();
		for (String line : Files.readAllLines(_immutableStatics, StandardCharsets.UTF_8))
		{
			String entry = line.strip();
			if (entry.isEmpty() || entry.startsWith("#"))
				continue;
			result.add(entry.split("\\s+")[0]);
		}
		return result;
	}
	
	private Metric classLineBudget() throws IOException
	{
		Counter counter = new Counter();
		// the lines of the class: an import is the price of a collaborator, not the size of the class
		for (SourceFile source : sources())
		{
			int lines = (int)source.lines().stream().filter(line -> !line.startsWith("import ")).count();
			if (lines > 1500)
				counter.add(source.className(), lines);
		}
		return counter.metric();
	}
	
	private Metric npcInstanceClasses()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			if (javaClass.getPackageName().equals("com.l2jfree.gameserver.gameobjects.instance") && javaClass.getSimpleName().endsWith("Instance"))
				counter.addOnce(javaClass.getName());
		return counter.metric();
	}
	
	private Metric serverPacketsWithoutGolden()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
		{
			if (!javaClass.getPackageName().startsWith("com.l2jfree.gameserver.network.packets.server")
					|| javaClass.isInterface() || javaClass.getModifiers().contains(JavaModifier.ABSTRACT)
					|| !javaClass.getAllRawSuperclasses().stream().anyMatch(type -> type.getSimpleName().equals("L2ServerPacket")))
				continue;
			if (!javaClass.getName().contains("$") && GOLDEN_SERVER.stream().noneMatch(root -> Files.isDirectory(root.resolve(javaClass.getSimpleName()))))
				counter.addOnce(javaClass.getName());
		}
		return counter.metric();
	}
	
	private Metric clientPacketsWithLogic()
	{
		Counter counter = new Counter();
		for (JavaClass javaClass : mainClasses())
			if (javaClass.getAllRawSuperclasses().stream().anyMatch(type -> type.getSimpleName().equals("L2ClientPacket"))
					&& javaClass.getMethods().stream().anyMatch(method -> method.getName().equals("runImpl")))
				counter.addOnce(javaClass.getName());
		return counter.metric();
	}
	
	// ---- sources --------------------------------------------------------------------------------------------------
	
	private Metric pythonFiles() throws IOException
	{
		Counter counter = new Counter();
		for (Path file : python())
			counter.addOnce(SCRIPTS.relativize(file).toString().replace('\\', '/'));
		return counter.metric();
	}
	
	private Metric pythonForbiddenImports() throws IOException
	{
		Pattern forbidden = Pattern.compile("^\\s*(?:from|import)\\s+(com\\.l2jfree\\.[\\w.]*)");
		Counter counter = new Counter();
		for (Path file : python())
			for (String line : Files.readAllLines(file, StandardCharsets.ISO_8859_1))
			{
				var matcher = forbidden.matcher(line);
				if (matcher.find() && !matcher.group(1).startsWith("com.l2jfree.gameserver.scripting.api"))
					counter.add(SCRIPTS.relativize(file).toString().replace('\\', '/'));
			}
		return counter.metric();
	}
	
	private Metric sourceMatches(Pattern pattern) throws IOException
	{
		Counter counter = new Counter();
		for (SourceFile source : sources())
			for (String line : source.lines())
				if (pattern.matcher(line).find())
					counter.add(source.className());
		return counter.metric();
	}
	
	/** A line comment that is a statement or a block brace: code that was commented out instead of deleted. */
	private Metric commentedCode() throws IOException
	{
		Pattern code = Pattern.compile("^\\s*//\\s*(?:(?:if|for|while|switch|try|return|throw|else|catch)\\b.*|[\\w.<>\\[\\]]+\\s*(?:=|\\().*[;{}]|[{}]+)\\s*$");
		Counter counter = new Counter();
		for (SourceFile source : sources())
			for (String line : source.lines())
				if (code.matcher(line).find())
					counter.add(source.className());
		return counter.metric();
	}
	
	private Metric packagesWithoutInfo() throws IOException
	{
		Counter counter = new Counter();
		for (Path root : SOURCE_ROOTS)
			try (Stream<Path> directories = Files.walk(root))
			{
				for (Path directory : (Iterable<Path>)directories.filter(Files::isDirectory)::iterator)
				{
					boolean hasJava;
					try (Stream<Path> children = Files.list(directory))
					{
						hasJava = children.anyMatch(child -> child.toString().endsWith(".java") && !child.getFileName().toString().equals("package-info.java"));
					}
					if (hasJava && !Files.exists(directory.resolve("package-info.java")))
						counter.addOnce(root.relativize(directory).toString().replace('/', '.'));
				}
			}
		return counter.metric();
	}
	
	// ---- helpers --------------------------------------------------------------------------------------------------
	
	private List<JavaClass> mainClasses()
	{
		List<JavaClass> result = new ArrayList<>();
		for (JavaClass javaClass : _classes)
			if (!javaClass.getName().startsWith("com.l2jfree.platform") && !javaClass.getName().startsWith("com.l2jfree.smoke"))
				result.add(javaClass);
		return result;
	}
	
	private static boolean isStatic(JavaField field)
	{
		return field.getModifiers().contains(JavaModifier.STATIC);
	}
	
	private static String topLevel(JavaClass javaClass)
	{
		return javaClass.getName().replaceAll("\\$.*", "");
	}
	
	/** The packages of the world: everything of the game module except the network, the persistence, the thread helpers and the doors of the clock and the dice. */
	static boolean inWorld(String className)
	{
		// the one place where the world meets the system clock and the dice, so that a test can replace both
		return className.startsWith("com.l2jfree.gameserver.") && !className.startsWith("com.l2jfree.gameserver.WorldServices") && !className.contains(".network.")
				&& !className.contains(".persistence") && !className.contains(".threadmanager.");
	}
	
	private List<Path> python() throws IOException
	{
		try (Stream<Path> files = Files.walk(SCRIPTS))
		{
			// l2api.py is not a script: it is the one place where a script's imports of the server are written
			return files.filter(file -> file.toString().endsWith(".py") && !file.endsWith("l2api.py")).sorted().toList();
		}
	}
	
	private List<SourceFile> sources() throws IOException
	{
		List<SourceFile> result = new ArrayList<>();
		for (Path root : SOURCE_ROOTS)
			try (Stream<Path> files = Files.walk(root))
			{
				for (Path file : (Iterable<Path>)files.filter(f -> f.toString().endsWith(".java"))::iterator)
				{
					String relative = root.relativize(file).toString().replace('/', '.');
					result.add(new SourceFile(relative.substring(0, relative.length() - ".java".length()),
							Files.readAllLines(file, StandardCharsets.ISO_8859_1)));
				}
			}
		return result;
	}
	
	/** A source file with the name of its top-level class. */
	private record SourceFile(String className, List<String> lines)
	{
		/** The lines without the text of comments, so that a word in a comment is not counted as code. */
		List<String> codeLines()
		{
			List<String> code = new ArrayList<>();
			boolean inBlock = false;
			for (String line : lines)
			{
				String rest = line;
				StringBuilder kept = new StringBuilder();
				while (!rest.isEmpty())
				{
					if (inBlock)
					{
						int end = rest.indexOf("*/");
						if (end < 0)
							break;
						rest = rest.substring(end + 2);
						inBlock = false;
					}
					else
					{
						int block = rest.indexOf("/*");
						int lineComment = rest.indexOf("//");
						if (lineComment >= 0 && (block < 0 || lineComment < block))
						{
							kept.append(rest, 0, lineComment);
							break;
						}
						if (block < 0)
						{
							kept.append(rest);
							break;
						}
						kept.append(rest, 0, block);
						rest = rest.substring(block + 2);
						inBlock = true;
					}
				}
				code.add(kept.toString());
			}
			return code;
		}
	}
	
	/** Adds per class, with the nested classes counted for their top-level class. */
	private static final class Counter
	{
		private final Map<String, Long> _values = new TreeMap<>();
		
		void add(String className)
		{
			add(className, 1);
		}
		
		void add(String className, long amount)
		{
			_values.merge(className.replaceAll("\\$.*", ""), amount, Long::sum);
		}
		
		void addOnce(String className)
		{
			_values.put(className.replaceAll("\\$.*", ""), 1L);
		}
		
		Metric metric()
		{
			return new Metric(_values.values().stream().mapToLong(Long::longValue).sum(), new TreeMap<>(_values));
		}
	}
}
