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
import java.util.Map;
import java.util.TreeMap;

/**
 * The file format of the ledger of the modernization: for every metric, its total and its value for each class.
 * <pre>
 * {
 *   "metrics": {
 *     "getInstanceCalls": { "total": 3, "classes": { "com.l2jfree.Foo": 2, "com.l2jfree.Bar": 1 } }
 *   }
 * }
 * </pre>
 * A class that is not listed has the value 0. The reader accepts what the writer writes and nothing more, so that a
 * file edited by hand fails here instead of being half read.
 */
final class LedgerFile
{
	/** One metric: the sum and the part of every class. */
	record Metric(long total, Map<String, Long> classes)
	{
	}
	
	private final String _text;
	
	private int _at;
	
	private LedgerFile(String text)
	{
		_text = text;
	}
	
	static String write(Map<String, Metric> metrics)
	{
		StringBuilder out = new StringBuilder("{\n  \"metrics\": {\n");
		boolean firstMetric = true;
		for (Map.Entry<String, Metric> metric : new TreeMap<>(metrics).entrySet())
		{
			if (!firstMetric)
				out.append(",\n");
			firstMetric = false;
			out.append("    \"").append(metric.getKey()).append("\": { \"total\": ").append(metric.getValue().total())
					.append(", \"classes\": {");
			boolean firstClass = true;
			for (Map.Entry<String, Long> entry : new TreeMap<>(metric.getValue().classes()).entrySet())
			{
				out.append(firstClass ? "\n" : ",\n");
				firstClass = false;
				out.append("      \"").append(entry.getKey()).append("\": ").append(entry.getValue());
			}
			out.append(firstClass ? "} }" : "\n    } }");
		}
		return out.append("\n  }\n}\n").toString();
	}
	
	static Map<String, Metric> read(Path file) throws IOException
	{
		return new LedgerFile(Files.readString(file, StandardCharsets.UTF_8)).metrics();
	}
	
	static Map<String, Metric> parse(String text)
	{
		return new LedgerFile(text).metrics();
	}
	
	private Map<String, Metric> metrics()
	{
		Map<String, Metric> metrics = new TreeMap<>();
		expect('{');
		expectString("metrics");
		expect(':');
		expect('{');
		if (!peek('}'))
		{
			do
			{
				String name = string();
				expect(':');
				metrics.put(name, metric());
			}
			while (take(','));
		}
		expect('}');
		expect('}');
		skip();
		if (_at != _text.length())
			throw new IllegalArgumentException("text after the end of the ledger at " + _at);
		return metrics;
	}
	
	private Metric metric()
	{
		expect('{');
		expectString("total");
		expect(':');
		long total = number();
		expect(',');
		expectString("classes");
		expect(':');
		expect('{');
		Map<String, Long> classes = new TreeMap<>();
		if (!peek('}'))
		{
			do
			{
				String name = string();
				expect(':');
				classes.put(name, number());
			}
			while (take(','));
		}
		expect('}');
		expect('}');
		return new Metric(total, classes);
	}
	
	private void skip()
	{
		while (_at < _text.length() && Character.isWhitespace(_text.charAt(_at)))
			_at++;
	}
	
	private boolean peek(char c)
	{
		skip();
		return _at < _text.length() && _text.charAt(_at) == c;
	}
	
	private boolean take(char c)
	{
		if (!peek(c))
			return false;
		_at++;
		return true;
	}
	
	private void expect(char c)
	{
		if (!take(c))
			throw new IllegalArgumentException("expected '" + c + "' at " + _at);
	}
	
	private void expectString(String expected)
	{
		String actual = string();
		if (!actual.equals(expected))
			throw new IllegalArgumentException("expected \"" + expected + "\" at " + _at + ", found \"" + actual + "\"");
	}
	
	private String string()
	{
		expect('"');
		int end = _text.indexOf('"', _at);
		if (end < 0)
			throw new IllegalArgumentException("unterminated string at " + _at);
		String value = _text.substring(_at, end);
		if (value.indexOf('\\') >= 0)
			throw new IllegalArgumentException("an escape in a name at " + _at + ": names hold no backslash");
		_at = end + 1;
		return value;
	}
	
	private long number()
	{
		skip();
		int start = _at;
		while (_at < _text.length() && Character.isDigit(_text.charAt(_at)))
			_at++;
		if (start == _at)
			throw new IllegalArgumentException("expected a number at " + _at);
		return Long.parseLong(_text.substring(start, _at));
	}
}
