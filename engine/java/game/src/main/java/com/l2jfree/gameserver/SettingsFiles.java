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

import static com.l2jfree.L2AutoInitialization.EXTENDED_LOG_LEVEL;
import static com.l2jfree.L2AutoInitialization.registerConfig;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.regex.Pattern;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.L2AutoInitialization.ConfigFileLoader;
import com.l2jfree.L2AutoInitialization.ConfigLoader;
import com.l2jfree.L2AutoInitialization.ConfigPropertiesLoader;
import com.l2jfree.L2AutoInitialization;
import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.network.PacketFinalKey;
import com.l2jfree.gameserver.settings.AltSettings;
import com.l2jfree.gameserver.settings.BossSettings;
import com.l2jfree.gameserver.settings.CastleSettings;
import com.l2jfree.gameserver.settings.ClanHallSettings;
import com.l2jfree.gameserver.settings.ClansSettings;
import com.l2jfree.gameserver.settings.CommandPrivilegeSettings;
import com.l2jfree.gameserver.settings.DatabaseSettings;
import com.l2jfree.gameserver.settings.DateTimeSettings;
import com.l2jfree.gameserver.settings.DimensionalMerchantsSettings;
import com.l2jfree.gameserver.settings.EnchantSettings;
import com.l2jfree.gameserver.settings.FortSiegeSettings;
import com.l2jfree.gameserver.settings.FunEnginesSettings;
import com.l2jfree.gameserver.settings.GeodataSettings;
import com.l2jfree.gameserver.settings.GmSettings;
import com.l2jfree.gameserver.settings.IdFactorySettings;
import com.l2jfree.gameserver.settings.LastImperialTombSettings;
import com.l2jfree.gameserver.settings.OptionsSettings;
import com.l2jfree.gameserver.settings.OtherSettings;
import com.l2jfree.gameserver.settings.PvpSettings;
import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.settings.SayFilterSettings;
import com.l2jfree.gameserver.settings.ServerSettings;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.settings.SevenSignsSettings;
import com.l2jfree.gameserver.settings.SiegeSettings;
import com.l2jfree.gameserver.settings.SubnetSettings;
import com.l2jfree.gameserver.settings.VitalitySettings;
import com.l2jfree.gameserver.util.Util;

/** Reads the settings files of the world and publishes what they say into {@code Settings}. */
public final class SettingsFiles
{
	private static final Logger _log = LoggerFactory.getLogger(SettingsFiles.class);
	
	static
	{
		System.setProperty("python.home", ".");
		
		registerConfig(new AltConfig());
		registerConfig(new BossConfig());
		registerConfig(new CastleConfig());
		registerConfig(new ClanHallConfig());
		registerConfig(new ClansConfig());
		registerConfig(new FunEnginesConfig());
		registerConfig(new CommandPrivilegesConfig());
		registerConfig(new EnchantConfig());
		registerConfig(new FortSiegeConfig());
		registerConfig(new GMAccessConfig());
		registerConfig(new GeoConfig());
		registerConfig(new OptionsConfig());
		registerConfig(new OtherConfig());
		registerConfig(new PvPConfig());
		registerConfig(new RatesConfig());
		registerConfig(new SayFilterConfig());
		registerConfig(new SevenSignsConfig());
		registerConfig(new SiegeConfig());
		registerConfig(new VitalityConfig());
	}
	
	private static final String CONFIGURATION_FILE = "./config/server.properties";
	
	public static void loadConfiguration()
	{
		_log.info("loading " + CONFIGURATION_FILE);
		try
		{
			L2Properties serverSettings = new L2Properties(CONFIGURATION_FILE);
			WorldServices.publish(settings -> settings.withServer(ServerSettings.from(serverSettings))
					.withDatabase(DatabaseSettings.from(serverSettings)));
			if (Settings.current().server().minProtocolRevision() > Settings.current().server().maxProtocolRevision())
				throw new Error("MinProtocolRevision is bigger than MaxProtocolRevision in server configuration file.");
			PacketFinalKey.check(serverSettings.containsKey("PacketFinal") ? serverSettings.getProperty("PacketFinal") : null);
			EXTENDED_LOG_LEVEL = Level.parse(serverSettings.getProperty("ExtendedLogLevel", "OFF"));
		}
		catch (Exception e)
		{
			_log.error(e.getMessage(), e);
			throw new Error("Failed to Load " + CONFIGURATION_FILE + " File.");
		}
	}
	
