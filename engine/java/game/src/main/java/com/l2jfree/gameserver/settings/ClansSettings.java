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

/** The settings of {@code clans.properties}. A missing key has the default of {@link #from}. */
public record ClansSettings(
		int altClanMembersForWar,
		int daysBeforeJoinAClan,
		int daysBeforeCreateAClan,
		int daysToPassToDissolveAClan,
		int daysBeforeJoinAllyWhenLeaved,
		int daysBeforeJoinAllyWhenDismissed,
		int daysBeforeAcceptNewClanWhenDismissed,
		int daysBeforeCreateNewAllyWhenDissolved,
		int altMaxNumOfClansInAlly,
		boolean clanLeaderNameColorEnabled,
		boolean colorsClanLeaderTitle,
		int clanLeaderColor,
		int clanLeaderColorAtClanLevel,
		int memberForLevel6,
		int memberForLevel7,
		int memberForLevel8,
		int memberForLevel9,
		int memberForLevel10,
		int memberForLevel11,
		int takeFortPoints,
		int looseFortPoints,
		int takeCastlePoints,
		int looseCastlePoints,
		int castleDefendedPoints,
		int festivalOfDarknessWin,
		int heroPoints,
		int createRoyalGuardCost,
		int createKnightUnitCost,
		int reinforceKnightUnitCost,
		int killBallistaPoints,
		int bloodAlliancePoints,
		int bloodOathPoints,
		int knightsEpaulettePoints,
		int reputationScorePerKill,
		int completeAcademyMinPoints,
		int completeAcademyMaxPoints,
		int firstRaidRankingPoints,
		int secondRaidRankingPoints,
		int thirdRaidRankingPoints,
		int fourthRaidRankingPoints,
		int fifthRaidRankingPoints,
		int sixthRaidRankingPoints,
		int seventhRaidRankingPoints,
		int eighthRaidRankingPoints,
		int ninthRaidRankingPoints,
		int tenthRaidRankingPoints,
		int upTo50thRaidRankingPoints,
		int upTo100thRaidRankingPoints,
		int clanLevel6Cost,
		int clanLevel7Cost,
		int clanLevel8Cost,
		int clanLevel9Cost,
		int clanLevel10Cost,
		int clanLevel11Cost)
{
	public static ClansSettings from(L2Properties properties)
	{
		return new ClansSettings(
				Integer.parseInt(properties.getProperty("AltClanMembersForWar", "15")),
				Integer.parseInt(properties.getProperty("DaysBeforeJoinAClan", "5")),
				Integer.parseInt(properties.getProperty("DaysBeforeCreateAClan", "10")),
				Integer.parseInt(properties.getProperty("DaysToPassToDissolveAClan", "7")),
				Integer.parseInt(properties.getProperty("DaysBeforeJoinAllyWhenLeaved", "1")),
				Integer.parseInt(properties.getProperty("DaysBeforeJoinAllyWhenDismissed", "1")),
				Integer.parseInt(properties.getProperty("DaysBeforeAcceptNewClanWhenDismissed", "1")),
				Integer.parseInt(properties.getProperty("DaysBeforeCreateNewAllyWhenDissolved", "1")),
				Integer.parseInt(properties.getProperty("AltMaxNumOfClansInAlly", "3")),
				Boolean.parseBoolean(properties.getProperty("ClanLeaderNameColorEnabled", "True")),
				colorsTitle(properties.getProperty("ClanLeaderColored", "name")),
				Integer.decode("0x" + properties.getProperty("ClanLeaderColor", "00FFFF")),
				Integer.parseInt(properties.getProperty("ClanLeaderColorAtClanLevel", "1")),
				Integer.parseInt(properties.getProperty("MemberForLevel6", "30")),
				Integer.parseInt(properties.getProperty("MemberForLevel7", "80")),
				Integer.parseInt(properties.getProperty("MemberForLevel8", "120")),
				Integer.parseInt(properties.getProperty("MemberForLevel9", "120")),
				Integer.parseInt(properties.getProperty("MemberForLevel10", "140")),
				Integer.parseInt(properties.getProperty("MemberForLevel11", "170")),
				Integer.parseInt(properties.getProperty("TakeFortPoints", "200")),
				Integer.parseInt(properties.getProperty("LooseFortPoints", "400")),
				Integer.parseInt(properties.getProperty("TakeCastlePoints", "1500")),
				Integer.parseInt(properties.getProperty("LooseCastlePoints", "3000")),
				Integer.parseInt(properties.getProperty("CastleDefendedPoints", "750")),
				Integer.parseInt(properties.getProperty("FestivalOfDarknessWin", "200")),
				Integer.parseInt(properties.getProperty("HeroPoints", "1000")),
				Integer.parseInt(properties.getProperty("CreateRoyalGuardCost", "5000")),
				Integer.parseInt(properties.getProperty("CreateKnightUnitCost", "10000")),
				Integer.parseInt(properties.getProperty("ReinforceKnightUnitCost", "5000")),
				Integer.parseInt(properties.getProperty("KillBallistaPoints", "30")),
				Integer.parseInt(properties.getProperty("BloodAlliancePoints", "500")),
				Integer.parseInt(properties.getProperty("BloodOathPoints", "200")),
				Integer.parseInt(properties.getProperty("KnightsEpaulettePoints", "20")),
				Integer.parseInt(properties.getProperty("ReputationScorePerKill", "1")),
				Integer.parseInt(properties.getProperty("CompleteAcademyMinPoints", "190")),
				Integer.parseInt(properties.getProperty("CompleteAcademyMaxPoints", "650")),
				Integer.parseInt(properties.getProperty("1stRaidRankingPoints", "1250")),
				Integer.parseInt(properties.getProperty("2ndRaidRankingPoints", "900")),
				Integer.parseInt(properties.getProperty("3rdRaidRankingPoints", "700")),
				Integer.parseInt(properties.getProperty("4thRaidRankingPoints", "600")),
				Integer.parseInt(properties.getProperty("5thRaidRankingPoints", "450")),
				Integer.parseInt(properties.getProperty("6thRaidRankingPoints", "350")),
				Integer.parseInt(properties.getProperty("7thRaidRankingPoints", "300")),
				Integer.parseInt(properties.getProperty("8thRaidRankingPoints", "200")),
				Integer.parseInt(properties.getProperty("9thRaidRankingPoints", "150")),
				Integer.parseInt(properties.getProperty("10thRaidRankingPoints", "100")),
				Integer.parseInt(properties.getProperty("UpTo50thRaidRankingPoints", "25")),
				Integer.parseInt(properties.getProperty("UpTo100thRaidRankingPoints", "12")),
				Integer.parseInt(properties.getProperty("ClanLevel6Cost", "10000")),
				Integer.parseInt(properties.getProperty("ClanLevel7Cost", "20000")),
				Integer.parseInt(properties.getProperty("ClanLevel8Cost", "40000")),
				Integer.parseInt(properties.getProperty("ClanLevel9Cost", "40000")),
				Integer.parseInt(properties.getProperty("ClanLevel10Cost", "40000")),
				Integer.parseInt(properties.getProperty("ClanLevel11Cost", "75000")));
	}
	
	/** {@code ClanLeaderColored} names what takes the colour. */
	private static boolean colorsTitle(String part)
	{
		return switch (part)
		{
			case "name" -> false;
			case "title" -> true;
			default -> throw new IllegalArgumentException("ClanLeaderColored is name or title, not " + part);
		};
	}
}
