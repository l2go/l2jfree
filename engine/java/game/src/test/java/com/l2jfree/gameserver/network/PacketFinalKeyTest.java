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

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PacketFinalKeyTest
{
	@Test
	@DisplayName("a file without the key is accepted")
	void withoutTheKey()
	{
		assertThatCode(() -> PacketFinalKey.check(null)).doesNotThrowAnyException();
	}
	
	@Test
	@DisplayName("a file that says True is accepted, in any spelling")
	void trueIsAccepted()
	{
		assertThatCode(() -> PacketFinalKey.check("True")).doesNotThrowAnyException();
		assertThatCode(() -> PacketFinalKey.check(" true ")).doesNotThrowAnyException();
	}
	
	@Test
	@DisplayName("a file that says False stops the start and names the reason")
	void falseStops()
	{
		assertThatThrownBy(() -> PacketFinalKey.check("False")).isInstanceOf(IllegalStateException.class)
				.hasMessage("only Gracia Final protocol 83 is supported; remove PacketFinal");
	}
	
	@Test
	@DisplayName("a value that is not True stops the start as False does")
	void anythingElseStops()
	{
		assertThatThrownBy(() -> PacketFinalKey.check("0")).isInstanceOf(IllegalStateException.class);
	}
}
