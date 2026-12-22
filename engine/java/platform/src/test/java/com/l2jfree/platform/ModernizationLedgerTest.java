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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.l2jfree.platform.LedgerFile.Metric;

/**
 * The ledger of the modernization: what is measured in the code today is what {@code ledger/ledger.json} says, so no
 * number goes up unnoticed and none goes down without the file being lowered. {@code ledger/origin.json} is the
 * measure of the code before the modernization and never changes; the pipeline checks that, and that the ledger of
 * every commit of the branch is at most the one before it (tools/ci/check-references.py).
 * <p>
 * A first record is explicit: with a {@code RECORD} marker in the directory the test writes what it measured to
 * {@code target/references/ledger/} and fails, so the pipeline keeps the files as an artifact for a commit that
 * accepts them.
 */
class ModernizationLedgerTest
{
	private static final Path DIRECTORY = Path.of("src/test/resources/ledger");
	
	private static final Path RECORDED = Path.of("target/references/ledger");
	
	@Test
	void theMeasuresAreTheOnesOfTheLedger() throws IOException
	{
		Map<String, Metric> measured = new LedgerMeasurer(DIRECTORY.resolve("immutable-statics.txt")).measure();
		assertThat(measured.values().stream().mapToLong(Metric::total).sum()).as("something was measured").isPositive();
		
		if (Files.exists(DIRECTORY.resolve("RECORD")))
		{
			Files.createDirectories(RECORDED);
			String text = LedgerFile.write(measured);
			Files.writeString(RECORDED.resolve("origin.json"), text, StandardCharsets.UTF_8);
			Files.writeString(RECORDED.resolve("ledger.json"), text, StandardCharsets.UTF_8);
			fail("recorded, commit it: " + RECORDED.toAbsolutePath());
		}
		
		Path file = DIRECTORY.resolve("ledger.json");
		assertThat(file).as("ledger.json (add a RECORD file to ledger/ to record it)").isRegularFile();
		Map<String, Metric> ledger = LedgerFile.read(file);
		
		List<String> grown = new ArrayList<>();
		List<String> lowered = new ArrayList<>();
		for (Map.Entry<String, Metric> entry : new TreeMap<>(measured).entrySet())
		{
			Metric now = entry.getValue();
			Metric recorded = ledger.get(entry.getKey());
			if (recorded == null)
			{
				grown.add(entry.getKey() + ": a metric that the ledger does not have");
				continue;
			}
			for (Map.Entry<String, Long> byClass : now.classes().entrySet())
			{
				long before = recorded.classes().getOrDefault(byClass.getKey(), 0L);
				if (byClass.getValue() > before)
					grown.add(entry.getKey() + ": " + byClass.getKey() + " " + before + " -> " + byClass.getValue());
				else if (byClass.getValue() < before)
					lowered.add(entry.getKey() + ": " + byClass.getKey() + " " + before + " -> " + byClass.getValue());
			}
			for (Map.Entry<String, Long> byClass : recorded.classes().entrySet())
				if (!now.classes().containsKey(byClass.getKey()))
					lowered.add(entry.getKey() + ": " + byClass.getKey() + " " + byClass.getValue() + " -> 0");
		}
		for (String name : ledger.keySet())
			if (!measured.containsKey(name))
				lowered.add(name + ": the metric is no longer measured");
		
		Files.createDirectories(RECORDED);
		Files.writeString(RECORDED.resolve("ledger.json"), LedgerFile.write(measured), StandardCharsets.UTF_8);
		
		assertThat(grown).as("numbers that went up (the measured ledger is in target/references/ledger/ledger.json)").isEmpty();
		assertThat(lowered).as("numbers that went down: lower the baseline with target/references/ledger/ledger.json "
				+ "and list every moved or renamed class in ledger/renames.tsv").isEmpty();
	}
	
	@Test
	void theLedgerNeverStartsHigherThanItsOrigin() throws IOException
	{
		Path origin = DIRECTORY.resolve("origin.json");
		Path ledger = DIRECTORY.resolve("ledger.json");
		if (!Files.exists(origin) || !Files.exists(ledger))
			return; // the first record writes both; the test above says so
		
		Map<String, Metric> originMetrics = LedgerFile.read(origin);
		Map<String, Metric> ledgerMetrics = LedgerFile.read(ledger);
		for (Map.Entry<String, Metric> entry : ledgerMetrics.entrySet())
		{
			Metric start = originMetrics.get(entry.getKey());
			assertThat(start).as("origin of " + entry.getKey()).isNotNull();
			// a door to a world service takes the place of a holder class, which the measures never counted: only the
			// pipeline, which reads the history, can tell such a door from a new one
			if (entry.getKey().equals("worldDoors"))
				continue;
			assertThat(entry.getValue().total()).as("total of " + entry.getKey()).isLessThanOrEqualTo(start.total());
		}
	}
}
