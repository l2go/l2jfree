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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.config.L2Properties;

class ClansSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AltClanMembersForWar", "1001");
		properties.setProperty("DaysBeforeJoinAClan", "1002");
		properties.setProperty("DaysBeforeCreateAClan", "1003");
		properties.setProperty("DaysToPassToDissolveAClan", "1004");
		properties.setProperty("DaysBeforeJoinAllyWhenLeaved", "1005");
		properties.setProperty("DaysBeforeJoinAllyWhenDismissed", "1006");
		properties.setProperty("DaysBeforeAcceptNewClanWhenDismissed", "1007");
		properties.setProperty("DaysBeforeCreateNewAllyWhenDissolved", "1008");
		properties.setProperty("AltMaxNumOfClansInAlly", "1009");
		properties.setProperty("ClanLeaderColorAtClanLevel", "1013");
		properties.setProperty("MemberForLevel6", "1014");
		properties.setProperty("MemberForLevel7", "1015");
		properties.setProperty("MemberForLevel8", "1016");
		properties.setProperty("MemberForLevel9", "1017");
		properties.setProperty("MemberForLevel10", "1018");
		properties.setProperty("MemberForLevel11", "1019");
		properties.setProperty("TakeFortPoints", "1020");
		properties.setProperty("LooseFortPoints", "1021");
		properties.setProperty("TakeCastlePoints", "1022");
		properties.setProperty("LooseCastlePoints", "1023");
		properties.setProperty("CastleDefendedPoints", "1024");
		properties.setProperty("FestivalOfDarknessWin", "1025");
		properties.setProperty("HeroPoints", "1026");
		properties.setProperty("CreateRoyalGuardCost", "1027");
		properties.setProperty("CreateKnightUnitCost", "1028");
		properties.setProperty("ReinforceKnightUnitCost", "1029");
		properties.setProperty("KillBallistaPoints", "1030");
		properties.setProperty("BloodAlliancePoints", "1031");
		properties.setProperty("BloodOathPoints", "1032");
		properties.setProperty("KnightsEpaulettePoints", "1033");
		properties.setProperty("ReputationScorePerKill", "1034");
		properties.setProperty("CompleteAcademyMinPoints", "1035");
		properties.setProperty("CompleteAcademyMaxPoints", "1036");
		properties.setProperty("1stRaidRankingPoints", "1037");
		properties.setProperty("2ndRaidRankingPoints", "1038");
		properties.setProperty("3rdRaidRankingPoints", "1039");
		properties.setProperty("4thRaidRankingPoints", "1040");
		properties.setProperty("5thRaidRankingPoints", "1041");
		properties.setProperty("6thRaidRankingPoints", "1042");
		properties.setProperty("7thRaidRankingPoints", "1043");
		properties.setProperty("8thRaidRankingPoints", "1044");
		properties.setProperty("9thRaidRankingPoints", "1045");
		properties.setProperty("10thRaidRankingPoints", "1046");
		properties.setProperty("UpTo50thRaidRankingPoints", "1047");
		properties.setProperty("UpTo100thRaidRankingPoints", "1048");
		properties.setProperty("ClanLevel6Cost", "1049");
		properties.setProperty("ClanLevel7Cost", "1050");
		properties.setProperty("ClanLevel8Cost", "1051");
		properties.setProperty("ClanLevel9Cost", "1052");
		properties.setProperty("ClanLevel10Cost", "1053");
		properties.setProperty("ClanLevel11Cost", "1054");
		ClansSettings settings = ClansSettings.from(properties);
		assertThat(settings.altClanMembersForWar()).isEqualTo(1001);
		assertThat(settings.daysBeforeJoinAClan()).isEqualTo(1002);
		assertThat(settings.daysBeforeCreateAClan()).isEqualTo(1003);
		assertThat(settings.daysToPassToDissolveAClan()).isEqualTo(1004);
		assertThat(settings.daysBeforeJoinAllyWhenLeaved()).isEqualTo(1005);
		assertThat(settings.daysBeforeJoinAllyWhenDismissed()).isEqualTo(1006);
		assertThat(settings.daysBeforeAcceptNewClanWhenDismissed()).isEqualTo(1007);
		assertThat(settings.daysBeforeCreateNewAllyWhenDissolved()).isEqualTo(1008);
		assertThat(settings.altMaxNumOfClansInAlly()).isEqualTo(1009);
		assertThat(settings.clanLeaderColorAtClanLevel()).isEqualTo(1013);
		assertThat(settings.memberForLevel6()).isEqualTo(1014);
		assertThat(settings.memberForLevel7()).isEqualTo(1015);
		assertThat(settings.memberForLevel8()).isEqualTo(1016);
		assertThat(settings.memberForLevel9()).isEqualTo(1017);
		assertThat(settings.memberForLevel10()).isEqualTo(1018);
		assertThat(settings.memberForLevel11()).isEqualTo(1019);
		assertThat(settings.takeFortPoints()).isEqualTo(1020);
		assertThat(settings.looseFortPoints()).isEqualTo(1021);
		assertThat(settings.takeCastlePoints()).isEqualTo(1022);
		assertThat(settings.looseCastlePoints()).isEqualTo(1023);
		assertThat(settings.castleDefendedPoints()).isEqualTo(1024);
		assertThat(settings.festivalOfDarknessWin()).isEqualTo(1025);
		assertThat(settings.heroPoints()).isEqualTo(1026);
		assertThat(settings.createRoyalGuardCost()).isEqualTo(1027);
		assertThat(settings.createKnightUnitCost()).isEqualTo(1028);
		assertThat(settings.reinforceKnightUnitCost()).isEqualTo(1029);
		assertThat(settings.killBallistaPoints()).isEqualTo(1030);
		assertThat(settings.bloodAlliancePoints()).isEqualTo(1031);
		assertThat(settings.bloodOathPoints()).isEqualTo(1032);
		assertThat(settings.knightsEpaulettePoints()).isEqualTo(1033);
		assertThat(settings.reputationScorePerKill()).isEqualTo(1034);
		assertThat(settings.completeAcademyMinPoints()).isEqualTo(1035);
		assertThat(settings.completeAcademyMaxPoints()).isEqualTo(1036);
		assertThat(settings.firstRaidRankingPoints()).isEqualTo(1037);
		assertThat(settings.secondRaidRankingPoints()).isEqualTo(1038);
		assertThat(settings.thirdRaidRankingPoints()).isEqualTo(1039);
		assertThat(settings.fourthRaidRankingPoints()).isEqualTo(1040);
		assertThat(settings.fifthRaidRankingPoints()).isEqualTo(1041);
		assertThat(settings.sixthRaidRankingPoints()).isEqualTo(1042);
		assertThat(settings.seventhRaidRankingPoints()).isEqualTo(1043);
		assertThat(settings.eighthRaidRankingPoints()).isEqualTo(1044);
		assertThat(settings.ninthRaidRankingPoints()).isEqualTo(1045);
		assertThat(settings.tenthRaidRankingPoints()).isEqualTo(1046);
		assertThat(settings.upTo50thRaidRankingPoints()).isEqualTo(1047);
		assertThat(settings.upTo100thRaidRankingPoints()).isEqualTo(1048);
		assertThat(settings.clanLevel6Cost()).isEqualTo(1049);
		assertThat(settings.clanLevel7Cost()).isEqualTo(1050);
		assertThat(settings.clanLevel8Cost()).isEqualTo(1051);
		assertThat(settings.clanLevel9Cost()).isEqualTo(1052);
		assertThat(settings.clanLevel10Cost()).isEqualTo(1053);
		assertThat(settings.clanLevel11Cost()).isEqualTo(1054);
	}

	@Test
	@DisplayName("ClanLeaderNameColorEnabled is read, and only ClanLeaderNameColorEnabled")
	void readsClanLeaderNameColorEnabled()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("ClanLeaderNameColorEnabled", "False");
		ClansSettings expected = ClansSettings.from(new L2Properties().setLog(false));
		ClansSettings actual = ClansSettings.from(properties);
		assertThat(actual.clanLeaderNameColorEnabled()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}
}
