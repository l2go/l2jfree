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
package com.l2jfree;

import static com.l2jfree.L2AutoInitialization.EXTENDED_LOG_LEVEL;
import static com.l2jfree.L2AutoInitialization.registerConfig;

import com.l2jfree.gameserver.settings.BossSettings;
import com.l2jfree.gameserver.settings.SiegeSettings;
import com.l2jfree.gameserver.settings.GmSettings;
import com.l2jfree.gameserver.settings.GeodataSettings;
import com.l2jfree.gameserver.network.SystemChatChannelId.ChatMode;
import com.l2jfree.gameserver.settings.AltSettings;
import com.l2jfree.gameserver.settings.OptionsSettings;
import com.l2jfree.gameserver.settings.Settings;
import com.l2jfree.gameserver.settings.CancelByHit;
import com.l2jfree.gameserver.settings.RatesSettings;
import com.l2jfree.gameserver.settings.OtherSettings;
import com.l2jfree.gameserver.settings.DimensionalMerchantsSettings;
import com.l2jfree.gameserver.settings.LastImperialTombSettings;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.l2jfree.L2AutoInitialization.ConfigFileLoader;
import com.l2jfree.L2AutoInitialization.ConfigLoader;
import com.l2jfree.L2AutoInitialization.ConfigPropertiesLoader;
import com.l2jfree.config.Deployment;
import com.l2jfree.config.L2Properties;
import com.l2jfree.gameserver.settings.ClansSettings;
import com.l2jfree.gameserver.settings.EnchantSettings;
import com.l2jfree.gameserver.settings.PvpSettings;
import com.l2jfree.gameserver.settings.FortSiegeSettings;
import com.l2jfree.gameserver.settings.FunEnginesSettings;
import com.l2jfree.gameserver.settings.SevenSignsSettings;
import com.l2jfree.gameserver.settings.CastleSettings;
import com.l2jfree.gameserver.settings.ClanHallSettings;
import com.l2jfree.gameserver.settings.VitalitySettings;
import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.network.PacketFinalKey;
import com.l2jfree.gameserver.util.Util;

/**
 * This class contains global server configuration.<br>
 * It has static final fields initialized from configuration files.<br>
 * It's initialized at the very begin of startup, and later JIT will optimize
 * away debug/unused code.
 */
