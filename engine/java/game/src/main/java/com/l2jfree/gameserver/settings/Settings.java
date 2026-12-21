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
import com.l2jfree.gameserver.WorldServices;

/**
 * What the operator configured. A value never changes: loading a file replaces the whole object, so a reader that keeps
 * it sees the values of one load.
 */
public record Settings(
		CastleSettings castle,
		ClanHallSettings clanHall,
		ClansSettings clans,
		EnchantSettings enchant,
		FortSiegeSettings fortSiege,
		FunEnginesSettings funEngines,
		PvpSettings pvp,
		RatesSettings rates,
		SevenSignsSettings sevenSigns,
		VitalitySettings vitality)
{
	/** The settings the world runs on now. */
	public static Settings current()
	{
		return WorldServices.settings();
	}
	
	/** The defaults of every key, as a start with empty files has them. */
	public static Settings defaults()
	{
		L2Properties empty = new L2Properties().setLog(false);
		return new Settings(
				CastleSettings.from(empty),
				ClanHallSettings.from(empty),
				ClansSettings.from(empty),
				EnchantSettings.from(empty),
				FortSiegeSettings.from(empty),
				FunEnginesSettings.from(empty),
				PvpSettings.from(empty),
				RatesSettings.from(empty),
				SevenSignsSettings.from(empty),
				VitalitySettings.from(empty));
	}
	
	public Settings withCastle(CastleSettings value)
	{
		return new Settings(value, clanHall, clans, enchant, fortSiege, funEngines, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withClanHall(ClanHallSettings value)
	{
		return new Settings(castle, value, clans, enchant, fortSiege, funEngines, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withClans(ClansSettings value)
	{
		return new Settings(castle, clanHall, value, enchant, fortSiege, funEngines, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withEnchant(EnchantSettings value)
	{
		return new Settings(castle, clanHall, clans, value, fortSiege, funEngines, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withFortSiege(FortSiegeSettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, value, funEngines, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withFunEngines(FunEnginesSettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, fortSiege, value, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withPvp(PvpSettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, fortSiege, funEngines, value, rates, sevenSigns, vitality);
	}
	
	public Settings withRates(RatesSettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, fortSiege, funEngines, pvp, value, sevenSigns, vitality);
	}
	
	public Settings withSevenSigns(SevenSignsSettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, fortSiege, funEngines, pvp, rates, value, vitality);
	}
	
	public Settings withVitality(VitalitySettings value)
	{
		return new Settings(castle, clanHall, clans, enchant, fortSiege, funEngines, pvp, rates, sevenSigns, value);
	}
}
