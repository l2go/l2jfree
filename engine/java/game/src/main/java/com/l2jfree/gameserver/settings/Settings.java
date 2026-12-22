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
		AltSettings alt,
		BossSettings boss,
		CastleSettings castle,
		ClanHallSettings clanHall,
		ClansSettings clans,
		DatabaseSettings database,
		DateTimeSettings dateTime,
		DimensionalMerchantsSettings dimensionalMerchants,
		EnchantSettings enchant,
		FortSiegeSettings fortSiege,
		FunEnginesSettings funEngines,
		GeodataSettings geodata,
		GmSettings gm,
		IdFactorySettings idFactory,
		LastImperialTombSettings lastImperialTomb,
		OptionsSettings options,
		OtherSettings other,
		PvpSettings pvp,
		RatesSettings rates,
		ServerSettings server,
		SevenSignsSettings sevenSigns,
		SiegeSettings siege,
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
				AltSettings.from(empty),
				BossSettings.from(empty),
				CastleSettings.from(empty),
				ClanHallSettings.from(empty),
				ClansSettings.from(empty),
				DatabaseSettings.from(empty),
				DateTimeSettings.from(empty),
				DimensionalMerchantsSettings.from(empty),
				EnchantSettings.from(empty),
				FortSiegeSettings.from(empty),
				FunEnginesSettings.from(empty),
				GeodataSettings.from(empty),
				GmSettings.from(empty),
				IdFactorySettings.from(empty),
				LastImperialTombSettings.from(empty),
				OptionsSettings.from(empty),
				OtherSettings.from(empty),
				PvpSettings.from(empty),
				RatesSettings.from(empty),
				ServerSettings.from(empty),
				SevenSignsSettings.from(empty),
				SiegeSettings.from(empty),
				VitalitySettings.from(empty));
	}
	
	public Settings withAlt(AltSettings value)
	{
		return new Settings(value, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withBoss(BossSettings value)
	{
		return new Settings(alt, value, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withCastle(CastleSettings value)
	{
		return new Settings(alt, boss, value, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withClanHall(ClanHallSettings value)
	{
		return new Settings(alt, boss, castle, value, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withClans(ClansSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, value, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withDatabase(DatabaseSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, value, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withDateTime(DateTimeSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, value, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withDimensionalMerchants(DimensionalMerchantsSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, value, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withEnchant(EnchantSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, value, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withFortSiege(FortSiegeSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, value, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withFunEngines(FunEnginesSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, value, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withGeodata(GeodataSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, value, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withGm(GmSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, value, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withIdFactory(IdFactorySettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, value, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withLastImperialTomb(LastImperialTombSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, value, options, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withOptions(OptionsSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, value, other, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withOther(OtherSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, value, pvp, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withPvp(PvpSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, value, rates, server, sevenSigns, siege, vitality);
	}
	
	public Settings withRates(RatesSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, value, server, sevenSigns, siege, vitality);
	}
	
	public Settings withServer(ServerSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, value, sevenSigns, siege, vitality);
	}
	
	public Settings withSevenSigns(SevenSignsSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, value, siege, vitality);
	}
	
	public Settings withSiege(SiegeSettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, value, vitality);
	}
	
	public Settings withVitality(VitalitySettings value)
	{
		return new Settings(alt, boss, castle, clanHall, clans, database, dateTime, dimensionalMerchants, enchant, fortSiege, funEngines, geodata, gm, idFactory, lastImperialTomb, options, other, pvp, rates, server, sevenSigns, siege, value);
	}
}
