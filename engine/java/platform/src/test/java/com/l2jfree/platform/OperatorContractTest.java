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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * What an operator relies on from one release to the next: the names of the release files, the settings of the
 * compose stack, the arguments and exit codes of the smoke client, the geodata path and the lines the world logs about
 * it, and the key that turns it on. The operator's tools are written against these, so a change of any of them is a
 * change the operator must be told about. The tests read the repository files, so they run without a container.
 */
class OperatorContractTest
{
	private static final Path ROOT = Path.of("../../..");
	
	@Test
	void theReleaseWorkflowPublishesTheFilesOfTheOperator() throws IOException
	{
		// the workflow writes the names with quotes around the variable
		String release = read(".github/workflows/release.yml").replace("\"", "");
		
		for (String file : List.of("l2jfree-$VERSION-compose.tar.gz", "l2jfree-$VERSION-compose.tar.gz.sha256",
				"l2jfree-$VERSION-compose.tar.gz.sigstore.json", "l2jfree-$VERSION-smoke.jar",
				"l2jfree-$VERSION-smoke.jar.sha256"))
			assertThat(release).as("release file " + file).contains(file);
	}
	
	@Test
	void theComposeStackKeepsItsServiceItsPortsItsLimitsAndItsSettings() throws IOException
	{
		String compose = read("deploy/compose.yaml");
		
		assertThat(compose).contains("\n  server:\n");
		assertThat(compose).contains(":2106\"").contains(":7777\"");
		assertThat(compose).contains("mem_limit: 4g");
		assertThat(compose).contains("L2JFREE_HEALTH_PORT: \"8080\"").contains("healthcheck:");
		for (String setting : List.of("L2JFREE_IMAGE", "L2JFREE_BIND", "L2JFREE_EXTERNAL_HOST", "L2JFREE_JAVA_OPTS",
				"L2JFREE_FLIGHT_RECORDER", "L2JFREE_NETWORK_TRANSPORT"))
			assertThat(compose).as("setting " + setting).contains("${" + setting + ":-");
	}
	
	@Test
	void theComposeStackStaysUsableOnDockerDesktop() throws IOException
	{
		String compose = read("deploy/compose.yaml");
		
		assertThat(compose).doesNotContain("network_mode");
		assertThat(compose.lines().filter(line -> !line.strip().startsWith("#")).filter(line -> line.contains("./config:")))
				.as("a host path binding in the stack itself").isEmpty();
		assertThat(read(".gitattributes")).contains("*.sh eol=lf");
	}
	
	@Test
	void theSmokeClientKeepsItsArgumentsAndItsExitCodes() throws IOException
	{
		String smoke = read("engine/java/smoke/src/main/java/com/l2jfree/smoke/SmokeClient.java");
		
		for (String argument : List.of("--host", "--login-port", "--world-port", "--protocol-revision", "--timeout-seconds",
				"--account", "--password", "--existing-characters", "--sessions", "--parallel"))
			assertThat(smoke).as("argument " + argument).contains("case \"" + argument + "\":");
		assertThat(smoke).contains("System.exit(2)").contains("System.exit(result.passed() ? 0 : 1)")
				.contains("System.exit(runMany(config, System.out) ? 0 : 1)");
	}
	
	@Test
	void theWorldLogsTheGeodataLinesTheOperatorLooksFor() throws IOException
	{
		String engine = read("engine/java/game/src/main/java/com/l2jfree/gameserver/geodata/GeoEngine.java");
		
		assertThat(engine).contains("\"Geo Engine: - Max Layers: \"").contains("\"Failed to Load GeoFile: \"")
				.contains("\"Broken geofile (case");
		assertThat(engine).as("the directory under the datapack root").contains("\"data/geodata/\"")
				.contains("\"data/geodata/geo_index.txt\"");
	}
	
	@Test
	void theGeodataKeyIsInTheDefaultsAndTheImageReadsTheDatapackFromItsTree() throws IOException
	{
		assertThat(read("engine/java/game/config/geodata.properties").lines().map(String::strip))
				.anyMatch(line -> line.matches("GeoData\\s*=\\s*\\d+"));
		assertThat(read("deploy/image/Dockerfile")).contains("DatapackRoot = /opt/l2jfree");
	}
	
	private static String read(String path) throws IOException
	{
		Path file = ROOT.resolve(path);
		assertThat(file).as(path).isRegularFile();
		return Files.readString(file, StandardCharsets.UTF_8);
	}
}
