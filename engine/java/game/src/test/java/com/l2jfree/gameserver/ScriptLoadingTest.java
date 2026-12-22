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
package com.l2jfree.gameserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.scripting.L2ScriptEngineManager;
import com.l2jfree.gameserver.testing.WorldHarness;

/**
 * Every Python script that the list of the datapack names is loaded by the engine of the server, over the real services
 * of a world: what a script imports must exist, and what it does when it is loaded must work.
 */
@Tag("integration")
class ScriptLoadingTest
{
	@Test
	void everyListedPythonScriptLoads() throws Exception
	{
		final List<String> failures = new ArrayList<>();
		final int[] loaded = new int[1];
		WorldHarness.play(1, harness -> {
			GameServer.loadWorld();
			final File folder = L2ScriptEngineManager.scriptFolder();
			final File list = new File(folder.getParentFile(), "scripts.cfg");
			for (String line : Files.readAllLines(list.toPath(), StandardCharsets.UTF_8))
			{
				final String entry = line.split("#", 2)[0].trim();
				if (!entry.endsWith(".py"))
					continue;
				try
				{
					L2ScriptEngineManager.getInstance().executeScript(new File(folder, entry));
					loaded[0]++;
				}
				catch (Exception e)
				{
					failures.add(entry + ": " + String.valueOf(e.getMessage()).lines().limit(6).toList());
				}
			}
		});
		
		assertThat(failures).isEmpty();
		assertThat(loaded[0]).as("scripts loaded").isGreaterThan(400);
	}
}
