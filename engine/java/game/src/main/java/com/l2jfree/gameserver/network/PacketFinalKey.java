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
package com.l2jfree.gameserver.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The old key {@code PacketFinal} of {@code server.properties}. The server speaks the Gracia Final protocol 83 and
 * nothing else, so the key is no longer read: a file that still says {@code True} is accepted with a warning, and a
 * file that says {@code False} stops the start, because the old protocol is gone.
 */
public final class PacketFinalKey
{
	private static final Logger _log = LoggerFactory.getLogger(PacketFinalKey.class);
	
	/** What a stop says. */
	public static final String STOP = "only Gracia Final protocol 83 is supported; remove PacketFinal";
	
	private PacketFinalKey()
	{
	}
	
	/**
	 * @param value the value of the key in the file, null when the file does not have the key
	 * @throws IllegalStateException when the value asks for the old protocol
	 */
	public static void check(String value)
	{
		if (value == null)
			return;
		
		if (!Boolean.parseBoolean(value.trim()))
			throw new IllegalStateException(STOP);
		
		_log.warn("PacketFinal is no longer read: the Gracia Final protocol 83 is always on");
	}
}