public final class Config
{
	private static final Logger _log = LoggerFactory.getLogger(Config.class);
	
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
		registerConfig(new CustomConfig());
	}
	
	// *******************************************************************************************
	public static final String CONFIGURATION_FILE = "./config/server.properties";
	// *******************************************************************************************
	public static String INTERNAL_HOSTNAME;
	public static String INTERNAL_NETWORKS;
	public static String EXTERNAL_HOSTNAME;
	public static String OPTIONAL_NETWORKS;
	public static boolean PACKET_HANDLER_DEBUG;
	public static int SERVER_ID; // Number the client's server list shows for this world
	public static long IP_UPDATE_TIME; // How often the host names of the world are resolved again, in ms; 0 resolves them once
	public static int ACCEPT_WARN = 10; // Connections from one address in the short period above which the server warns
	public static int ACCEPT_REJECT = 20; // ... above which it refuses
	public static int ACCEPT_SECONDS = 10; // The short period
	public static int ACCEPT_WARN_LONG = 30; // The same for the long period
	public static int ACCEPT_REJECT_LONG = 60;
	public static int ACCEPT_SECONDS_LONG = 60;
	public static Pattern CNAME_PATTERN; // Character name template
	public static Pattern PET_NAME_PATTERN; // Pet name template
	public static Pattern CLAN_ALLY_NAME_PATTERN; // Clan and ally name template
	public static Pattern TITLE_PATTERN; // Clan title template
	public static int MAX_CHARACTERS_NUMBER_PER_ACCOUNT; // Maximum number of characters per account
	public static int PORT_GAME; // Game Server ports
	public static String GAMESERVER_HOSTNAME; // Hostname of the Game Server
	public static String DATABASE_DRIVER; // Driver to access to database
	public static String DATABASE_URL; // Path to access to database
	public static String DATABASE_LOGIN; // Database login
	public static String DATABASE_PASSWORD; // Database password
	public static String CATALOG_DIRECTORY; // Directory of the catalog CSV files, loaded into the catalog schema at start
	public static int DATABASE_MAX_CONNECTIONS; // Maximum number of connections to the
	// database
	public static int DATABASE_MIN_IDLE_CONNECTIONS; // Idle connections kept open, never above the maximum
	public static int MAXIMUM_ONLINE_USERS; // Maximum number of players allowed to play
	// simultaneously on server
	public static boolean SAFE_REBOOT = false; // Safe mode will disable some feature
	// during restart/shutdown to prevent
	// exploit
	public static int SAFE_REBOOT_TIME = 10;
	public static boolean SAFE_REBOOT_DISABLE_ENCHANT = false;
	public static boolean SAFE_REBOOT_DISABLE_TELEPORT = false;
	public static boolean SAFE_REBOOT_DISABLE_CREATEITEM = false;
	public static boolean SAFE_REBOOT_DISABLE_TRANSACTION = false;
	public static boolean SAFE_REBOOT_DISABLE_PC_ITERACTION = false;
	public static boolean SAFE_REBOOT_DISABLE_NPC_ITERACTION = false;
	public static int MIN_PROTOCOL_REVISION; // protocol revision
	public static int MAX_PROTOCOL_REVISION;
	public static File DATAPACK_ROOT; // Datapack root directory
	public static boolean STRICT_FINAL;
	public static boolean CONNECTION_FILTERING;
	// not to be loaded from file
	public static boolean DISABLE_ALL_CHAT = false;
	
	// *******************************************************************************************
	public static void loadConfiguration()
	{
		_log.info("loading " + CONFIGURATION_FILE);
		try
		{
			L2Properties serverSettings = new L2Properties(CONFIGURATION_FILE);
			
			SERVER_ID = Integer.parseInt(serverSettings.getProperty("ServerId", "1"));
			IP_UPDATE_TIME = Long.parseLong(serverSettings.getProperty("IpUpdateTime", "0")) * 60 * 1000;
			ACCEPT_WARN = Integer.parseInt(serverSettings.getProperty("AcceptWarn", "10"));
			ACCEPT_REJECT = Integer.parseInt(serverSettings.getProperty("AcceptReject", "20"));
			ACCEPT_SECONDS = Integer.parseInt(serverSettings.getProperty("AcceptSeconds", "10"));
			ACCEPT_WARN_LONG = Integer.parseInt(serverSettings.getProperty("AcceptWarnLong", "30"));
			ACCEPT_REJECT_LONG = Integer.parseInt(serverSettings.getProperty("AcceptRejectLong", "60"));
			ACCEPT_SECONDS_LONG = Integer.parseInt(serverSettings.getProperty("AcceptSecondsLong", "60"));
			PORT_GAME = Integer.parseInt(serverSettings.getProperty("GameserverPort", "7777"));
			try
			{
				CNAME_PATTERN = Pattern.compile(serverSettings.getProperty("CnameTemplate", "[A-Za-z0-9\\-]{2,16}"));
			}
			catch (PatternSyntaxException e)
			{
				_log.warn("Character name pattern is wrong!", e);
				CNAME_PATTERN = Pattern.compile("[A-Za-z0-9\\-]{2,16}");
			}
			
			try
			{
				PET_NAME_PATTERN =
						Pattern.compile(serverSettings.getProperty("PetNameTemplate", "[A-Za-z0-9\\-]{2,16}"));
			}
			catch (PatternSyntaxException e)
			{
				_log.warn("Pet name pattern is wrong!", e);
				PET_NAME_PATTERN = Pattern.compile("[A-Za-z0-9\\-]{2,16}");
			}
			
			try
			{
				CLAN_ALLY_NAME_PATTERN =
						Pattern.compile(serverSettings.getProperty("ClanAllyNameTemplate", "[A-Za-z0-9 \\-]{3,16}"));
			}
			catch (PatternSyntaxException e)
			{
				_log.warn("Clan and ally name pattern is wrong!", e);
				CLAN_ALLY_NAME_PATTERN = Pattern.compile("[A-Za-z0-9 \\-]{3,16}");
			}
			
			try
			{
				TITLE_PATTERN =
						Pattern.compile(serverSettings.getProperty("TitleTemplate",
								"[A-Za-z0-9 \\\\[\\\\]\\(\\)\\<\\>\\|\\!]{3,16}"));
			}
			catch (PatternSyntaxException e)
			{
				_log.warn("Character title pattern is wrong!", e);
				TITLE_PATTERN = Pattern.compile("[A-Za-z0-9 \\\\[\\\\]\\(\\)\\<\\>\\|\\!]{3,16}");
			}
			MAX_CHARACTERS_NUMBER_PER_ACCOUNT = Integer.parseInt(serverSettings.getProperty("CharMaxNumber", "0"));
			GAMESERVER_HOSTNAME = Deployment.value("BIND", serverSettings.getProperty("GameserverHostname"));
			DATAPACK_ROOT = new File(serverSettings.getProperty("DatapackRoot", ".")).getCanonicalFile();
			MIN_PROTOCOL_REVISION = Integer.parseInt(serverSettings.getProperty("MinProtocolRevision", "694"));
			MAX_PROTOCOL_REVISION = Integer.parseInt(serverSettings.getProperty("MaxProtocolRevision", "709"));
			if (MIN_PROTOCOL_REVISION > MAX_PROTOCOL_REVISION)
			{
				throw new Error("MinProtocolRevision is bigger than MaxProtocolRevision in server configuration file.");
			}
			INTERNAL_HOSTNAME = serverSettings.getProperty("InternalHostname", "127.0.0.1");
			INTERNAL_NETWORKS = serverSettings.getProperty("InternalNetworks", "");
			EXTERNAL_HOSTNAME = Deployment.value("EXTERNAL_HOST", serverSettings.getProperty("ExternalHostname", "127.0.0.1"));
			OPTIONAL_NETWORKS = serverSettings.getProperty("OptionalNetworks", "");
			PACKET_HANDLER_DEBUG = Boolean.parseBoolean(serverSettings.getProperty("PacketHandlerDebug", "false"));
			MAXIMUM_ONLINE_USERS = Integer.parseInt(serverSettings.getProperty("MaximumOnlineUsers", "100"));
			DATABASE_DRIVER = serverSettings.getProperty("Driver", "org.postgresql.Driver");
			DATABASE_URL = Deployment.value("DB_URL", serverSettings.getProperty("URL", "jdbc:postgresql://localhost/l2jfree"));
			DATABASE_LOGIN = Deployment.value("WORLD_DB_USER", serverSettings.getProperty("Login", "l2jfree_world"));
			DATABASE_PASSWORD = Deployment.secret("WORLD_DB_PASSWORD", serverSettings.getProperty("Password", ""));
			CATALOG_DIRECTORY = serverSettings.getProperty("CatalogDirectory", "catalog");
			DATABASE_MAX_CONNECTIONS = Integer.parseInt(serverSettings.getProperty("MaximumDbConnections", "10"));
			DATABASE_MIN_IDLE_CONNECTIONS = Integer.parseInt(serverSettings.getProperty("MinimumDbIdleConnections", "10"));
			
			SAFE_REBOOT = Boolean.parseBoolean(serverSettings.getProperty("SafeReboot", "False"));
			SAFE_REBOOT_TIME = Integer.parseInt(serverSettings.getProperty("SafeRebootTime", "10"));
			SAFE_REBOOT_DISABLE_ENCHANT =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisableEnchant", "False"));
			SAFE_REBOOT_DISABLE_TELEPORT =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisableTeleport", "False"));
			SAFE_REBOOT_DISABLE_CREATEITEM =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisableCreateItem", "False"));
			SAFE_REBOOT_DISABLE_TRANSACTION =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisableTransaction", "False"));
			SAFE_REBOOT_DISABLE_PC_ITERACTION =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisablePcIteraction", "False"));
			SAFE_REBOOT_DISABLE_NPC_ITERACTION =
					Boolean.parseBoolean(serverSettings.getProperty("SafeRebootDisableNpcIteraction", "False"));
			PacketFinalKey.check(serverSettings.containsKey("PacketFinal") ? serverSettings.getProperty("PacketFinal") : null);
			STRICT_FINAL = Boolean.parseBoolean(serverSettings.getProperty("StrictFinal", "False"));
			CONNECTION_FILTERING = Boolean.parseBoolean(serverSettings.getProperty("ConnectionFiltering", "True"));
			
			EXTENDED_LOG_LEVEL = Level.parse(serverSettings.getProperty("ExtendedLogLevel", "OFF"));
		}
		catch (Exception e)
		{
			_log.error(e.getMessage(), e);
			throw new Error("Failed to Load " + CONFIGURATION_FILE + " File.");
		}
	}
	
	// *******************************************************************************************
	public static final String GEO_FILE = "./config/geodata.properties";
	// *******************************************************************************************
	
	
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String CLANS_FILE = "./config/clans.properties";
	// *******************************************************************************************
	// alliance
	// from an alliance
	
	
	
	// Clan Fame
	
	// *******************************************************************************************
	/** The arena and fishing leaderboards, from fun_engines.properties. */
	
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
	
	// *******************************************************************************************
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
	
	
	// *******************************************************************************************
	public static final String RATES_CONFIG_FILE = "./config/rates.properties";
	// *******************************************************************************************
	// 2^((mob.level-player.level) / coef
	
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String ENCHANT_CONFIG_FILE = "./config/enchant.properties";
	// *******************************************************************************************
	
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String PVP_CONFIG_FILE = "./config/pvp.properties";
	// *******************************************************************************************
	// after hitting an innocent
	// after hitting a purple player
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String ID_CONFIG_FILE = "./config/idfactory.properties";
	
	// *******************************************************************************************
	public static enum IdFactoryType
	{
		BitSet,
		Stack,
		Increment
	}
	
	public static IdFactoryType IDFACTORY_TYPE; // ID Factory type
	public static boolean BAD_ID_CHECKING; // Check for bad ID ?
	
	// *******************************************************************************************
	public static void loadIdFactoryConfig()
	{
		_log.info("loading " + ID_CONFIG_FILE);
		try
		{
			L2Properties idSettings = new L2Properties(ID_CONFIG_FILE);
			
			IDFACTORY_TYPE = IdFactoryType.valueOf(idSettings.getProperty("IDFactory", "BitSet"));
			BAD_ID_CHECKING = Boolean.parseBoolean(idSettings.getProperty("BadIdChecking", "True"));
		}
		catch (Exception e)
		{
			_log.error(String.valueOf(e));
			throw new Error("Failed to Load " + ID_CONFIG_FILE + " File.");
		}
	}
	
	// *******************************************************************************************
	public static final String OTHER_CONFIG_FILE = "./config/other.properties";
	// *******************************************************************************************
	
	// Slot limits for private store
	
	// percentage
	
	/**
	 * Allow lesser effects to be canceled if stronger effects are used when
	 * effects of the same stack group are used.<br>
	 * New effects that are added will be canceled if they are of lesser
	 * priority to the old one.
	 */
	public static String NONDROPPABLE_ITEMS;
	
	// *******************************************************************************************
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String OPTIONS_FILE = "./config/options.properties";
	// *******************************************************************************************
	public static boolean TEST_KNOWNLIST = false; // Internal properties for developers tests only
	
	public static Pattern[] FILTER_LIST = new Pattern[0];
	/**
	 * This is setting of experimental Client <--> Server Player coordinates
	 * synchronization<br>
	 * <b><u>Values :</u></b> <li>0 - no synchronization at all</li> <li>1 -
	 * parcial synchronization Client --> Server only * using this option it is
	 * difficult for players to bypass obstacles</li> <li>2 - parcial
	 * synchronization Server --> Client only</li> <li>3 - full synchronization
	 * Client <--> Server</li> <li>-1 - Old system: will synchronize Z only</li>
	 */
	
	// public static boolean ALLOW_RACE;
	
	
	
	
	
	// *******************************************************************************************
	// offline trade
	
	
	
	
	// *******************************************************************************************
	
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String ALT_SETTINGS_FILE = "./config/altsettings.properties";
	// *******************************************************************************************
	// (fastest but still not instant)
	// default true
	// true
	// order for it to be considered a fall.
	
	
	// dagger/critical skills and blows
	// (100% rate)
	// rate)
	// skills if activeChar is Behind the target
	// dagger/critical skills if activeChar is in Front of
	// target
	// from any village
	// freightened item
	// quest completion.
	public static boolean ALT_GAME_NEW_CHAR_ALWAYS_IS_NEWBIE = true; // Alternative gaming - all new characters always are newbies.
	// also withdraw from clan warehouse.
	
	public static int ALT_DIFF_CUTOFF; // No exp cutoff
	//public static boolean				ALT_FAIL_FAKEDEATH;														// Config for Fake Death Fail Feature
	
	// Four Sepulchers
	
	// Dimensional Rift
	// when entering a room
	// seconds
	
	
	
	
	
	
	// *******************************************************************************************
	// *******************************************************************************************
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String GM_ACCESS_FILE = "./config/GMAccess.properties";
	// *******************************************************************************************
	//	public static int			GM_ANNOUNCE;										// General GM AccessLevel to change announcements
	//	public static int			GM_BAN;											// General GM AccessLevel can /ban /unban
	//	public static int			GM_JAIL;											// General GM AccessLevel can /jail /unjail
	//	public static int			GM_BAN_CHAT;										// General GM AccessLevel can /ban /unban for chat
	//	public static int			GM_CAMERA;
	//	public static int			GM_ENCHANT;										// General GM AccessLevel can enchant armor
	//	public static int			GM_DELETE;											// General GM AccessLevel can /delete
	//	public static int			GM_KICK;											// General GM AccessLevel can /kick /disconnect
	//	public static int			GM_MENU;											// General GM AccessLevel for access to GMMenu
	//	public static int			GM_GODMODE;										// General GM AccessLevel to use god mode command
	//	public static int			GM_CHAR_EDIT;										// General GM AccessLevel with character edit rights
	//	public static int			GM_CHAR_EDIT_OTHER;								// General GM AccessLevel with edit rights for other characters
	//	public static int			GM_CHAR_VIEW;										// General GM AccessLevel with character view rights
	//	public static int			GM_NPC_EDIT;										// General GM AccessLevel with NPC edit rights
	//	public static int			GM_NPC_VIEW;
	//	public static int			GM_TELEPORT;										// General GM AccessLevel to teleport to any location
	//	public static int			GM_TELEPORT_OTHER;									// General GM AccessLevel to teleport character to any location
	//	public static int			GM_RESTART;										// General GM AccessLevel to restart server
	//	public static int			GM_MONSTERRACE;									// General GM AccessLevel for MonsterRace
	//	public static int			GM_RIDER;											// General GM AccessLevel to ride Wyvern
	//	public static int			GM_CREATE_NODES;									// General GM AccessLevel to create Path Nodes
	//	public static int			GM_DOOR;											// General GM AccessLevel to close/open Doors
	//	public static int			GM_RES;											// General GM AccessLevel with Resurrection rights
	//	public static int			GM_HEAL;											// General GM AccessLevel to heal
	//	public static int			GM_IRC;											// General GM AccessLevel to IRC commands
	//	public static int			GM_UNBLOCK;										// General GM AccessLevel to unblock IPs detected as hack IPs
	//	public static int			GM_CACHE;											// General GM AccessLevel to use Cache commands
	//	public static int			GM_TALK_BLOCK;										// General GM AccessLevel to use test&st commands
	//	public static int			GM_TEST;
	//	public static int			GM_INSTANCE;
	//	public static boolean		HIDE_GM_STATUS;
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String DATETIME_FILE = "./config/datetime.properties";
	// *******************************************************************************************
	public static boolean DATETIME_SAVECAL;
	public static int DATETIME_SUNRISE;
	public static int DATETIME_SUNSET;
	public static int DATETIME_MULTI;
	public static int DATETIME_MOVE_DELAY;
	
	// *******************************************************************************************
	public static void loadDateTimeConfig()
	{
		_log.info("loading " + DATETIME_FILE);
		try
		{
			L2Properties datetimeSettings = new L2Properties(DATETIME_FILE);
			
			DATETIME_SAVECAL = Boolean.parseBoolean(datetimeSettings.getProperty("SaveDate", "false"));
			DATETIME_SUNSET = Integer.parseInt(datetimeSettings.getProperty("SunSet", "24"));
			DATETIME_SUNRISE = Integer.parseInt(datetimeSettings.getProperty("SunRise", "6"));
			DATETIME_MULTI = Integer.parseInt(datetimeSettings.getProperty("TimeMulti", "6"));
			DATETIME_MOVE_DELAY = Integer.parseInt(datetimeSettings.getProperty("MoveDelay", "2"));
		}
		catch (Exception e)
		{
			_log.error(String.valueOf(e));
			throw new Error("Failed to Load " + DATETIME_FILE + " File.");
		}
	}
	
	// *******************************************************************************************
	public static final String SIEGE_CONFIGURATION_FILE = "./config/siege.properties";
	// *******************************************************************************************
	
	
	
	
	
	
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
	
	// *******************************************************************************************
	public static final String FORTSIEGE_CONFIGURATION_FILE = "./config/fortsiege.properties";
	// *******************************************************************************************
	
	
	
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
	
	//  *******************************************************************************************
	public static final String SUBNETS_FILE = "./config/subnets.properties";
	//  *******************************************************************************************
	public static String SUBNETWORKS;
	
	/**
	 * Resolves a configuration file that is not a properties file against the defaults and operator directories. A file of the
	 * operator directory replaces the default file as a whole, because these files are lists without keys to merge.
	 * Without the two system properties the path is used as given, so a checkout starts unchanged.
	 */
	private static File resolveConfigFile(String path)
	{
		return L2Properties.resolveFile(path);
	}
	
	//  *******************************************************************************************
	public static void loadSubnets()
	{
		_log.info("loading " + SUBNETS_FILE);
		LineNumberReader lnr = null;
		try
		{
			
			String subnet = null;
			String line = null;
			SUBNETWORKS = "";
			
			lnr = new LineNumberReader(new InputStreamReader(new FileInputStream(resolveConfigFile(SUBNETS_FILE))));
			
			while ((line = lnr.readLine()) != null)
			{
				line = line.trim().toLowerCase().replace(" ", "");
				
				if (line.startsWith("subnet"))
				{
					if (SUBNETWORKS.length() > 0 && !SUBNETWORKS.endsWith(";"))
						SUBNETWORKS += ";";
					subnet = line.split("=")[1];
					SUBNETWORKS += subnet;
				}
			}
			
			SUBNETWORKS = SUBNETWORKS.toLowerCase().replaceAll("internal", Config.INTERNAL_HOSTNAME);
			SUBNETWORKS = SUBNETWORKS.toLowerCase().replaceAll("external", Config.EXTERNAL_HOSTNAME);
		}
		catch (Exception e)
		{
			_log.error("loadSubnets failed", e);
		}
		finally
		{
			try
			{
				if (lnr != null)
					lnr.close();
			}
			catch (Exception e)
			{
				_log.error("loadSubnets failed", e);
			}
		}
	}
	
	// *******************************************************************************************
	public static final String COMMAND_PRIVILEGES_FILE = "./config/command-privileges.properties";
	// *******************************************************************************************
	public static final Map<String, Integer> GM_COMMAND_PRIVILEGES = new LinkedHashMap<String, Integer>();
	
	// *******************************************************************************************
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
			for (Map.Entry<Object, Object> _command : commandPrivileges.entrySet())
			{
				String command = String.valueOf(_command.getKey());
				String commandLevel = String.valueOf(_command.getValue()).trim();
				
				int accessLevel = Settings.current().gm().accessLevel();
				
				try
				{
					accessLevel = Integer.parseInt(commandLevel);
				}
				catch (Exception e)
				{
					_log.warn("Failed to parse command \"" + command + "\"!", e);
				}
				
				GM_COMMAND_PRIVILEGES.put(command, accessLevel);
			}
		}
	}
	
	// *******************************************************************************************
	public static final String SEVENSIGNS_FILE = "./config/sevensigns.properties";
	// *******************************************************************************************
	
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String CLANHALL_CONFIG_FILE = "./config/clanhall.properties";
	// *******************************************************************************************
	/** Clan Hall function related configs */
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String CASTLE_CONFIG_FILE = "./config/castle.properties";
	// *******************************************************************************************
	/** Clan Hall function related configs */
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	
	// *******************************************************************************************
	public static final String FUN_ENGINES_FILE = "./config/fun_engines.properties";
	// *******************************************************************************************
	
	// *******************************************************************************************
	
	// *******************************************************************************************
	public static final String BOSS_FILE = "./config/boss.properties";
	// *******************************************************************************************
	/*****************************************
	 * Queen Ant CONFIG *
	 *****************************************/
	
	/*****************************************
	 * Antharas CONFIG *
	 *****************************************/
	
	/******************************************
	 * Baium CONFIG *
	 ******************************************/
	
	/******************************************
	 * Valakas CONFIG *
	 ******************************************/
	
	/*******************************************
	 * Baylor CONFIG *
	 *******************************************/
	
	/*******************************************
	 * Frintezza CONFIG *
	 *******************************************/
	
	/*******************************************
	 * Sailren CONFIG *
	 *******************************************/
	
	/*******************************************
	 * High Priestess van Halter CONFIG *
	 *******************************************/
	
	/***************************************************************************
	 * JP Attack Last Imperial Tomb Custom CONFIG *
	 **************************************************************************/
	
	// *******************************************************************************************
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
	
	// *******************************************************************************************
	public static final String SAY_FILTER_FILE = "./config/sayfilter.txt";
	
	// *******************************************************************************************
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
			try
			{
				FILTER_LIST = new Pattern[0];
				
				if (Settings.current().options().useSayFilter())
				{
					for (String line; (line = reader.readLine()) != null;)
					{
						line = line.trim();
						
						if (line.length() == 0 || line.startsWith("#"))
							continue;
						
						final Pattern pattern = Pattern.compile(line);
						
						FILTER_LIST = ArrayUtils.add(FILTER_LIST, pattern);
					}
					
					_log.info("Say Filter: Loaded " + FILTER_LIST.length + " words");
				}
			}
			finally
			{
				IOUtils.closeQuietly(reader);
			}
		}
	}
	
	// *******************************************************************************************
	
	// *******************************************************************************************
	public static final String VITALITY_FILE = "./config/vitality.properties";
	// *******************************************************************************************
	
	// *******************************************************************************************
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
	
	
	
	// *******************************************************************************************
	public static final String CUSTOM_FILE = "./config/custom.properties";
	
	// *******************************************************************************************
	// FOR YOUR PRIVATE CONFIGS
	// *******************************************************************************************
	private static final class CustomConfig extends ConfigPropertiesLoader
	{
		@Override
		protected String getName()
		{
			return "custom";
		}
		
		@Override
		protected void loadImpl(L2Properties customSettings)
		{
		}
	}
	
	public static void load() throws Exception
	{
		Util.printSection("Configuration");
		loadConfiguration();
		loadSubnets();
		loadIdFactoryConfig();
		loadDateTimeConfig();
		initDBProperties();
		
		L2AutoInitialization.loadConfigs();
		
		registerConfig(new AllConfig());
		
		if (L2AutoInitialization.isIDEMode())
			Config.DATAPACK_ROOT = new File("../../../l2jfree-datapack");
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
				Config.load();
			}
			finally
			{
				_reloading = false;
			}
		}
	}
	
	/**
	 * Set a new value to a game parameter from the admin console.
	 *
	 * @param pName (String) : name of the parameter to change
	 * @param pValue (String) : new value of the parameter
	 * @return boolean : true if modification has been made
	 * @link useAdminCommand
	 */
	public static boolean setParameterValue(String pName, String pValue)
	{
		// Server settings
		if (pName.equalsIgnoreCase("RateXp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateSp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateSp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RatePartyXp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRatePartyXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RatePartySp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRatePartySp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardExpSp"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardExpSp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardAdena"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardAdena(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateQuestsRewardItems"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateQuestsRewardItems(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropAdena"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropAdena(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateConsumableCost"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateConsumableCost(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropItems"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropItems(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropSpoil"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropSpoil(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateDropManor"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropManor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RateDropQuest"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateDropQuest(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateKarmaExpLost"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateKarmaExpLost(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("RateSiegeGuardsPrice"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withRateSiegeGuardsPrice(Float.parseFloat(pValue))));
		
		else if (pName.equalsIgnoreCase("PlayerDropLimit"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerDropLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDrop"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDrop(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropItem"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropItem(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropEquip"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropEquip(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerRateDropEquipWeapon"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withPlayerRateDropEquipWeapon(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("KarmaDropLimit"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaDropLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDrop"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDrop(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropItem"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropItem(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropEquip"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropEquip(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("KarmaRateDropEquipWeapon"))
			WorldServices.publish(settings -> settings.withRates(settings.rates().withKarmaRateDropEquipWeapon(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("AutoDestroyDroppedItemAfter"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAutoDestroyDroppedItemAfter(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SaveDroppedItem"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withSaveDroppedItem(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CoordSynchronize"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withCoordSynchronize(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DeleteCharAfterDays"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withDeleteCharAfterDays(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("ChanceToBreak"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withChanceToBreak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ChanceToLevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withChanceToLevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowDiscardItem"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowDiscardItem(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AllowFreight"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowFreight(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowWarehouse"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWarehouse(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowWear"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWear(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("WearDelay"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withWearDelay(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("WearPrice"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withWearPrice(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowWater"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowWater(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowRentPet"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowRentPet(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowBoat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowBoat(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowCursedWeapons"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowCursedWeapons(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowManor"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowManor(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowPetWalkers"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAllowPetWalkers(Boolean.parseBoolean(pValue))));
		
		
		else if (pName.equalsIgnoreCase("ShowNpcLevel"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withShowNpcLevel(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("ForceInventoryUpdate"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withForceInventoryUpdate(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AutoDeleteInvalidQuestData"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withAutoDeleteInvalidQuestData(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumOnlineUsers"))
			MAXIMUM_ONLINE_USERS = Integer.parseInt(pValue);
		
		else if (pName.equalsIgnoreCase("ZoneTown"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withZoneTown(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("ShowGMLogin"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withShowGMLogin(Boolean.parseBoolean(pValue))));
		
		// Other settings
		else if (pName.equalsIgnoreCase("UseDeepBlueDropRules"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUseDeepBlueDropRules(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("UseDeepBlueDropRulesRaid"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUseDeepBlueDropRulesRaid(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CancelLesserEffect"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withCancelLesserEffect(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumSlotsForNoDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForNoDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumSlotsForDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumSlotsForGMPlayer"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumSlotsForGMPlayer(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForNoDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForNoDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumWarehouseSlotsForClan"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumWarehouseSlotsForClan(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaximumFreightSlots"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaximumFreightSlots(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("EnchantChanceWeapon"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeapon(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmor"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AllowCrystalScroll"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAllowCrystalScroll(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceWeaponCrystal"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeaponCrystal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmorCrystal"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmorCrystal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceWeaponBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceWeaponBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceArmorBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceArmorBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceJewelryBlessed"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceJewelryBlessed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantChanceElement"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantChanceElement(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantMaxWeapon"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantMaxWeapon(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantMaxArmor"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantMaxArmor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSafeMax"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantSafeMax(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSafeMaxFull"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantSafeMaxFull(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf1Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf1Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf2Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf2Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf3Enchantlevel"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf3Enchantlevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf1Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf1Chance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf2Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf2Chance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("EnchantDwarf3Chance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withEnchantDwarf3Chance(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("AugmentationNGSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationNGSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationNGGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationNGGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationMidSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationMidSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationMidGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationMidGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationHighSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationHighSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationHighGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationHighGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationTopSkillChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationTopSkillChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationTopGlowChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationTopGlowChance(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AugmentationBaseStatChance"))
			WorldServices.publish(settings -> settings.withEnchant(settings.enchant().withAugmentationBaseStatChance(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("NPCHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withNPCHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("NPCMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withNPCMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PlayerCpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerCpRegenMultiplier(Double.parseDouble(pValue))));
		
		else if (pName.equalsIgnoreCase("RaidHpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidHpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("RaidMpRegenMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMpRegenMultiplier(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("RaidPDefenceMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidPDefenceMultiplier(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RaidMDefenceMultiplier"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMDefenceMultiplier(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RaidMinionRespawnTime"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRaidMinionRespawnTime(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("StartingAdena"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingAdena(Long.parseLong(pValue))));
		else if (pName.equalsIgnoreCase("StartingLevel"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingLevel(Byte.parseByte(pValue))));
		else if (pName.equalsIgnoreCase("StartingSP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStartingSP(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("UnstuckInterval"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withUnstuckInterval(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TeleportWatchdogTimeout"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withTeleportWatchdogTimeout(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("PlayerSpawnProtection"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerSpawnProtection(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("PlayerFakeDeathUpProtection"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPlayerFakeDeathUpProtection(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("PartyXpCutoffMethod"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffMethod(pValue)));
		else if (pName.equalsIgnoreCase("PartyXpCutoffPercent"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffPercent(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("PartyXpCutoffLevel"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withPartyXpCutoffLevel(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("RespawnRestoreCP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreCP(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RespawnRestoreHP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreHP(Double.parseDouble(pValue) / 100)));
		else if (pName.equalsIgnoreCase("RespawnRestoreMP"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withRespawnRestoreMP(Double.parseDouble(pValue) / 100)));
		
		else if (pName.equalsIgnoreCase("MaxPvtStoreSellSlotsDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreSellSlotsDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreSellSlotsOther"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreSellSlotsOther(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreBuySlotsDwarf"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreBuySlotsDwarf(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPvtStoreBuySlotsOther"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withMaxPvtStoreBuySlotsOther(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("StoreSkillCooltime"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withStoreSkillCooltime(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AnnounceMammonSpawn"))
			WorldServices.publish(settings -> settings.withOther(settings.other().withAnnounceMammonSpawn(Boolean.parseBoolean(pValue))));
		
		// Alternative settings
		else if (pName.equalsIgnoreCase("AltGameTiredness"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameTiredness(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreation"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreation(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationSpeed(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationXpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationXpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationRareXpSpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationRareXpSpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCreationSpRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCreationSpRate(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltWeightLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withWeightLimit(Double.parseDouble(pValue))));
		else if (pName.equalsIgnoreCase("AltBlacksmithUseRecipes"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withBlacksmithUseRecipes(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameSkillLearn"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameSkillLearn(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltMinimumFallHeight"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMinimumFallHeight(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltNbCumulatedBuff"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxBuffAmount(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltBuffTime"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withBuffTime(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltSuccessRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCancelRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("InstantKillEffect2"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withInstantKillEffect2(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltAttackDelay"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAttackDelay(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltFailRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFailRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltBehindRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSuccessRateBehind(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltFrontRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSuccessRateFront(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltDanceTime"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDanceTime(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxPAtkSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxPAtkSpeed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxMAtkSpeed"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxMAtkSpeed(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("GradePenalty"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGradePenalty(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("RemoveCastleCirclets"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withRemoveCastleCirclets(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameCancelByHit"))
		{
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameCancelByHit(CancelByHit.parse(pValue))));
		}
		
		else if (pName.equalsIgnoreCase("AltShieldBlocks"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withShieldBlocks(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltPerfectShieldBlockRate"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPerfectShieldBlockRate(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("Delevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDelevel(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MagicFailures"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMagicFailures(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltMobAgroInPeaceZone"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMobAgroInPeaceZone(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltAttackableNpcs"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAttackableNpcs(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AltGameExponentXp"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameExponentXp(Float.parseFloat(pValue))));
		else if (pName.equalsIgnoreCase("AltGameExponentSp"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameExponentSp(Float.parseFloat(pValue))));
		
		else if (pName.equalsIgnoreCase("AltGameFreights"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameFreights(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltGameFreightPrice"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withGameFreightPrice(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltPartyRange"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPartyRange(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AltPartyRange2"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withPartyRange2(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("CraftingEnabled"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCraftingEnabled(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ManagerCrystalCount"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withManagerCrystalCount(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SpBookNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSpBookNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LifeCrystalNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withLifeCrystalNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("EnchantSkillSpBookNeeded"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withEnchantSkillSpBookNeeded(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLoot"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLoot(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootRaid"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootRaid(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootAdena"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootAdena(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AutoLootHerbs"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAutoLootHerbs(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanBeKilledInPeaceZone"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanBeKilledInPeaceZone(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanShop"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanShop(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanUseGK"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanUseGK(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanTeleport"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanTeleport(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanTrade"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanTrade(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltKarmaPlayerCanUseWareHouse"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withKarmaPlayerCanUseWareHouse(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltCastleForDawn"))
			WorldServices.publish(settings -> settings.withSevenSigns(settings.sevenSigns().withCastleForDawn(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltCastleForDusk"))
			WorldServices.publish(settings -> settings.withSevenSigns(settings.sevenSigns().withCastleForDusk(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltFreeTeleporting"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFreeTeleporting(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltSubClassWithoutQuests"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSubClassWithoutQuests(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AltSubclassEverywhere"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withSubclassEverywhere(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MaxSubclass"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxSubclass(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxSubclassLevel"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxSubclassLevel(Byte.parseByte(pValue))));
		else if (pName.equalsIgnoreCase("DwarfRecipeLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withDwarfRecipeLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CommonRecipeLimit"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCommonRecipeLimit(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleShieldRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleShieldRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ClanHallShieldRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withClanHallShieldRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("ApellaArmorsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withApellaArmorsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("OathArmorsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withOathArmorsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CastleLordsCrownRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleLordsCrownRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("CastleCircletsRestriction"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleCircletsRestriction(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AllowManaPotions"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withAllowManaPotions(Boolean.parseBoolean(pValue))));
		
		// PvP settings
		else if (pName.equalsIgnoreCase("MinKarma"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMinKarma(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxKarma"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMaxKarma(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("XPDivider"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withXPDivider(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("BaseKarmaLost"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withBaseKarmaLost(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("CanGMDropEquipment"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withCanGMDropEquipment(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("AwardPKKillPVPPoint"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withAwardPKKillPVPPoint(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("MinimumPKRequiredToDrop"))
			WorldServices.publish(settings -> settings.withPvp(settings.pvp().withMinimumPKRequiredToDrop(Integer.parseInt(pValue))));
		
		else if (pName.equalsIgnoreCase("GlobalChat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withGlobalChat(ChatMode.valueOf(pValue.toUpperCase()))));
		else if (pName.equalsIgnoreCase("TradeChat"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withTradeChat(ChatMode.valueOf(pValue.toUpperCase()))));
		else if (pName.equalsIgnoreCase("GMAdminMenuStyle"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withAdminMenuStyle(pValue)));
		
		
		
		
		
		else if (pName.equalsIgnoreCase("AltFlyingWyvernInSiege"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFlyingWyvernInSiege(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("TimeInADayOfOpenADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeInADayOfOpenADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TimeOfOpeningADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeOfOpeningADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("NurseAntRespawnDelay"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withNurseAntRespawnDelay(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TimeLimitOfInvade"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeLimitOfInvade(Integer.parseInt(pValue))));
		
		// JP fight with Antharas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AppTimeOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withAppTimeOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfAntharas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("OldAntharas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withOldAntharas(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LimitOfWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitOfWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("LimitOfNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitOfNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnStrong"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBehemothOnStrong(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnWeak"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnWeak(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnNormal"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnNormal(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnStrong"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfBomberOnStrong(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		
		// JP fight with Baium Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfBaium"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfBaium(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("LimitUntilSleep"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withLimitUntilSleep(Integer.parseInt(pValue))));
		
		// fight with Frintezza Custom Setting
		else if (pName.equalsIgnoreCase("IntervalOfFrintezzaSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfFrintezzaSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfNextMonsterFrintezza"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfNextMonsterFrintezza(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobsFrintezza"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfMobsFrintezza(Integer.parseInt(pValue))));
		
		// JP fight with Valakas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AppTimeOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withAppTimeOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CapacityOfLairOfValakas"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withCapacityOfLairOfValakas(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withMoveAtRandom(Boolean.parseBoolean(pValue))));
		
		// JP fight with sailren Custom Setting
		else if (pName.equalsIgnoreCase("EnableSinglePlayer"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withEnableSinglePlayer(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("FixIntervalOfSailrenSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withFixIntervalOfSailrenSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("RandomIntervalOfSailrenSpawn"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withRandomIntervalOfSailrenSpawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("IntervalOfNextMonster"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withIntervalOfNextMonster(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobs"))
			WorldServices.publish(settings -> settings.withBoss(settings.boss().withActivityTimeOfMobs(Integer.parseInt(pValue))));
		
		// Siege settings
		else if (pName.equalsIgnoreCase("AttackerMaxClans"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withAttackerMaxClans(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DefenderMaxClans"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withDefenderMaxClans(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("AttackerRespawn"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withAttackerRespawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("DefenderRespawn"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withDefenderRespawn(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CTLossPenalty"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withCTLossPenalty(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("MaxFlags"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withMaxFlags(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SiegeClanMinLevel"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withSiegeClanMinLevel(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("SiegeLength"))
			WorldServices.publish(settings -> settings.withSiege(settings.siege().withSiegeLength(Integer.parseInt(pValue))));
		
		// GM options
		else if (pName.equalsIgnoreCase("GMShowAnnouncerName"))
			WorldServices.publish(settings -> settings.withGm(settings.gm().withShowAnnouncerName(Boolean.parseBoolean(pValue))));
		
		// Options
		else if (pName.equalsIgnoreCase("ShowHTMLGm"))
			WorldServices.publish(settings -> settings.withOptions(settings.options().withShowHTMLGm(Boolean.parseBoolean(pValue))));
		
		else if (pName.equalsIgnoreCase("MaxPersonalFamePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withMaxPersonalFamePoints(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("FortressZoneFameTaskFrequency"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFortressZoneFameTaskFrequency(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("FortressZoneFameAquirePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFortressZoneFameAquirePoints(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleZoneFameTaskFrequency"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleZoneFameTaskFrequency(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("CastleZoneFameAquirePoints"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withCastleZoneFameAquirePoints(Integer.parseInt(pValue))));
		
		else
			return false;
		return true;
	}
	
	// it has no instancies
	protected Config()
	{
	}
	
	/**
	 * To keep compatibility with old loginserver.properties, add db properties
	 * into system properties Spring will use those values later
	 */
	public static void initDBProperties()
	{
		System.setProperty("com.l2jfree.db.driverclass", DATABASE_DRIVER);
		System.setProperty("com.l2jfree.db.urldb", DATABASE_URL);
		System.setProperty("com.l2jfree.db.user", DATABASE_LOGIN);
		System.setProperty("com.l2jfree.db.password", DATABASE_PASSWORD);
		System.setProperty("com.l2jfree.db.maximum.db.connection", Integer.toString(DATABASE_MAX_CONNECTIONS));
	}
}
