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
import java.util.Set;

/** The settings of {@code pvp.properties}. A missing key has the default of {@link #from}. */
public record PvpSettings(
		int minKarma,
		int maxKarma,
		float karmaRate,
		int xPDivider,
		int baseKarmaLost,
		boolean canGMDropEquipment,
		boolean awardPKKillPVPPoint,
		int minimumPKRequiredToDrop,
		Set<Integer> listOfPetItems,
		Set<Integer> listOfNonDroppableItems,
		boolean playerCanDropAdena,
		int playerRateDropAdena,
		boolean announcePk,
		boolean announcePkNormalMessage,
		int pvPVsNormalTime,
		int pvPVsPvPTime,
		boolean cursedWeaponNpcInteract)
{
	public static PvpSettings from(L2Properties properties)
	{
		return new PvpSettings(
				Integer.parseInt(properties.getProperty("MinKarma", "240")),
				Integer.parseInt(properties.getProperty("MaxKarma", "10000")),
				Float.parseFloat(properties.getProperty("KarmaRate", "1.")),
				Integer.parseInt(properties.getProperty("XPDivider", "260")),
				Integer.parseInt(properties.getProperty("BaseKarmaLost", "0")),
				Boolean.parseBoolean(properties.getProperty("CanGMDropEquipment", "false")),
				Boolean.parseBoolean(properties.getProperty("AwardPKKillPVPPoint", "true")),
				Integer.parseInt(properties.getProperty("MinimumPKRequiredToDrop", "5")),
				ItemIds.parse(properties.getProperty("ListOfPetItems", "2375,3500,3501,3502,4422,4423,4424,4425,6648,6649,6650,9882")),
				ItemIds.parse(properties.getProperty("ListOfNonDroppableItems", "57,1147,425,1146,461,10,2368,7,6,2370,2369")),
				Boolean.parseBoolean(properties.getProperty("PlayerCanDropAdena", "false")),
				Integer.parseInt(properties.getProperty("PlayerRateDropAdena", "1")),
				Boolean.parseBoolean(properties.getProperty("AnnouncePk", "false")),
				Boolean.parseBoolean(properties.getProperty("AnnouncePkNormalMessage", "false")),
				Integer.parseInt(properties.getProperty("PvPVsNormalTime", "120000")),
				Integer.parseInt(properties.getProperty("PvPVsPvPTime", "60000")),
				Boolean.parseBoolean(properties.getProperty("CursedWeaponNpcInteract", "false")));
	}

	public PvpSettings withMinKarma(int value)
	{
		return new PvpSettings(value, maxKarma, karmaRate, xPDivider, baseKarmaLost, canGMDropEquipment, awardPKKillPVPPoint, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withMaxKarma(int value)
	{
		return new PvpSettings(minKarma, value, karmaRate, xPDivider, baseKarmaLost, canGMDropEquipment, awardPKKillPVPPoint, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withXPDivider(int value)
	{
		return new PvpSettings(minKarma, maxKarma, karmaRate, value, baseKarmaLost, canGMDropEquipment, awardPKKillPVPPoint, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withBaseKarmaLost(int value)
	{
		return new PvpSettings(minKarma, maxKarma, karmaRate, xPDivider, value, canGMDropEquipment, awardPKKillPVPPoint, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withCanGMDropEquipment(boolean value)
	{
		return new PvpSettings(minKarma, maxKarma, karmaRate, xPDivider, baseKarmaLost, value, awardPKKillPVPPoint, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withAwardPKKillPVPPoint(boolean value)
	{
		return new PvpSettings(minKarma, maxKarma, karmaRate, xPDivider, baseKarmaLost, canGMDropEquipment, value, minimumPKRequiredToDrop, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}

	public PvpSettings withMinimumPKRequiredToDrop(int value)
	{
		return new PvpSettings(minKarma, maxKarma, karmaRate, xPDivider, baseKarmaLost, canGMDropEquipment, awardPKKillPVPPoint, value, listOfPetItems, listOfNonDroppableItems, playerCanDropAdena, playerRateDropAdena, announcePk, announcePkNormalMessage, pvPVsNormalTime, pvPVsPvPTime, cursedWeaponNpcInteract);
	}
}
