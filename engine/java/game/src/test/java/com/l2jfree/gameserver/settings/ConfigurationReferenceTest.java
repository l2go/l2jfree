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
package com.l2jfree.gameserver.settings;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@code docs/configuration.md} is generated here: the keys and the defaults come from the sources of the settings
 * records, the descriptions and the shipped values from the files in {@code config}. The measured page is written to
 * {@code target/references/configuration}; copy it over the page when the settings change.
 */
class ConfigurationReferenceTest
{
	private static final Path SOURCES = Path.of("src", "main", "java", "com", "l2jfree");
	private static final Path RECORDS = SOURCES.resolve(Path.of("gameserver", "settings"));
	private static final Path PAGE = Path.of("..", "..", "..", "docs", "configuration.md");
	private static final Path MEASURED = Path.of("target", "references", "configuration", "configuration.md");
	
	/** Which records read which file, as {@code SettingsFiles} loads them. */
	private static final Map<String, List<String>> FILES = new LinkedHashMap<>();
	static
	{
		FILES.put("server", List.of("ServerSettings", "DatabaseSettings"));
		FILES.put("options", List.of("OptionsSettings"));
		FILES.put("altsettings", List.of("AltSettings", "DimensionalMerchantsSettings"));
		FILES.put("other", List.of("OtherSettings"));
		FILES.put("rates", List.of("RatesSettings"));
		FILES.put("enchant", List.of("EnchantSettings"));
		FILES.put("pvp", List.of("PvpSettings"));
		FILES.put("vitality", List.of("VitalitySettings"));
		FILES.put("clans", List.of("ClansSettings"));
		FILES.put("clanhall", List.of("ClanHallSettings"));
		FILES.put("castle", List.of("CastleSettings"));
		FILES.put("siege", List.of("SiegeSettings"));
		FILES.put("fortsiege", List.of("FortSiegeSettings"));
		FILES.put("sevensigns", List.of("SevenSignsSettings"));
		FILES.put("boss", List.of("BossSettings", "LastImperialTombSettings"));
		FILES.put("fun_engines", List.of("FunEnginesSettings"));
		FILES.put("geodata", List.of("GeodataSettings"));
		FILES.put("GMAccess", List.of("GmSettings"));
		FILES.put("idfactory", List.of("IdFactorySettings"));
		FILES.put("datetime", List.of("DateTimeSettings"));
	}
	
	private static final Pattern READ = Pattern.compile(
			"\\b\\w*(?:properties|Settings)\\.getProperty\\(\\s*\"([^\"]+)\"(?:\\s*,\\s*\"((?:\\\\.|[^\"\\\\])*)\")?");
	private static final Pattern ENVIRONMENT = Pattern.compile(
			"Deployment\\.(?:value|secret)\\(\"(\\w+)\",\\s*\\w+\\.getProperty\\(\\s*\"([^\"]+)\"");
	private static final Pattern ENTRY = Pattern.compile("\\s*([\\w.\\-]+)\\s*[=:]\\s*(.*)");
	
	private record Key(@Nullable String fallback, @Nullable String environment)
	{
	}
	
	private record Shipped(String value, String about)
	{
	}
	
	@Test
	@DisplayName("every record that reads a key is listed with its file")
	void everyRecordIsListed() throws IOException
	{
		TreeSet<String> readers = new TreeSet<>();
		try (Stream<Path> sources = Files.list(RECORDS))
		{
			for (Path source : sources.toList())
				if (READ.matcher(Files.readString(source)).find())
					readers.add(source.getFileName().toString().replace(".java", ""));
		}
		
		assertThat(FILES.values().stream().flatMap(List::stream)).containsExactlyInAnyOrderElementsOf(readers);
	}
	
	@Test
	@DisplayName("docs/configuration.md is the page generated from the records")
	void thePageMatchesTheRecords() throws IOException
	{
		String page = page();
		Files.createDirectories(MEASURED.getParent());
		Files.writeString(MEASURED, page, StandardCharsets.UTF_8);
		
		assertThat(PAGE).as("copy " + MEASURED + " to " + PAGE).isRegularFile();
		assertThat(Files.readString(PAGE).replace("\r\n", "\n"))
				.as("copy " + MEASURED + " to docs/configuration.md").isEqualTo(page);
	}
	
