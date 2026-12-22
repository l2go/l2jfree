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
import java.io.File;
import java.util.regex.Pattern;

/** The settings of {@code server.properties}. A missing key has the default of {@link #from}. */
public record ServerSettings(
		int serverId,
		long ipUpdateTime,
		int acceptWarn,
		int acceptReject,
		int acceptSeconds,
		int acceptWarnLong,
		int acceptRejectLong,
		int acceptSecondsLong,
		int gameserverPort,
		Pattern cnameTemplate,
		Pattern petNameTemplate,
		Pattern clanAllyNameTemplate,
		Pattern titleTemplate,
		int charMaxNumber,
		String gameserverHostname,
		File datapackRoot,
		int minProtocolRevision,
		int maxProtocolRevision,
		String internalHostname,
		String internalNetworks,
		String externalHostname,
		String optionalNetworks,
		boolean packetHandlerDebug,
		int maximumOnlineUsers,
		boolean safeReboot,
		int safeRebootTime,
		boolean safeRebootDisableEnchant,
		boolean safeRebootDisableTeleport,
		boolean safeRebootDisableCreateItem,
		boolean safeRebootDisableTransaction,
		boolean safeRebootDisablePcIteraction,
		boolean safeRebootDisableNpcIteraction,
		boolean strictFinal,
		boolean connectionFiltering)
{
	public static ServerSettings from(L2Properties properties)
	{
		return new ServerSettings(
				Integer.parseInt(properties.getProperty("ServerId", "1")),
				Long.parseLong(properties.getProperty("IpUpdateTime", "0")) * 60 * 1000,
				Integer.parseInt(properties.getProperty("AcceptWarn", "10")),
				Integer.parseInt(properties.getProperty("AcceptReject", "20")),
				Integer.parseInt(properties.getProperty("AcceptSeconds", "10")),
				Integer.parseInt(properties.getProperty("AcceptWarnLong", "30")),
				Integer.parseInt(properties.getProperty("AcceptRejectLong", "60")),
				Integer.parseInt(properties.getProperty("AcceptSecondsLong", "60")),
				Integer.parseInt(properties.getProperty("GameserverPort", "7777")),
				NamePattern.of(properties.getProperty("CnameTemplate", "[A-Za-z0-9\\-]{2,16}"), "[A-Za-z0-9\\-]{2,16}"),
				NamePattern.of(properties.getProperty("PetNameTemplate", "[A-Za-z0-9\\-]{2,16}"), "[A-Za-z0-9\\-]{2,16}"),
				NamePattern.of(properties.getProperty("ClanAllyNameTemplate", "[A-Za-z0-9 \\-]{3,16}"), "[A-Za-z0-9 \\-]{3,16}"),
				NamePattern.of(properties.getProperty("TitleTemplate", "[A-Za-z0-9 \\\\[\\\\]\\(\\)\\<\\>\\|\\!]{3,16}"), "[A-Za-z0-9 \\\\[\\\\]\\(\\)\\<\\>\\|\\!]{3,16}"),
				Integer.parseInt(properties.getProperty("CharMaxNumber", "0")),
				Deployment.value("BIND", properties.getProperty("GameserverHostname")),
				CanonicalFile.of(properties.getProperty("DatapackRoot", ".")),
				Integer.parseInt(properties.getProperty("MinProtocolRevision", "694")),
				Integer.parseInt(properties.getProperty("MaxProtocolRevision", "709")),
				properties.getProperty("InternalHostname", "127.0.0.1"),
				properties.getProperty("InternalNetworks", ""),
				Deployment.value("EXTERNAL_HOST", properties.getProperty("ExternalHostname", "127.0.0.1")),
				properties.getProperty("OptionalNetworks", ""),
				Boolean.parseBoolean(properties.getProperty("PacketHandlerDebug", "false")),
				Integer.parseInt(properties.getProperty("MaximumOnlineUsers", "100")),
				Boolean.parseBoolean(properties.getProperty("SafeReboot", "False")),
				Integer.parseInt(properties.getProperty("SafeRebootTime", "10")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisableEnchant", "False")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisableTeleport", "False")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisableCreateItem", "False")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisableTransaction", "False")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisablePcIteraction", "False")),
				Boolean.parseBoolean(properties.getProperty("SafeRebootDisableNpcIteraction", "False")),
				Boolean.parseBoolean(properties.getProperty("StrictFinal", "False")),
				Boolean.parseBoolean(properties.getProperty("ConnectionFiltering", "True")));
	}

	public ServerSettings withDatapackRoot(File value)
	{
		return new ServerSettings(serverId, ipUpdateTime, acceptWarn, acceptReject, acceptSeconds, acceptWarnLong, acceptRejectLong, acceptSecondsLong, gameserverPort, cnameTemplate, petNameTemplate, clanAllyNameTemplate, titleTemplate, charMaxNumber, gameserverHostname, value, minProtocolRevision, maxProtocolRevision, internalHostname, internalNetworks, externalHostname, optionalNetworks, packetHandlerDebug, maximumOnlineUsers, safeReboot, safeRebootTime, safeRebootDisableEnchant, safeRebootDisableTeleport, safeRebootDisableCreateItem, safeRebootDisableTransaction, safeRebootDisablePcIteraction, safeRebootDisableNpcIteraction, strictFinal, connectionFiltering);
	}

	public ServerSettings withMaximumOnlineUsers(int value)
	{
		return new ServerSettings(serverId, ipUpdateTime, acceptWarn, acceptReject, acceptSeconds, acceptWarnLong, acceptRejectLong, acceptSecondsLong, gameserverPort, cnameTemplate, petNameTemplate, clanAllyNameTemplate, titleTemplate, charMaxNumber, gameserverHostname, datapackRoot, minProtocolRevision, maxProtocolRevision, internalHostname, internalNetworks, externalHostname, optionalNetworks, packetHandlerDebug, value, safeReboot, safeRebootTime, safeRebootDisableEnchant, safeRebootDisableTeleport, safeRebootDisableCreateItem, safeRebootDisableTransaction, safeRebootDisablePcIteraction, safeRebootDisableNpcIteraction, strictFinal, connectionFiltering);
	}
}
