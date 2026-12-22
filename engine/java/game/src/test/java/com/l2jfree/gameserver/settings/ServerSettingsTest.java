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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class ServerSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ServerId", "1001");
		properties.setProperty("AcceptWarn", "1003");
		properties.setProperty("AcceptReject", "1004");
		properties.setProperty("AcceptSeconds", "1005");
		properties.setProperty("AcceptWarnLong", "1006");
		properties.setProperty("AcceptRejectLong", "1007");
		properties.setProperty("AcceptSecondsLong", "1008");
		properties.setProperty("GameserverPort", "1009");
		properties.setProperty("CharMaxNumber", "1014");
		properties.setProperty("MinProtocolRevision", "1017");
		properties.setProperty("MaxProtocolRevision", "1018");
		properties.setProperty("MaximumOnlineUsers", "1024");
		properties.setProperty("SafeRebootTime", "1026");
		ServerSettings settings = ServerSettings.from(properties);
		assertThat(settings.serverId()).isEqualTo(1001);
		assertThat(settings.acceptWarn()).isEqualTo(1003);
		assertThat(settings.acceptReject()).isEqualTo(1004);
		assertThat(settings.acceptSeconds()).isEqualTo(1005);
		assertThat(settings.acceptWarnLong()).isEqualTo(1006);
		assertThat(settings.acceptRejectLong()).isEqualTo(1007);
		assertThat(settings.acceptSecondsLong()).isEqualTo(1008);
		assertThat(settings.gameserverPort()).isEqualTo(1009);
		assertThat(settings.charMaxNumber()).isEqualTo(1014);
		assertThat(settings.minProtocolRevision()).isEqualTo(1017);
		assertThat(settings.maxProtocolRevision()).isEqualTo(1018);
		assertThat(settings.maximumOnlineUsers()).isEqualTo(1024);
		assertThat(settings.safeRebootTime()).isEqualTo(1026);
	}

	@Test
	@DisplayName("PacketHandlerDebug is read, and only PacketHandlerDebug")
	void readsPacketHandlerDebug()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("PacketHandlerDebug", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.packetHandlerDebug()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeReboot is read, and only SafeReboot")
	void readsSafeReboot()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeReboot", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeReboot()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisableEnchant is read, and only SafeRebootDisableEnchant")
	void readsSafeRebootDisableEnchant()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisableEnchant", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisableEnchant()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisableTeleport is read, and only SafeRebootDisableTeleport")
	void readsSafeRebootDisableTeleport()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisableTeleport", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisableTeleport()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisableCreateItem is read, and only SafeRebootDisableCreateItem")
	void readsSafeRebootDisableCreateItem()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisableCreateItem", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisableCreateItem()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisableTransaction is read, and only SafeRebootDisableTransaction")
	void readsSafeRebootDisableTransaction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisableTransaction", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisableTransaction()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisablePcIteraction is read, and only SafeRebootDisablePcIteraction")
	void readsSafeRebootDisablePcIteraction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisablePcIteraction", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisablePcIteraction()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("SafeRebootDisableNpcIteraction is read, and only SafeRebootDisableNpcIteraction")
	void readsSafeRebootDisableNpcIteraction()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("SafeRebootDisableNpcIteraction", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.safeRebootDisableNpcIteraction()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("StrictFinal is read, and only StrictFinal")
	void readsStrictFinal()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("StrictFinal", "True");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.strictFinal()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("ConnectionFiltering is read, and only ConnectionFiltering")
	void readsConnectionFiltering()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ConnectionFiltering", "False");
		ServerSettings expected = ServerSettings.from(new L2Properties().setLog(false));
		ServerSettings actual = ServerSettings.from(properties);
		assertThat(actual.connectionFiltering()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}
}
