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
package com.l2jfree.gameserver.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.settings.Settings;
import java.io.File;
import java.nio.file.Files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


class DatapackFilesTest
{
	@Test
	@DisplayName("a missing datapack directory is an empty list, not null")
	void missingDirectoryIsEmpty() throws Exception
	{
		File previousRoot = Settings.current().server().datapackRoot();
		File root = Files.createTempDirectory("l2jfree-datapack").toFile();
		publishRoot(root);
		try
		{
			assertThat(Util.getDatapackFiles("mapregion", ".xml")).isNotNull().isEmpty();
		}
		finally
		{
			publishRoot(previousRoot);
		}
	}
	
	private static void publishRoot(File root)
	{
		WorldServices.publish(settings -> settings.withServer(settings.server().withDatapackRoot(root)));
	}
}