	private static final class GeoConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "geodata";
		}
		
		@Override
		protected void loadImpl(L2Properties geoSettings)
		{
			WorldServices.publish(settings -> settings.withGeodata(GeodataSettings.from(geoSettings)));
		}
	}
	
	private static final class FunEnginesConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "fun_engines";
		}
		
		@Override
		protected void loadImpl(L2Properties funEnginesSettings)
		{
			WorldServices.publish(settings -> settings.withFunEngines(FunEnginesSettings.from(funEnginesSettings)));
		}
	}
	
	private static final class ClansConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "clans";
		}
		
		@Override
		protected void loadImpl(L2Properties clansSettings)
		{
			WorldServices.publish(settings -> settings.withClans(ClansSettings.from(clansSettings)));
		}
	}
	
	private static final class RatesConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "rates";
		}
		
		@Override
		protected void loadImpl(L2Properties ratesSettings)
		{
			WorldServices.publish(settings -> settings.withRates(RatesSettings.from(ratesSettings)));
		}
	}
	
	private static final class EnchantConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "enchant";
		}
		
		@Override
		protected void loadImpl(L2Properties enchantSettings)
		{
			WorldServices.publish(settings -> settings.withEnchant(EnchantSettings.from(enchantSettings)));
		}
	}
	
	private static final class PvPConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "pvp";
		}
		
		@Override
		protected void loadImpl(L2Properties pvpSettings)
		{
			WorldServices.publish(settings -> settings.withPvp(PvpSettings.from(pvpSettings)));
		}
	}
	
	private static final String ID_CONFIG_FILE = "./config/idfactory.properties";
	
	public static void loadIdFactoryConfig()
	{
		_log.info("loading " + ID_CONFIG_FILE);
		try
		{
			L2Properties idSettings = new L2Properties(ID_CONFIG_FILE);
			WorldServices.publish(settings -> settings.withIdFactory(IdFactorySettings.from(idSettings)));
		}
		catch (Exception e)
		{
			_log.error(String.valueOf(e));
			throw new Error("Failed to Load " + ID_CONFIG_FILE + " File.");
		}
	}
	
	private static final class OtherConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "other";
		}
		
		@Override
		protected void loadImpl(L2Properties otherSettings)
		{
			WorldServices.publish(settings -> settings.withOther(OtherSettings.from(otherSettings)));
		}
	}
	
	private static final class OptionsConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "options";
		}
		
		@Override
		protected void loadImpl(L2Properties optionsSettings)
		{
			WorldServices.publish(settings -> settings.withOptions(OptionsSettings.from(optionsSettings)));
		}
	}
	
	private static final class AltConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "altsettings";
		}
		
		@Override
		protected void loadImpl(L2Properties altSettings)
		{
			WorldServices.publish(settings -> settings.withAlt(AltSettings.from(altSettings)));
			WorldServices.publish(
					settings -> settings.withDimensionalMerchants(DimensionalMerchantsSettings.from(altSettings)));
		}
	}
	
	private static final class GMAccessConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "GMAccess";
		}
		
		@Override
		protected void loadImpl(L2Properties gmSettings)
		{
			WorldServices.publish(settings -> settings.withGm(GmSettings.from(gmSettings)));
		}
	}
	
	private static final String DATETIME_FILE = "./config/datetime.properties";
	public static void loadDateTimeConfig()
	{
		_log.info("loading " + DATETIME_FILE);
		try
		{
			L2Properties datetimeSettings = new L2Properties(DATETIME_FILE);
			WorldServices.publish(settings -> settings.withDateTime(DateTimeSettings.from(datetimeSettings)));
		}
		catch (Exception e)
		{
			_log.error(String.valueOf(e));
			throw new Error("Failed to Load " + DATETIME_FILE + " File.");
		}
	}
	
	public static final String SIEGE_CONFIGURATION_FILE = "./config/siege.properties";
	
	private static final class SiegeConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "siege";
		}
		
		@Override
		protected void loadImpl(L2Properties siegeSettings)
		{
			WorldServices.publish(settings -> settings.withSiege(SiegeSettings.from(siegeSettings)));
		}
	}
	
	public static final String FORTSIEGE_CONFIGURATION_FILE = "./config/fortsiege.properties";
	
	private static final class FortSiegeConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "fortsiege";
		}
		
		@Override
		protected void loadImpl(L2Properties fortSiegeSettings)
		{
			WorldServices.publish(settings -> settings.withFortSiege(FortSiegeSettings.from(fortSiegeSettings)));
		}
	}
	
	private static final String SUBNETS_FILE = "./config/subnets.properties";
	
	/**
	 * Resolves a settings file that is not a properties file against the defaults and operator directories. A file of the
	 * operator directory replaces the default file as a whole, because these files are lists without keys to merge.
	 * Without the two system properties the path is used as given, so a checkout starts unchanged.
	 */
	private static File resolveConfigFile(String path)
	{
		return L2Properties.resolveFile(path);
	}
	
	public static void loadSubnets()
	{
		_log.info("loading " + SUBNETS_FILE);
		ServerSettings server = Settings.current().server();
		SubnetSettings subnets = SubnetSettings.none();
		try (BufferedReader reader = Files.newBufferedReader(resolveConfigFile(SUBNETS_FILE).toPath(),
				Charset.defaultCharset()))
		{
			subnets = SubnetSettings.read(reader, server.internalHostname(), server.externalHostname());
		}
		catch (IOException | RuntimeException e)
		{
			_log.error("loadSubnets failed", e);
		}
		SubnetSettings read = subnets;
		WorldServices.publish(settings -> settings.withSubnet(read));
	}
	
	private static final class CommandPrivilegesConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "command-privileges";
		}
		
		@Override
		protected void loadImpl(L2Properties commandPrivileges)
		{
			WorldServices.publish(settings -> settings.withCommandPrivilege(
					CommandPrivilegeSettings.from(commandPrivileges, settings.gm().accessLevel())));
		}
	}
	
	private static final class SevenSignsConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "sevensigns";
		}
		
		@Override
		protected void loadImpl(L2Properties SevenSettings)
		{
			WorldServices.publish(settings -> settings.withSevenSigns(SevenSignsSettings.from(SevenSettings)));
		}
	}
	
	private static final class ClanHallConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "clanhall";
		}
		
		@Override
		protected void loadImpl(L2Properties clanhallSettings)
		{
			WorldServices.publish(settings -> settings.withClanHall(ClanHallSettings.from(clanhallSettings)));
		}
	}
	
	private static final class CastleConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "castle";
		}
		
		@Override
		protected void loadImpl(L2Properties castleSettings)
		{
			WorldServices.publish(settings -> settings.withCastle(CastleSettings.from(castleSettings)));
		}
	}
	
	private static final class BossConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "boss";
		}
		
		@Override
		protected void loadImpl(L2Properties bossSettings)
		{
			WorldServices.publish(settings -> settings.withBoss(BossSettings.from(bossSettings)));
			WorldServices.publish(
					settings -> settings.withLastImperialTomb(LastImperialTombSettings.from(bossSettings)));
		}
	}
	
	private static final String SAY_FILTER_FILE = "./config/sayfilter.txt";
	
	private static final class SayFilterConfig extends ConfigFileLoader
	{
		@Override
		protected String getFileName()
		{
			return resolveConfigFile(SAY_FILTER_FILE).getPath();
		}
		
		@Override
		protected String getName()
		{
			return "sayfilter";
		}
		
		@Override
		protected void loadReader(BufferedReader reader) throws Exception
		{
			List<Pattern> patterns = new ArrayList<>();
			try
			{
				if (Settings.current().options().useSayFilter())
				{
					for (String line; (line = reader.readLine()) != null;)
					{
						line = line.trim();
						if (line.length() == 0 || line.startsWith("#"))
							continue;
						patterns.add(Pattern.compile(line));
					}
					_log.info("Say Filter: Loaded " + patterns.size() + " words");
				}
			}
			finally
			{
				WorldServices.publish(settings -> settings.withSayFilter(new SayFilterSettings(patterns)));
				IOUtils.closeQuietly(reader);
			}
		}
	}
	
	private static final class VitalityConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "vitality";
		}
		
		@Override
		protected void loadImpl(L2Properties vitalitySettings)
		{
			WorldServices.publish(settings -> settings.withVitality(VitalitySettings.from(vitalitySettings)));
		}
	}
	
	private SettingsFiles()
	{
	}
	
	public static void load() throws Exception
	{
		Util.printSection("Configuration");
		loadConfiguration();
		loadSubnets();
		loadIdFactoryConfig();
		loadDateTimeConfig();
		
		L2AutoInitialization.loadConfigs();
		
		registerConfig(new AllConfig());
		
		if (L2AutoInitialization.isIDEMode())
			WorldServices.publish(settings -> settings
					.withServer(settings.server().withDatapackRoot(new File("../../../l2jfree-datapack"))));
	}
	
	private static final class AllConfig extends ConfigLoader
	{
		@Override
		protected String getName()
		{
			return "all";
		}
		
		private boolean _reloading = false;
		
		@Override
		protected void load() throws Exception
		{
			if (_reloading)
				return;
			
			_reloading = true;
			try
			{
				SettingsFiles.load();
			}
			finally
			{
				_reloading = false;
			}
		}
	}
}
