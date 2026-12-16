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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.l2jfree.platform.LedgerFile.Metric;

class LedgerFileTest
{
	@Test
	void whatIsWrittenIsReadBack()
	{
		Map<String, Metric> metrics = new TreeMap<>();
		metrics.put("empty", new Metric(0, Map.of()));
		metrics.put("two", new Metric(3, new TreeMap<>(Map.of("com.l2jfree.A", 2L, "com.l2jfree.B", 1L))));
		
		assertThat(LedgerFile.parse(LedgerFile.write(metrics))).isEqualTo(metrics);
	}
	
	@Test
	void theOutputIsSortedSoThatTwoWritesOfTheSameNumbersAreTheSameBytes()
	{
		Map<String, Metric> metrics = new TreeMap<>();
		metrics.put("b", new Metric(1, Map.of("Z", 1L)));
		metrics.put("a", new Metric(2, new TreeMap<>(Map.of("Y", 1L, "X", 1L))));
		
		String text = LedgerFile.write(metrics);
		
		assertThat(text.indexOf("\"a\"")).isLessThan(text.indexOf("\"b\""));
		assertThat(text.indexOf("\"X\"")).isLessThan(text.indexOf("\"Y\""));
	}
	
	@Test
	void textAfterTheEndIsRefused()
	{
		String text = LedgerFile.write(Map.of()) + "{}";
		
		assertThatThrownBy(() -> LedgerFile.parse(text)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("after the end");
	}
	
	@Test
	void aMissingTotalIsRefused()
	{
		assertThatThrownBy(() -> LedgerFile.parse("{\"metrics\": {\"a\": {\"classes\": {}}}}"))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("total");
	}
}