	private static String page() throws IOException
	{
		StringBuilder page = new StringBuilder("""
				# Configuration of the world server
				
				This page is generated by `ConfigurationReferenceTest`; do not edit it by hand.
				
				The files are in `engine/java/game/config`. A key that is missing has the default of the code. The login
				server has its own `loginserver.properties`, which is not listed here.
				""");
		for (Map.Entry<String, List<String>> file : FILES.entrySet())
		{
			List<Path> sources = new ArrayList<>();
			for (String record : file.getValue())
				sources.add(RECORDS.resolve(record + ".java"));
			if (file.getKey().equals("server"))
				sources.add(SOURCES.resolve("SettingsFiles.java"));
			
			Map<String, Key> keys = keys(sources);
			Map<String, Shipped> shipped = shipped(Path.of("config", file.getKey() + ".properties"));
			
			page.append("\n## ").append(file.getKey()).append(".properties\n\n");
			page.append("| Key | Shipped | Default | About |\n|---|---|---|---|\n");
			TreeSet<String> missing = new TreeSet<>(keys.keySet());
			missing.removeAll(shipped.keySet());
			for (String name : shipped.keySet())
				if (keys.containsKey(name))
					row(page, name, shipped.get(name), Objects.requireNonNull(keys.get(name)));
			for (String name : missing)
				row(page, name, null, Objects.requireNonNull(keys.get(name)));
		}
		return page.toString();
	}
	
	private static void row(StringBuilder page, String name, @Nullable Shipped shipped, Key key)
	{
		String about = shipped == null ? "" : shipped.about();
		if (key.environment() != null)
			about = (about + " The environment variable `" + key.environment() + "` replaces it.").strip();
		page.append("| `").append(name).append("` | ").append(shipped == null ? "" : code(shipped.value()));
		page.append(" | ").append(code(key.fallback())).append(" | ").append(cell(about)).append(" |\n");
	}
	
	private static String code(@Nullable String value)
	{
		return value == null || value.isEmpty() ? "" : "`" + cell(value) + "`";
	}
	
	private static String cell(String text)
	{
		return text.replace("|", "\\|");
	}
	
	/** The keys in the order the code reads them; the first default wins. */
	private static Map<String, Key> keys(List<Path> sources) throws IOException
	{
		Map<String, Key> keys = new LinkedHashMap<>();
		for (Path source : sources)
		{
			String text = Files.readString(source);
			Map<String, String> environment = new LinkedHashMap<>();
			Matcher variable = ENVIRONMENT.matcher(text);
			while (variable.find())
				environment.put(variable.group(2), variable.group(1));
			Matcher read = READ.matcher(text);
			while (read.find())
			{
				String fallback = read.group(2) == null ? null : read.group(2).translateEscapes();
				keys.putIfAbsent(read.group(1), new Key(fallback, environment.get(read.group(1))));
			}
		}
		return keys;
	}
	
	/** The keys of a shipped file with the comment lines right above each of them. */
	private static Map<String, Shipped> shipped(Path file) throws IOException
	{
		Map<String, Shipped> shipped = new LinkedHashMap<>();
		List<String> comment = new ArrayList<>();
		boolean continued = false;
		for (String line : Files.readAllLines(file, StandardCharsets.ISO_8859_1))
		{
			boolean wasContinued = continued;
			continued = !line.startsWith("#") && line.endsWith("\\");
			if (wasContinued)
				continue;
			Matcher entry = ENTRY.matcher(line);
			if (line.strip().startsWith("#"))
			{
				String text = line.strip().replaceFirst("^#+", "").strip();
				// rulers and headings of sections are not descriptions
				if (!text.isEmpty() && !text.startsWith("=") && !text.startsWith("--") && !text.startsWith("**"))
					comment.add(text);
			}
			else if (entry.matches())
			{
				String value = continued ? "..." : entry.group(2).strip();
				shipped.putIfAbsent(entry.group(1), new Shipped(value, String.join(" ", comment)));
				comment.clear();
			}
			else
				comment.clear();
		}
		return shipped;
	}
}
