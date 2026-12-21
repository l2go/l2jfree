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

class PvpSettingsTest
{
	@Test
	@DisplayName("every numeric key reaches its own component")
	void everyKeyReachesItsComponent()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("MinKarma", "1001");
		properties.setProperty("MaxKarma", "1002");
		properties.setProperty("KarmaRate", "1003");
		properties.setProperty("XPDivider", "1004");
		properties.setProperty("BaseKarmaLost", "1005");
		properties.setProperty("MinimumPKRequiredToDrop", "1008");
		properties.setProperty("PlayerRateDropAdena", "1012");
		properties.setProperty("PvPVsNormalTime", "1015");
		properties.setProperty("PvPVsPvPTime", "1016");
		PvpSettings settings = PvpSettings.from(properties);
		assertThat(settings.minKarma()).isEqualTo(1001);
		assertThat(settings.maxKarma()).isEqualTo(1002);
		assertThat(settings.karmaRate()).isEqualTo(1003f);
		assertThat(settings.xPDivider()).isEqualTo(1004);
		assertThat(settings.baseKarmaLost()).isEqualTo(1005);
		assertThat(settings.minimumPKRequiredToDrop()).isEqualTo(1008);
		assertThat(settings.playerRateDropAdena()).isEqualTo(1012);
		assertThat(settings.pvPVsNormalTime()).isEqualTo(1015);
		assertThat(settings.pvPVsPvPTime()).isEqualTo(1016);
	}

	@Test
	@DisplayName("CanGMDropEquipment is read, and only CanGMDropEquipment")
	void readsCanGMDropEquipment()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CanGMDropEquipment", "True");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.canGMDropEquipment()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AwardPKKillPVPPoint is read, and only AwardPKKillPVPPoint")
	void readsAwardPKKillPVPPoint()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AwardPKKillPVPPoint", "False");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.awardPKKillPVPPoint()).isFalse();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("PlayerCanDropAdena is read, and only PlayerCanDropAdena")
	void readsPlayerCanDropAdena()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("PlayerCanDropAdena", "True");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.playerCanDropAdena()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AnnouncePk is read, and only AnnouncePk")
	void readsAnnouncePk()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AnnouncePk", "True");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.announcePk()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("AnnouncePkNormalMessage is read, and only AnnouncePkNormalMessage")
	void readsAnnouncePkNormalMessage()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("AnnouncePkNormalMessage", "True");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.announcePkNormalMessage()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}

	@Test
	@DisplayName("CursedWeaponNpcInteract is read, and only CursedWeaponNpcInteract")
	void readsCursedWeaponNpcInteract()
	{
		L2Properties properties = new L2Properties().setLog(false);
		properties.setProperty("CursedWeaponNpcInteract", "True");
		PvpSettings expected = PvpSettings.from(new L2Properties().setLog(false));
		PvpSettings actual = PvpSettings.from(properties);
		assertThat(actual.cursedWeaponNpcInteract()).isTrue();
		assertThat(actual).isNotEqualTo(expected);
	}
}
