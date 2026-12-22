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

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Locale;

/** The subnets of {@code subnets.properties}, as the login server reads them: entries joined with a semicolon. */
public record SubnetSettings(String networks)
{
	public static SubnetSettings none()
	{
		return new SubnetSettings("");
	}
	
	/** Reads the {@code Subnet=...} lines; {@code internal} and {@code external} stand for the host names of the world. */
	public static SubnetSettings read(BufferedReader reader, String internalHostname, String externalHostname)
			throws IOException
	{
		StringBuilder networks = new StringBuilder();
		for (String line; (line = reader.readLine()) != null;)
		{
			line = line.trim().toLowerCase(Locale.ROOT).replace(" ", "");
			if (line.startsWith("subnet"))
			{
				if (!networks.isEmpty() && networks.charAt(networks.length() - 1) != ';')
					networks.append(';');
				networks.append(line.split("=")[1]);
			}
		}
		return new SubnetSettings(networks.toString().replace("internal", internalHostname)
				.replace("external", externalHostname));
	}
}
