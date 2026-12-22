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
import com.l2jfree.util.L2FastSet;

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
	public static int GEODATA;
	public static boolean GEODATA_CELLFINDING;
	public static boolean FORCE_GEODATA;
	
	public static enum CorrectSpawnsZ
	{
		TOWN,
		MONSTER,
		ALL,
		NONE
	}
	
	public static CorrectSpawnsZ GEO_CORRECT_Z; // Enable spawns' z-correction
	public static boolean DEGUG_DOOR_GEODATA;
	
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
			GEODATA = Integer.parseInt(geoSettings.getProperty("GeoData", "0"));
			GEODATA_CELLFINDING = Boolean.parseBoolean(geoSettings.getProperty("CellPathFinding", "False"));
			FORCE_GEODATA = Boolean.parseBoolean(geoSettings.getProperty("ForceGeoData", "True"));
			String correctZ = geoSettings.getProperty("GeoCorrectZ", "ALL");
			GEO_CORRECT_Z = CorrectSpawnsZ.valueOf(correctZ.toUpperCase());
			DEGUG_DOOR_GEODATA = Boolean.parseBoolean(geoSettings.getProperty("DebugDoorGeodata", "False"));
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
	public static int GM_ACCESSLEVEL;
	public static int GM_MIN; // General GM Minimal AccessLevel
	public static int GM_ALTG_MIN_LEVEL; // Minimum privileges level for a GM to do Alt+G
	//	public static int			GM_ANNOUNCE;										// General GM AccessLevel to change announcements
	//	public static int			GM_BAN;											// General GM AccessLevel can /ban /unban
	//	public static int			GM_JAIL;											// General GM AccessLevel can /jail /unjail
	//	public static int			GM_BAN_CHAT;										// General GM AccessLevel can /ban /unban for chat
	//	public static int			GM_CAMERA;
	public static int GM_CREATE_ITEM; // General GM AccessLevel can /create_item and /gmshop
	public static int GM_FREE_SHOP; // General GM AccessLevel can shop for free
	//	public static int			GM_ENCHANT;										// General GM AccessLevel can enchant armor
	//	public static int			GM_DELETE;											// General GM AccessLevel can /delete
	//	public static int			GM_KICK;											// General GM AccessLevel can /kick /disconnect
	//	public static int			GM_MENU;											// General GM AccessLevel for access to GMMenu
	//	public static int			GM_GODMODE;										// General GM AccessLevel to use god mode command
	//	public static int			GM_CHAR_EDIT;										// General GM AccessLevel with character edit rights
	//	public static int			GM_CHAR_EDIT_OTHER;								// General GM AccessLevel with edit rights for other characters
	//	public static int			GM_CHAR_VIEW;										// General GM AccessLevel with character view rights
	public static int GM_CHAR_VIEW_INFO; // General GM AccessLevel with character view rights ALT+G
	public static int GM_CHAR_INVENTORY; // General GM AccessLevel with character view inventory rights ALT+G
	public static int GM_CHAR_CLAN_VIEW; // General GM AccessLevel with character view clan info rights ALT+G
	public static int GM_CHAR_VIEW_QUEST; // General GM AccessLevel with character view quest rights ALT+G
	public static int GM_CHAR_VIEW_SKILL; // General GM AccessLevel with character view skill rights ALT+G
	public static int GM_CHAR_VIEW_WAREHOUSE; // General GM AccessLevel with character warehouse view rights ALT+G
	//	public static int			GM_NPC_EDIT;										// General GM AccessLevel with NPC edit rights
	//	public static int			GM_NPC_VIEW;
	//	public static int			GM_TELEPORT;										// General GM AccessLevel to teleport to any location
	//	public static int			GM_TELEPORT_OTHER;									// General GM AccessLevel to teleport character to any location
	//	public static int			GM_RESTART;										// General GM AccessLevel to restart server
	//	public static int			GM_MONSTERRACE;									// General GM AccessLevel for MonsterRace
	//	public static int			GM_RIDER;											// General GM AccessLevel to ride Wyvern
	public static int GM_ESCAPE; // General GM AccessLevel to unstuck without 5min delay
	public static int GM_FIXED; // General GM AccessLevel to resurect fixed after death
	//	public static int			GM_CREATE_NODES;									// General GM AccessLevel to create Path Nodes
	//	public static int			GM_DOOR;											// General GM AccessLevel to close/open Doors
	//	public static int			GM_RES;											// General GM AccessLevel with Resurrection rights
	public static int GM_PEACEATTACK; // General GM AccessLevel to attack in the peace zone
	//	public static int			GM_HEAL;											// General GM AccessLevel to heal
	//	public static int			GM_IRC;											// General GM AccessLevel to IRC commands
	//	public static int			GM_UNBLOCK;										// General GM AccessLevel to unblock IPs detected as hack IPs
	//	public static int			GM_CACHE;											// General GM AccessLevel to use Cache commands
	//	public static int			GM_TALK_BLOCK;										// General GM AccessLevel to use test&st commands
	//	public static int			GM_TEST;
	//	public static int			GM_INSTANCE;
	public static boolean GM_DISABLE_TRANSACTION; // Disable transaction on AccessLevel
	public static int GM_TRANSACTION_MIN;
	public static int GM_TRANSACTION_MAX;
	public static int GM_CAN_GIVE_DAMAGE; // Minimum level to allow a GM giving damage
	public static int GM_DONT_TAKE_EXPSP; // Minimum level to don't give Exp/Sp in party
	public static int GM_DONT_TAKE_AGGRO; // Minimum level to don't take aggro
	public static boolean GM_NAME_COLOR_ENABLED; // GM name color
	public static boolean GM_TITLE_COLOR_ENABLED;
	public static int GM_NAME_COLOR;
	public static int GM_TITLE_COLOR;
	public static int ADMIN_NAME_COLOR;
	public static int ADMIN_TITLE_COLOR;
	public static boolean SHOW_GM_LOGIN; // GM Announce at login
	//	public static boolean		HIDE_GM_STATUS;
	public static boolean GM_STARTUP_INVISIBLE;
	public static boolean GM_STARTUP_SILENCE;
	public static boolean GM_STARTUP_AUTO_LIST;
	public static String GM_ADMIN_MENU_STYLE;
	public static int STANDARD_RESPAWN_DELAY; // Standard Respawn Delay
	public static boolean GM_HERO_AURA; // Place an aura around the GM ?
	public static boolean GM_STARTUP_INVULNERABLE; // Set the GM invulnerable at startup ?
	public static boolean GM_ANNOUNCER_NAME;
	public static boolean GM_ITEM_RESTRICTION;
	public static boolean GM_SKILL_RESTRICTION;
	public static boolean GM_TRADE_RESTRICTED_ITEMS;
	public static boolean GM_RESTART_FIGHTING;
	public static boolean GM_ALLOW_CHAT_INVISIBLE;
	public static boolean GM_NAME_HAS_BRACELETS;
	public static boolean GM_EVERYBODY_HAS_ADMIN_RIGHTS;
	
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
			GM_ACCESSLEVEL = Integer.parseInt(gmSettings.getProperty("GMAccessLevel", "100"));
			GM_MIN = Integer.parseInt(gmSettings.getProperty("GMMinLevel", "100"));
			GM_ALTG_MIN_LEVEL = Integer.parseInt(gmSettings.getProperty("GMCanAltG", "100"));
			GM_CREATE_ITEM = Integer.parseInt(gmSettings.getProperty("GMCanShop", "100"));
			GM_FREE_SHOP = Integer.parseInt(gmSettings.getProperty("GMCanBuyFree", "100"));
			GM_CHAR_VIEW_INFO = Integer.parseInt(gmSettings.getProperty("GMViewCharacterInfo", "100"));
			GM_CHAR_INVENTORY = Integer.parseInt(gmSettings.getProperty("GMViewItemList", "100"));
			GM_CHAR_CLAN_VIEW = Integer.parseInt(gmSettings.getProperty("GMViewClanInfo", "100"));
			GM_CHAR_VIEW_QUEST = Integer.parseInt(gmSettings.getProperty("GMViewQuestList", "100"));
			GM_CHAR_VIEW_SKILL = Integer.parseInt(gmSettings.getProperty("GMViewSkillInfo", "100"));
			GM_CHAR_VIEW_WAREHOUSE = Integer.parseInt(gmSettings.getProperty("GMViewWarehouseWithdrawList", "100"));
			GM_ESCAPE = Integer.parseInt(gmSettings.getProperty("GMFastUnstuck", "100"));
			GM_FIXED = Integer.parseInt(gmSettings.getProperty("GMResurectFixed", "100"));
			GM_PEACEATTACK = Integer.parseInt(gmSettings.getProperty("GMPeaceAttack", "100"));
			GM_STARTUP_AUTO_LIST = Boolean.parseBoolean(gmSettings.getProperty("GMStartupAutoList", "True"));
			GM_ADMIN_MENU_STYLE = gmSettings.getProperty("GMAdminMenuStyle", "modern");
			GM_HERO_AURA = Boolean.parseBoolean(gmSettings.getProperty("GMHeroAura", "True"));
			GM_STARTUP_INVULNERABLE = Boolean.parseBoolean(gmSettings.getProperty("GMStartupInvulnerable", "True"));
			STANDARD_RESPAWN_DELAY = Integer.parseInt(gmSettings.getProperty("StandardRespawnDelay", "0"));
			GM_ANNOUNCER_NAME = Boolean.parseBoolean(gmSettings.getProperty("GMShowAnnouncerName", "false"));
			
			String gmTrans = gmSettings.getProperty("GMDisableTransaction", "False");
			
			if (!gmTrans.trim().equalsIgnoreCase("false"))
			{
				String[] params = gmTrans.trim().split(",");
				GM_DISABLE_TRANSACTION = true;
				GM_TRANSACTION_MIN = Integer.parseInt(params[0].trim());
				GM_TRANSACTION_MAX = Integer.parseInt(params[1].trim());
			}
			else
			{
				GM_DISABLE_TRANSACTION = false;
			}
			GM_CAN_GIVE_DAMAGE = Integer.parseInt(gmSettings.getProperty("GMCanGiveDamage", "90"));
			GM_DONT_TAKE_AGGRO = Integer.parseInt(gmSettings.getProperty("GMDontTakeAggro", "90"));
			GM_DONT_TAKE_EXPSP = Integer.parseInt(gmSettings.getProperty("GMDontGiveExpSp", "90"));
			
			GM_NAME_COLOR_ENABLED = Boolean.parseBoolean(gmSettings.getProperty("GMNameColorEnabled", "True"));
			GM_TITLE_COLOR_ENABLED = Boolean.parseBoolean(gmSettings.getProperty("GMTitleColorEnabled", "True"));
			GM_NAME_COLOR = Integer.decode("0x" + gmSettings.getProperty("GMNameColor", "00FF00"));
			GM_TITLE_COLOR = Integer.decode("0x" + gmSettings.getProperty("GMTitleColor", "00FF00"));
			ADMIN_NAME_COLOR = Integer.decode("0x" + gmSettings.getProperty("AdminNameColor", "00FF00"));
			ADMIN_TITLE_COLOR = Integer.decode("0x" + gmSettings.getProperty("AdminTitleColor", "00FF00"));
			SHOW_GM_LOGIN = Boolean.parseBoolean(gmSettings.getProperty("ShowGMLogin", "false"));
			GM_STARTUP_INVISIBLE = Boolean.parseBoolean(gmSettings.getProperty("GMStartupInvisible", "True"));
			GM_STARTUP_SILENCE = Boolean.parseBoolean(gmSettings.getProperty("GMStartupSilence", "True"));
			
			GM_ITEM_RESTRICTION = Boolean.parseBoolean(gmSettings.getProperty("GMItemRestriction", "True"));
			GM_SKILL_RESTRICTION = Boolean.parseBoolean(gmSettings.getProperty("GMSkillRestriction", "True"));
			GM_TRADE_RESTRICTED_ITEMS = Boolean.parseBoolean(gmSettings.getProperty("GMTradeRestrictedItems", "False"));
			GM_RESTART_FIGHTING = Boolean.parseBoolean(gmSettings.getProperty("GMRestartFighting", "False"));
			GM_ALLOW_CHAT_INVISIBLE = Boolean.parseBoolean(gmSettings.getProperty("GMChatInvisible", "False"));
			
			GM_NAME_HAS_BRACELETS = Boolean.parseBoolean(gmSettings.getProperty("GmBracelets", "true"));
			
			GM_EVERYBODY_HAS_ADMIN_RIGHTS =
					Boolean.parseBoolean(gmSettings.getProperty("EverybodyHasAdminRights", "false"));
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
	
	public static int SIEGE_MAX_ATTACKER;
	public static int SIEGE_MAX_DEFENDER;
	public static int SIEGE_RESPAWN_DELAY_ATTACKER;
	public static int SIEGE_RESPAWN_DELAY_DEFENDER;
	
	public static int SIEGE_CT_LOSS_PENALTY;
	public static int SIEGE_FLAG_MAX_COUNT;
	public static int SIEGE_CLAN_MIN_LEVEL;
	public static int SIEGE_LENGTH_MINUTES;
	
	public static boolean SIEGE_ONLY_REGISTERED;
	public static boolean SIEGE_GATE_CONTROL;
	public static boolean USE_MISSING_CCH_MESSAGES;
	
	public static int GLUDIO_MAX_MERCENARIES;
	public static int DION_MAX_MERCENARIES;
	public static int GIRAN_MAX_MERCENARIES;
	public static int OREN_MAX_MERCENARIES;
	public static int ADEN_MAX_MERCENARIES;
	public static int INNADRIL_MAX_MERCENARIES;
	public static int GODDARD_MAX_MERCENARIES;
	public static int RUNE_MAX_MERCENARIES;
	public static int SCHUTTGART_MAX_MERCENARIES;
	
	public static final Set<String> CL_SET_SIEGE_TIME_LIST = new L2FastSet<String>();
	public static final Set<Integer> SIEGE_HOUR_LIST_MORNING = new L2FastSet<Integer>();
	public static final Set<Integer> SIEGE_HOUR_LIST_AFTERNOON = new L2FastSet<Integer>();
	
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
			SIEGE_MAX_ATTACKER = Integer.parseInt(siegeSettings.getProperty("AttackerMaxClans", "500"));
			SIEGE_MAX_DEFENDER = Integer.parseInt(siegeSettings.getProperty("DefenderMaxClans", "500"));
			SIEGE_RESPAWN_DELAY_ATTACKER = Integer.parseInt(siegeSettings.getProperty("AttackerRespawn", "0"));
			SIEGE_RESPAWN_DELAY_DEFENDER = Integer.parseInt(siegeSettings.getProperty("DefenderRespawn", "30000"));
			
			SIEGE_CT_LOSS_PENALTY = Integer.parseInt(siegeSettings.getProperty("CTLossPenalty", "60000"));
			SIEGE_FLAG_MAX_COUNT = Integer.parseInt(siegeSettings.getProperty("MaxFlags", "1"));
			SIEGE_CLAN_MIN_LEVEL = Integer.parseInt(siegeSettings.getProperty("SiegeClanMinLevel", "5"));
			SIEGE_LENGTH_MINUTES = Integer.parseInt(siegeSettings.getProperty("SiegeLength", "120"));
			
			SIEGE_ONLY_REGISTERED = Boolean.parseBoolean(siegeSettings.getProperty("OnlyRegistered", "true"));
			SIEGE_GATE_CONTROL = Boolean.parseBoolean(siegeSettings.getProperty("AllowGateControl", "false"));
			USE_MISSING_CCH_MESSAGES = Boolean.parseBoolean(siegeSettings.getProperty("ClanHallSiegeSysMsgs", "false"));
			
			GLUDIO_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("GludioMaxMercenaries", "100"));
			DION_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("DionMaxMercenaries", "150"));
			GIRAN_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("GiranMaxMercenaries", "200"));
			OREN_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("OrenMaxMercenaries", "300"));
			ADEN_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("AdenMaxMercenaries", "400"));
			INNADRIL_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("InnadrilMaxMercenaries", "400"));
			GODDARD_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("GoddardMaxMercenaries", "400"));
			RUNE_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("RuneMaxMercenaries", "400"));
			SCHUTTGART_MAX_MERCENARIES = Integer.parseInt(siegeSettings.getProperty("SchuttgartMaxMercenaries", "400"));
			
			CL_SET_SIEGE_TIME_LIST.clear();
			SIEGE_HOUR_LIST_MORNING.clear();
			SIEGE_HOUR_LIST_AFTERNOON.clear();
			String[] sstl = siegeSettings.getProperty("CLSetSiegeTimeList", "").split(",");
			if (sstl.length != 0)
			{
				boolean isHour = false;
				for (String st : sstl)
				{
					if (st.equalsIgnoreCase("day") || st.equalsIgnoreCase("hour") || st.equalsIgnoreCase("minute"))
					{
						if (st.equalsIgnoreCase("hour"))
							isHour = true;
						CL_SET_SIEGE_TIME_LIST.add(st.toLowerCase());
					}
					else
					{
						_log.warn("[CLSetSiegeTimeList]: invalid config property -> CLSetSiegeTimeList \""
								+ st + "\"");
					}
				}
				if (isHour)
				{
					String[] shl = siegeSettings.getProperty("SiegeHourList", "").split(",");
					for (String st : shl)
					{
						if (!st.equalsIgnoreCase(""))
						{
							int val = Integer.valueOf(st);
							if (val > 23 || val < 0)
								_log.warn("[SiegeHourList]: invalid config property -> SiegeHourList \"" + st
										+ "\"");
							else if (val < 12)
								SIEGE_HOUR_LIST_MORNING.add(val);
							else
							{
								val -= 12;
								SIEGE_HOUR_LIST_AFTERNOON.add(val);
							}
						}
					}
					if (Config.SIEGE_HOUR_LIST_AFTERNOON.isEmpty() && Config.SIEGE_HOUR_LIST_AFTERNOON.isEmpty())
					{
						_log.warn("[SiegeHourList]: invalid config property -> SiegeHourList is empty");
						CL_SET_SIEGE_TIME_LIST.remove("hour");
					}
				}
			}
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
				
				int accessLevel = GM_ACCESSLEVEL;
				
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
	public static int NURSEANT_RESPAWN_DELAY;
	
	/*****************************************
	 * Antharas CONFIG *
	 *****************************************/
	public static int FWA_FIXINTERVALOFANTHARAS;
	public static int FWA_RANDOMINTERVALOFANTHARAS;
	public static int FWA_APPTIMEOFANTHARAS;
	public static int FWA_ACTIVITYTIMEOFANTHARAS;
	public static boolean FWA_OLDANTHARAS;
	public static int FWA_LIMITOFWEAK;
	public static int FWA_LIMITOFNORMAL;
	public static int FWA_INTERVALOFBEHEMOTHONWEAK;
	public static int FWA_INTERVALOFBEHEMOTHONNORMAL;
	public static int FWA_INTERVALOFBEHEMOTHONSTRONG;
	public static int FWA_INTERVALOFBOMBERONWEAK;
	public static int FWA_INTERVALOFBOMBERONNORMAL;
	public static int FWA_INTERVALOFBOMBERONSTRONG;
	public static boolean FWA_MOVEATRANDOM;
	
	/******************************************
	 * Baium CONFIG *
	 ******************************************/
	public static int FWB_FIXINTERVALOFBAIUM;
	public static int FWB_RANDOMINTERVALOFBAIUM;
	public static int FWB_ACTIVITYTIMEOFBAIUM;
	public static boolean FWB_MOVEATRANDOM;
	public static int FWB_LIMITUNTILSLEEP;
	
	/******************************************
	 * Valakas CONFIG *
	 ******************************************/
	public static int FWV_FIXINTERVALOFVALAKAS;
	public static int FWV_RANDOMINTERVALOFVALAKAS;
	public static int FWV_APPTIMEOFVALAKAS;
	public static int FWV_ACTIVITYTIMEOFVALAKAS;
	public static int FWV_CAPACITYOFLAIR;
	public static boolean FWV_MOVEATRANDOM;
	
	/*******************************************
	 * Baylor CONFIG *
	 *******************************************/
	public static boolean FWBA_ENABLESINGLEPLAYER;
	public static int FWBA_FIXINTERVALOFBAYLORSPAWN;
	public static int FWBA_RANDOMINTERVALOFBAYLORSPAWN;
	public static int FWBA_INTERVALOFNEXTMONSTER;
	public static int FWBA_ACTIVITYTIMEOFMOBS;
	
	/*******************************************
	 * Frintezza CONFIG *
	 *******************************************/
	public static int FWF_INTERVALOFNEXTMONSTER;
	public static int FWF_INTERVALOFFRINTEZZA;
	public static int FWF_ACTIVITYTIMEOFFRINTEZZA;
	
	/*******************************************
	 * Sailren CONFIG *
	 *******************************************/
	public static boolean FWS_ENABLESINGLEPLAYER;
	public static int FWS_FIXINTERVALOFSAILRENSPAWN;
	public static int FWS_RANDOMINTERVALOFSAILRENSPAWN;
	public static int FWS_INTERVALOFNEXTMONSTER;
	public static int FWS_ACTIVITYTIMEOFMOBS;
	
	/*******************************************
	 * High Priestess van Halter CONFIG *
	 *******************************************/
	public static int HPH_FIXINTERVALOFHALTER;
	public static int HPH_RANDOMINTERVALOFHALTER;
	public static int HPH_APPTIMEOFHALTER;
	public static int HPH_ACTIVITYTIMEOFHALTER;
	public static int HPH_FIGHTTIMEOFHALTER;
	public static int HPH_CALLROYALGUARDHELPERCOUNT;
	public static int HPH_CALLROYALGUARDHELPERINTERVAL;
	public static int HPH_INTERVALOFDOOROFALTER;
	public static int HPH_TIMEOFLOCKUPDOOROFALTAR;
	
	/***************************************************************************
	 * JP Attack Last Imperial Tomb Custom CONFIG *
	 **************************************************************************/
	public static int LIT_REGISTRATION_TIME;
	public static int LIT_MIN_PARTY_CNT;
	public static int LIT_MAX_PARTY_CNT;
	public static int LIT_MIN_PLAYER_CNT;
	public static int LIT_MAX_PLAYER_CNT;
	public static int LIT_TIME_LIMIT;
	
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
			// Queen Ant
			NURSEANT_RESPAWN_DELAY = Integer.parseInt(bossSettings.getProperty("NurseAntRespawnDelay", "15"));
			if (NURSEANT_RESPAWN_DELAY < 15)
				NURSEANT_RESPAWN_DELAY = 15;
			else if (NURSEANT_RESPAWN_DELAY > 120)
				NURSEANT_RESPAWN_DELAY = 120;
			NURSEANT_RESPAWN_DELAY = NURSEANT_RESPAWN_DELAY * 1000;
			
			// antharas
			FWA_FIXINTERVALOFANTHARAS = Integer.parseInt(bossSettings.getProperty("FixIntervalOfAntharas", "11520"));
			if (FWA_FIXINTERVALOFANTHARAS < 5 || FWA_FIXINTERVALOFANTHARAS > 20160)
				FWA_FIXINTERVALOFANTHARAS = 11520;
			FWA_FIXINTERVALOFANTHARAS *= 60000;
			
			FWA_RANDOMINTERVALOFANTHARAS =
					Integer.parseInt(bossSettings.getProperty("RandomIntervalOfAntharas", "8640"));
			if (FWA_RANDOMINTERVALOFANTHARAS < 5 || FWA_RANDOMINTERVALOFANTHARAS > 20160)
				FWA_RANDOMINTERVALOFANTHARAS = 8640;
			FWA_RANDOMINTERVALOFANTHARAS *= 60000;
			
			FWA_APPTIMEOFANTHARAS = Integer.parseInt(bossSettings.getProperty("AppTimeOfAntharas", "10"));
			if (FWA_APPTIMEOFANTHARAS < 5 || FWA_APPTIMEOFANTHARAS > 60)
				FWA_APPTIMEOFANTHARAS = 10;
			FWA_APPTIMEOFANTHARAS *= 60000;
			
			FWA_ACTIVITYTIMEOFANTHARAS = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfAntharas", "120"));
			if (FWA_ACTIVITYTIMEOFANTHARAS < 120 || FWA_ACTIVITYTIMEOFANTHARAS > 720)
				FWA_ACTIVITYTIMEOFANTHARAS = 120;
			FWA_ACTIVITYTIMEOFANTHARAS *= 60000;
			
			FWA_OLDANTHARAS = Boolean.parseBoolean(bossSettings.getProperty("OldAntharas", "False"));
			FWA_LIMITOFWEAK = Integer.parseInt(bossSettings.getProperty("LimitOfWeak", "299"));
			
			FWA_LIMITOFNORMAL = Integer.parseInt(bossSettings.getProperty("LimitOfNormal", "399"));
			if (FWA_LIMITOFWEAK >= FWA_LIMITOFNORMAL)
				FWA_LIMITOFNORMAL = FWA_LIMITOFWEAK + 1;
			
			FWA_INTERVALOFBEHEMOTHONWEAK = Integer.parseInt(bossSettings.getProperty("IntervalOfBehemothOnWeak", "8"));
			if (FWA_INTERVALOFBEHEMOTHONWEAK < 1 || FWA_INTERVALOFBEHEMOTHONWEAK > 10)
				FWA_INTERVALOFBEHEMOTHONWEAK = 8;
			FWA_INTERVALOFBEHEMOTHONWEAK *= 60000;
			
			FWA_INTERVALOFBEHEMOTHONNORMAL =
					Integer.parseInt(bossSettings.getProperty("IntervalOfBehemothOnNormal", "5"));
			if (FWA_INTERVALOFBEHEMOTHONNORMAL < 1 || FWA_INTERVALOFBEHEMOTHONNORMAL > 10)
				FWA_INTERVALOFBEHEMOTHONNORMAL = 5;
			FWA_INTERVALOFBEHEMOTHONNORMAL *= 60000;
			
			FWA_INTERVALOFBEHEMOTHONSTRONG =
					Integer.parseInt(bossSettings.getProperty("IntervalOfBehemothOnStrong", "3"));
			if (FWA_INTERVALOFBEHEMOTHONSTRONG < 1 || FWA_INTERVALOFBEHEMOTHONSTRONG > 10)
				FWA_INTERVALOFBEHEMOTHONSTRONG = 3;
			FWA_INTERVALOFBEHEMOTHONSTRONG *= 60000;
			
			FWA_INTERVALOFBOMBERONWEAK = Integer.parseInt(bossSettings.getProperty("IntervalOfBomberOnWeak", "6"));
			if (FWA_INTERVALOFBOMBERONWEAK < 1 || FWA_INTERVALOFBOMBERONWEAK > 10)
				FWA_INTERVALOFBOMBERONWEAK = 6;
			FWA_INTERVALOFBOMBERONWEAK *= 60000;
			
			FWA_INTERVALOFBOMBERONNORMAL = Integer.parseInt(bossSettings.getProperty("IntervalOfBomberOnNormal", "4"));
			if (FWA_INTERVALOFBOMBERONNORMAL < 1 || FWA_INTERVALOFBOMBERONNORMAL > 10)
				FWA_INTERVALOFBOMBERONNORMAL = 4;
			FWA_INTERVALOFBOMBERONNORMAL *= 60000;
			
			FWA_INTERVALOFBOMBERONSTRONG = Integer.parseInt(bossSettings.getProperty("IntervalOfBomberOnStrong", "3"));
			if (FWA_INTERVALOFBOMBERONSTRONG < 1 || FWA_INTERVALOFBOMBERONSTRONG > 10)
				FWA_INTERVALOFBOMBERONSTRONG = 3;
			FWA_INTERVALOFBOMBERONSTRONG *= 60000;
			
			FWA_MOVEATRANDOM = Boolean.parseBoolean(bossSettings.getProperty("MoveAtRandom", "True"));
			
			//baium
			FWB_FIXINTERVALOFBAIUM = Integer.parseInt(bossSettings.getProperty("FixIntervalOfBaium", "7200"));
			if (FWB_FIXINTERVALOFBAIUM < 5 || FWB_FIXINTERVALOFBAIUM > 12960)
				FWB_FIXINTERVALOFBAIUM = 7200;
			FWB_FIXINTERVALOFBAIUM *= 60000;
			
			FWB_RANDOMINTERVALOFBAIUM = Integer.parseInt(bossSettings.getProperty("RandomIntervalOfBaium", "5760"));
			if (FWB_RANDOMINTERVALOFBAIUM < 5 || FWB_RANDOMINTERVALOFBAIUM > 12960)
				FWB_RANDOMINTERVALOFBAIUM = 5760;
			FWB_RANDOMINTERVALOFBAIUM *= 60000;
			
			FWB_ACTIVITYTIMEOFBAIUM = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfBaium", "120"));
			if (FWB_ACTIVITYTIMEOFBAIUM < 120 || FWB_ACTIVITYTIMEOFBAIUM > 720)
				FWB_ACTIVITYTIMEOFBAIUM = 120;
			FWB_ACTIVITYTIMEOFBAIUM *= 60000;
			
			FWB_MOVEATRANDOM = Boolean.parseBoolean(bossSettings.getProperty("MoveAtRandom", "True"));
			FWB_LIMITUNTILSLEEP = Integer.parseInt(bossSettings.getProperty("LimitUntilSleep", "30"));
			if (FWB_LIMITUNTILSLEEP < 30 || FWB_LIMITUNTILSLEEP > 90)
				FWB_LIMITUNTILSLEEP = 30;
			FWB_LIMITUNTILSLEEP *= 60000;
			
			//baylor
			FWBA_ENABLESINGLEPLAYER =
					Boolean.parseBoolean(bossSettings.getProperty("EnableSinglePlayerBaylor", "False"));
			
			FWBA_FIXINTERVALOFBAYLORSPAWN =
					Integer.parseInt(bossSettings.getProperty("FixIntervalOfBaylorSpawn", "1440"));
			if (FWBA_FIXINTERVALOFBAYLORSPAWN < 5 || FWBA_FIXINTERVALOFBAYLORSPAWN > 2880)
				FWBA_FIXINTERVALOFBAYLORSPAWN = 1440;
			FWBA_FIXINTERVALOFBAYLORSPAWN *= 60000;
			
			FWBA_RANDOMINTERVALOFBAYLORSPAWN =
					Integer.parseInt(bossSettings.getProperty("RandomIntervalOfBaylorSpawn", "1440"));
			if (FWBA_RANDOMINTERVALOFBAYLORSPAWN < 5 || FWBA_RANDOMINTERVALOFBAYLORSPAWN > 2880)
				FWBA_RANDOMINTERVALOFBAYLORSPAWN = 1440;
			FWBA_RANDOMINTERVALOFBAYLORSPAWN *= 60000;
			
			FWBA_INTERVALOFNEXTMONSTER = Integer.parseInt(bossSettings.getProperty("IntervalOfNextMonsterBaylor", "1"));
			if (FWBA_INTERVALOFNEXTMONSTER < 1 || FWBA_INTERVALOFNEXTMONSTER > 10)
				FWBA_INTERVALOFNEXTMONSTER = 1;
			FWBA_INTERVALOFNEXTMONSTER *= 60000;
			
			FWBA_ACTIVITYTIMEOFMOBS = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfMobsBaylor", "120"));
			if (FWBA_ACTIVITYTIMEOFMOBS < 1 || FWBA_ACTIVITYTIMEOFMOBS > 120)
				FWS_ACTIVITYTIMEOFMOBS = 120;
			FWBA_ACTIVITYTIMEOFMOBS *= 60000;
			
			//Frintezza
			FWF_INTERVALOFFRINTEZZA = Integer.parseInt(bossSettings.getProperty("IntervalOfFrintezzaSpawn", "1440"));
			if (FWF_INTERVALOFFRINTEZZA < 5 || FWF_INTERVALOFFRINTEZZA > 5760)
				FWF_INTERVALOFFRINTEZZA = 1440;
			FWF_INTERVALOFFRINTEZZA *= 60000;
			
			FWF_INTERVALOFNEXTMONSTER =
					Integer.parseInt(bossSettings.getProperty("IntervalOfNextMonsterFrintezza", "1"));
			if (FWF_INTERVALOFNEXTMONSTER < 1 || FWF_INTERVALOFNEXTMONSTER > 10)
				FWF_INTERVALOFNEXTMONSTER = 1;
			FWF_INTERVALOFNEXTMONSTER *= 60000;
			
			FWF_ACTIVITYTIMEOFFRINTEZZA =
					Integer.parseInt(bossSettings.getProperty("ActivityTimeOfMobsFrintezza", "120"));
			if (FWF_ACTIVITYTIMEOFFRINTEZZA < 120 || FWF_ACTIVITYTIMEOFFRINTEZZA > 240)
				FWF_ACTIVITYTIMEOFFRINTEZZA = 120;
			FWF_ACTIVITYTIMEOFFRINTEZZA *= 60000;
			
			//sailren
			FWS_ENABLESINGLEPLAYER = Boolean.parseBoolean(bossSettings.getProperty("EnableSinglePlayer", "False"));
			
			FWS_FIXINTERVALOFSAILRENSPAWN =
					Integer.parseInt(bossSettings.getProperty("FixIntervalOfSailrenSpawn", "1440"));
			if (FWS_FIXINTERVALOFSAILRENSPAWN < 5 || FWS_FIXINTERVALOFSAILRENSPAWN > 2880)
				FWS_FIXINTERVALOFSAILRENSPAWN = 1440;
			FWS_FIXINTERVALOFSAILRENSPAWN *= 60000;
			
			FWS_RANDOMINTERVALOFSAILRENSPAWN =
					Integer.parseInt(bossSettings.getProperty("RandomIntervalOfSailrenSpawn", "1440"));
			if (FWS_RANDOMINTERVALOFSAILRENSPAWN < 5 || FWS_RANDOMINTERVALOFSAILRENSPAWN > 2880)
				FWS_RANDOMINTERVALOFSAILRENSPAWN = 1440;
			FWS_RANDOMINTERVALOFSAILRENSPAWN *= 60000;
			
			FWS_INTERVALOFNEXTMONSTER = Integer.parseInt(bossSettings.getProperty("IntervalOfNextMonster", "1"));
			if (FWS_INTERVALOFNEXTMONSTER < 1 || FWS_INTERVALOFNEXTMONSTER > 10)
				FWS_INTERVALOFNEXTMONSTER = 1;
			FWS_INTERVALOFNEXTMONSTER *= 60000;
			
			FWS_ACTIVITYTIMEOFMOBS = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfMobs", "120"));
			if (FWS_ACTIVITYTIMEOFMOBS < 1 || FWS_ACTIVITYTIMEOFMOBS > 120)
				FWS_ACTIVITYTIMEOFMOBS = 120;
			FWS_ACTIVITYTIMEOFMOBS *= 60000;
			
			//valakas
			FWV_FIXINTERVALOFVALAKAS = Integer.parseInt(bossSettings.getProperty("FixIntervalOfValakas", "11520"));
			if (FWV_FIXINTERVALOFVALAKAS < 5 || FWV_FIXINTERVALOFVALAKAS > 20160)
				FWV_FIXINTERVALOFVALAKAS = 11520;
			FWV_FIXINTERVALOFVALAKAS *= 60000;
			
			FWV_RANDOMINTERVALOFVALAKAS = Integer.parseInt(bossSettings.getProperty("RandomIntervalOfValakas", "8640"));
			if (FWV_RANDOMINTERVALOFVALAKAS < 5 || FWV_RANDOMINTERVALOFVALAKAS > 20160)
				FWV_RANDOMINTERVALOFVALAKAS = 8640;
			FWV_RANDOMINTERVALOFVALAKAS *= 60000;
			
			FWV_APPTIMEOFVALAKAS = Integer.parseInt(bossSettings.getProperty("AppTimeOfValakas", "20"));
			if (FWV_APPTIMEOFVALAKAS < 5 || FWV_APPTIMEOFVALAKAS > 60)
				FWV_APPTIMEOFVALAKAS = 10;
			FWV_APPTIMEOFVALAKAS *= 60000;
			
			FWV_ACTIVITYTIMEOFVALAKAS = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfValakas", "120"));
			if (FWV_ACTIVITYTIMEOFVALAKAS < 120 || FWV_ACTIVITYTIMEOFVALAKAS > 720)
				FWV_ACTIVITYTIMEOFVALAKAS = 120;
			FWV_ACTIVITYTIMEOFVALAKAS *= 60000;
			
			FWV_CAPACITYOFLAIR = Integer.parseInt(bossSettings.getProperty("CapacityOfLairOfValakas", "200"));
			FWV_MOVEATRANDOM = Boolean.parseBoolean(bossSettings.getProperty("MoveAtRandom", "True"));
			
			//High Priestess van Halter
			HPH_FIXINTERVALOFHALTER = Integer.parseInt(bossSettings.getProperty("FixIntervalOfHalter", "172800"));
			
			if (HPH_FIXINTERVALOFHALTER < 300 || HPH_FIXINTERVALOFHALTER > 864000)
				HPH_FIXINTERVALOFHALTER = 172800;
			HPH_FIXINTERVALOFHALTER *= 6000;
			
			HPH_RANDOMINTERVALOFHALTER = Integer.parseInt(bossSettings.getProperty("RandomIntervalOfHalter", "86400"));
			if (HPH_RANDOMINTERVALOFHALTER < 300 || HPH_RANDOMINTERVALOFHALTER > 864000)
				HPH_RANDOMINTERVALOFHALTER = 86400;
			HPH_RANDOMINTERVALOFHALTER *= 6000;
			
			HPH_APPTIMEOFHALTER = Integer.parseInt(bossSettings.getProperty("AppTimeOfHalter", "20"));
			if (HPH_APPTIMEOFHALTER < 5 || HPH_APPTIMEOFHALTER > 60)
				HPH_APPTIMEOFHALTER = 20;
			HPH_APPTIMEOFHALTER *= 6000;
			
			HPH_ACTIVITYTIMEOFHALTER = Integer.parseInt(bossSettings.getProperty("ActivityTimeOfHalter", "21600"));
			if (HPH_ACTIVITYTIMEOFHALTER < 7200 || HPH_ACTIVITYTIMEOFHALTER > 86400)
				HPH_ACTIVITYTIMEOFHALTER = 21600;
			HPH_ACTIVITYTIMEOFHALTER *= 1000;
			
			HPH_FIGHTTIMEOFHALTER = Integer.parseInt(bossSettings.getProperty("FightTimeOfHalter", "7200"));
			if (HPH_FIGHTTIMEOFHALTER < 7200 || HPH_FIGHTTIMEOFHALTER > 21600)
				HPH_FIGHTTIMEOFHALTER = 7200;
			HPH_FIGHTTIMEOFHALTER *= 6000;
			
			HPH_CALLROYALGUARDHELPERCOUNT =
					Integer.parseInt(bossSettings.getProperty("CallRoyalGuardHelperCount", "6"));
			if (HPH_CALLROYALGUARDHELPERCOUNT < 1 || HPH_CALLROYALGUARDHELPERCOUNT > 6)
				HPH_CALLROYALGUARDHELPERCOUNT = 6;
			
			HPH_CALLROYALGUARDHELPERINTERVAL =
					Integer.parseInt(bossSettings.getProperty("CallRoyalGuardHelperInterval", "10"));
			if (HPH_CALLROYALGUARDHELPERINTERVAL < 1 || HPH_CALLROYALGUARDHELPERINTERVAL > 60)
				HPH_CALLROYALGUARDHELPERINTERVAL = 10;
			HPH_CALLROYALGUARDHELPERINTERVAL *= 6000;
			
			HPH_INTERVALOFDOOROFALTER = Integer.parseInt(bossSettings.getProperty("IntervalOfDoorOfAlter", "5400"));
			if (HPH_INTERVALOFDOOROFALTER < 60 || HPH_INTERVALOFDOOROFALTER > 5400)
				HPH_INTERVALOFDOOROFALTER = 5400;
			HPH_INTERVALOFDOOROFALTER *= 6000;
			
			HPH_TIMEOFLOCKUPDOOROFALTAR = Integer.parseInt(bossSettings.getProperty("TimeOfLockUpDoorOfAltar", "180"));
			if (HPH_TIMEOFLOCKUPDOOROFALTAR < 60 || HPH_TIMEOFLOCKUPDOOROFALTAR > 600)
				HPH_TIMEOFLOCKUPDOOROFALTAR = 180;
			HPH_TIMEOFLOCKUPDOOROFALTAR *= 6000;
			
			// Last imperial tomb
			WorldServices.publish(settings -> settings.withLastImperialTomb(LastImperialTombSettings.from(bossSettings)));
			LIT_REGISTRATION_TIME = Integer.parseInt(bossSettings.getProperty("RegistrationTime", "10"));
			LIT_MIN_PARTY_CNT = Integer.parseInt(bossSettings.getProperty("MinPartyCount", "4"));
			LIT_MAX_PARTY_CNT = Integer.parseInt(bossSettings.getProperty("MaxPartyCount", "5"));
			LIT_MIN_PLAYER_CNT = Integer.parseInt(bossSettings.getProperty("MinPlayerCount", "7"));
			LIT_MAX_PLAYER_CNT = Integer.parseInt(bossSettings.getProperty("MaxPlayerCount", "45"));
			LIT_TIME_LIMIT = Integer.parseInt(bossSettings.getProperty("TimeLimit", "35"));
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
			SHOW_GM_LOGIN = Boolean.parseBoolean(pValue);
		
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
			GM_ADMIN_MENU_STYLE = pValue;
		
		
		
		
		
		else if (pName.equalsIgnoreCase("AltFlyingWyvernInSiege"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withFlyingWyvernInSiege(Boolean.parseBoolean(pValue))));
		else if (pName.equalsIgnoreCase("TimeInADayOfOpenADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeInADayOfOpenADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("TimeOfOpeningADoor"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeOfOpeningADoor(Integer.parseInt(pValue))));
		else if (pName.equalsIgnoreCase("NurseAntRespawnDelay"))
			NURSEANT_RESPAWN_DELAY = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("TimeLimitOfInvade"))
			WorldServices.publish(settings -> settings.withAlt(settings.alt().withTimeLimitOfInvade(Integer.parseInt(pValue))));
		
		// JP fight with Antharas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfAntharas"))
			FWA_FIXINTERVALOFANTHARAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("RandomIntervalOfAntharas"))
			FWA_RANDOMINTERVALOFANTHARAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("AppTimeOfAntharas"))
			FWA_APPTIMEOFANTHARAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("ActivityTimeOfAntharas"))
			FWA_ACTIVITYTIMEOFANTHARAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("OldAntharas"))
			FWA_OLDANTHARAS = Boolean.parseBoolean(pValue);
		else if (pName.equalsIgnoreCase("LimitOfWeak"))
			FWA_LIMITOFWEAK = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("LimitOfNormal"))
			FWA_LIMITOFNORMAL = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnWeak"))
			FWA_INTERVALOFBEHEMOTHONWEAK = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnNormal"))
			FWA_INTERVALOFBEHEMOTHONNORMAL = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBehemothOnStrong"))
			FWA_INTERVALOFBEHEMOTHONSTRONG = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnWeak"))
			FWA_INTERVALOFBOMBERONWEAK = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnNormal"))
			FWA_INTERVALOFBOMBERONNORMAL = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfBomberOnStrong"))
			FWA_INTERVALOFBOMBERONSTRONG = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			FWA_MOVEATRANDOM = Boolean.parseBoolean(pValue);
		
		// JP fight with Baium Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfBaium"))
			FWB_FIXINTERVALOFBAIUM = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("RandomIntervalOfBaium"))
			FWB_RANDOMINTERVALOFBAIUM = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("ActivityTimeOfBaium"))
			FWB_ACTIVITYTIMEOFBAIUM = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			FWB_MOVEATRANDOM = Boolean.parseBoolean(pValue);
		else if (pName.equalsIgnoreCase("LimitUntilSleep"))
			FWB_LIMITUNTILSLEEP = Integer.parseInt(pValue);
		
		// fight with Frintezza Custom Setting
		else if (pName.equalsIgnoreCase("IntervalOfFrintezzaSpawn"))
			FWF_INTERVALOFFRINTEZZA = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfNextMonsterFrintezza"))
			FWF_INTERVALOFNEXTMONSTER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobsFrintezza"))
			FWF_ACTIVITYTIMEOFFRINTEZZA = Integer.parseInt(pValue);
		
		// JP fight with Valakas Custom Setting
		else if (pName.equalsIgnoreCase("FixIntervalOfValakas"))
			FWV_FIXINTERVALOFVALAKAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("RandomIntervalOfValakas"))
			FWV_RANDOMINTERVALOFVALAKAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("AppTimeOfValakas"))
			FWV_APPTIMEOFVALAKAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("ActivityTimeOfValakas"))
			FWV_ACTIVITYTIMEOFVALAKAS = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("CapacityOfLairOfValakas"))
			FWV_CAPACITYOFLAIR = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("MoveAtRandom"))
			FWV_MOVEATRANDOM = Boolean.parseBoolean(pValue);
		
		// JP fight with sailren Custom Setting
		else if (pName.equalsIgnoreCase("EnableSinglePlayer"))
			FWS_ENABLESINGLEPLAYER = Boolean.parseBoolean(pValue);
		else if (pName.equalsIgnoreCase("FixIntervalOfSailrenSpawn"))
			FWS_FIXINTERVALOFSAILRENSPAWN = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("RandomIntervalOfSailrenSpawn"))
			FWS_RANDOMINTERVALOFSAILRENSPAWN = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("IntervalOfNextMonster"))
			FWS_INTERVALOFNEXTMONSTER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("ActivityTimeOfMobs"))
			FWS_ACTIVITYTIMEOFMOBS = Integer.parseInt(pValue);
		
		// Siege settings
		else if (pName.equalsIgnoreCase("AttackerMaxClans"))
			SIEGE_MAX_ATTACKER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("DefenderMaxClans"))
			SIEGE_MAX_DEFENDER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("AttackerRespawn"))
			SIEGE_RESPAWN_DELAY_ATTACKER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("DefenderRespawn"))
			SIEGE_RESPAWN_DELAY_DEFENDER = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("CTLossPenalty"))
			SIEGE_CT_LOSS_PENALTY = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("MaxFlags"))
			SIEGE_FLAG_MAX_COUNT = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("SiegeClanMinLevel"))
			SIEGE_CLAN_MIN_LEVEL = Integer.parseInt(pValue);
		else if (pName.equalsIgnoreCase("SiegeLength"))
			SIEGE_LENGTH_MINUTES = Integer.parseInt(pValue);
		
		// GM options
		else if (pName.equalsIgnoreCase("GMShowAnnouncerName"))
			GM_ANNOUNCER_NAME = Boolean.parseBoolean(pValue);
		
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
