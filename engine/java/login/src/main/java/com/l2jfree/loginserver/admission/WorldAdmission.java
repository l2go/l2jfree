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
package com.l2jfree.loginserver.admission;

/** The answer to an account that asks for a place in the world. */
public sealed interface WorldAdmission
{
	/** The account may enter. */
	record Admitted() implements WorldAdmission
	{
	}
	
	/** The world has no free place, and the account is not a game master. */
	record Full() implements WorldAdmission
	{
	}
	
	/** The world is down, or admits game masters only and the account is not one. */
	record UnderMaintenance() implements WorldAdmission
	{
	}
	
	/** The account is younger than the age limit of the world. */
	record TooYoung(int age, int required) implements WorldAdmission
	{
	}
}
