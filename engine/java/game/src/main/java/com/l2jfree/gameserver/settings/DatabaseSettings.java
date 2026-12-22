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

import com.l2jfree.config.L2Properties;
import com.l2jfree.config.Deployment;

/** The settings of {@code server.properties}. A missing key has the default of {@link #from}. */
public record DatabaseSettings(
		String driver,
		String url,
		String login,
		String password,
		String catalogDirectory,
		int maximumDbConnections,
		int minimumDbIdleConnections)
{
	public static DatabaseSettings from(L2Properties properties)
	{
		return new DatabaseSettings(
				properties.getProperty("Driver", "org.postgresql.Driver"),
				Deployment.value("DB_URL", properties.getProperty("URL", "jdbc:postgresql://localhost/l2jfree")),
				Deployment.value("WORLD_DB_USER", properties.getProperty("Login", "l2jfree_world")),
				Deployment.secret("WORLD_DB_PASSWORD", properties.getProperty("Password", "")),
				properties.getProperty("CatalogDirectory", "catalog"),
				Integer.parseInt(properties.getProperty("MaximumDbConnections", "10")),
				Integer.parseInt(properties.getProperty("MinimumDbIdleConnections", "10")));
	}

	/** Without the password, so that the record can be logged. */
	@Override
	public String toString()
	{
		return "DatabaseSettings[driver=" + driver + ", url=" + url + ", login=" + login + "]";
	}
}
