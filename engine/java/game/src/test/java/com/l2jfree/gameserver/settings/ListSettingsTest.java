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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class ListSettingsTest
{
	@Test
	@DisplayName("subnet lines are joined, and internal and external stand for the host names of the world")
	void subnets() throws IOException
	{
		String file = "# a comment\nSubnet = internal, 10.0.0.0/8\nother=1\nSubnet = External, 0.0.0.0/0;\nSubnet=a,b\n";
		
		SubnetSettings subnets = SubnetSettings.read(new BufferedReader(new StringReader(file)), "lan.example",
				"wan.example");
		
		assertThat(subnets.networks()).isEqualTo("lan.example,10.0.0.0/8;wan.example,0.0.0.0/0;a,b");
	}
	
	@Test
	@DisplayName("a command level that is not a number is the level of a GM")
	void commandPrivileges()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("admin_kick", " 3 ");
		properties.setProperty("admin_ban", "many");
		
		assertThat(CommandPrivilegeSettings.from(properties, 7).levels()).containsEntry("admin_kick", 3)
				.containsEntry("admin_ban", 7).hasSize(2);
	}
}
