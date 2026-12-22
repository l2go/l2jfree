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
package com.l2jfree.gameserver;

import com.l2jfree.contract.WorldPort;
import com.l2jfree.contract.WorldStatus;

/** The port of a world for callers on other threads: every call works for that world. */
record BoundWorldPort(WorldServices services, WorldPort port) implements WorldPort
{
	@Override
	public WorldStatus status()
	{
		return services.call(port::status);
	}
	
	@Override
	public String addressFor(String clientIp)
	{
		return services.call(() -> port.addressFor(clientIp));
	}
	
	@Override
	public void kick(String account)
	{
		services.run(() -> port.kick(account));
	}
	
	@Override
	public void expect(String clientIp)
	{
		services.run(() -> port.expect(clientIp));
	}
}
