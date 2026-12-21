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
		DimensionalMerchantsSettings dimensionalMerchants,
		EnchantSettings enchant,
		FortSiegeSettings fortSiege,
		FunEnginesSettings funEngines,
		LastImperialTombSettings lastImperialTomb,
		OtherSettings other,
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
				DimensionalMerchantsSettings.from(empty),
				EnchantSettings.from(empty),
				FortSiegeSettings.from(empty),
				FunEnginesSettings.from(empty),
				LastImperialTombSettings.from(empty),
				OtherSettings.from(empty),
				PvpSettings.from(empty),
				RatesSettings.from(empty),
				SevenSignsSettings.from(empty),
				VitalitySettings.from(empty));
	}
	
	public Settings withCastle(CastleSettings value)
	{
		return new Settings(value, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withClanHall(ClanHallSettings value)
	{
		return new Settings(castle, value, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withClans(ClansSettings value)
	{
		return new Settings(castle, clanHall, value, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withDimensionalMerchants(DimensionalMerchantsSettings value)
	{
		return new Settings(castle, clanHall, clans, value, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withEnchant(EnchantSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, value, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withFortSiege(FortSiegeSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, value, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withFunEngines(FunEnginesSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, value, lastImperialTomb, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withLastImperialTomb(LastImperialTombSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, value, other, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withOther(OtherSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, value, pvp, rates, sevenSigns, vitality);
	}
	
	public Settings withPvp(PvpSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, value, rates, sevenSigns, vitality);
	}
	
	public Settings withRates(RatesSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, value, sevenSigns, vitality);
	}
	
	public Settings withSevenSigns(SevenSignsSettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, value, vitality);
	}
	
	public Settings withVitality(VitalitySettings value)
	{
		return new Settings(castle, clanHall, clans, dimensionalMerchants, enchant, fortSiege, funEngines, lastImperialTomb, other, pvp, rates, sevenSigns, value);
	}
}
