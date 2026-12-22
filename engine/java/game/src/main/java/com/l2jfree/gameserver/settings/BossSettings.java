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

/** The settings of {@code boss.properties}. A missing key has the default of {@link #from}. */
public record BossSettings(
		int nurseAntRespawnDelay,
		int fixIntervalOfAntharas,
		int randomIntervalOfAntharas,
		int appTimeOfAntharas,
		int activityTimeOfAntharas,
		boolean oldAntharas,
		int limitOfWeak,
		int limitOfNormal,
		int intervalOfBehemothOnWeak,
		int intervalOfBehemothOnNormal,
		int intervalOfBehemothOnStrong,
		int intervalOfBomberOnWeak,
		int intervalOfBomberOnNormal,
		int intervalOfBomberOnStrong,
		boolean moveAtRandom,
		int fixIntervalOfBaium,
		int randomIntervalOfBaium,
		int activityTimeOfBaium,
		int limitUntilSleep,
		boolean enableSinglePlayerBaylor,
		int fixIntervalOfBaylorSpawn,
		int randomIntervalOfBaylorSpawn,
		int intervalOfNextMonsterBaylor,
		int activityTimeOfMobsBaylor,
		int intervalOfFrintezzaSpawn,
		int intervalOfNextMonsterFrintezza,
		int activityTimeOfMobsFrintezza,
		boolean enableSinglePlayer,
		int fixIntervalOfSailrenSpawn,
		int randomIntervalOfSailrenSpawn,
		int intervalOfNextMonster,
		int activityTimeOfMobs,
		int fixIntervalOfValakas,
		int randomIntervalOfValakas,
		int appTimeOfValakas,
		int activityTimeOfValakas,
		int capacityOfLairOfValakas,
		int fixIntervalOfHalter,
		int randomIntervalOfHalter,
		int appTimeOfHalter,
		int activityTimeOfHalter,
		int fightTimeOfHalter,
		int callRoyalGuardHelperCount,
		int callRoyalGuardHelperInterval,
		int intervalOfDoorOfAlter,
		int timeOfLockUpDoorOfAltar,
		int registrationTime,
		int minPartyCount,
		int maxPartyCount,
		int minPlayerCount,
		int maxPlayerCount,
		int timeLimit)
{
	public static BossSettings from(L2Properties properties)
	{
		return new BossSettings(
				Math.clamp(Integer.parseInt(properties.getProperty("NurseAntRespawnDelay", "15")), 15, 120) * 1000,
				InRange.or(properties.getProperty("FixIntervalOfAntharas", "11520"), 5, 20160, 11520) * 60000,
				InRange.or(properties.getProperty("RandomIntervalOfAntharas", "8640"), 5, 20160, 8640) * 60000,
				InRange.or(properties.getProperty("AppTimeOfAntharas", "10"), 5, 60, 10) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfAntharas", "120"), 120, 720, 120) * 60000,
				Boolean.parseBoolean(properties.getProperty("OldAntharas", "False")),
				Integer.parseInt(properties.getProperty("LimitOfWeak", "299")),
				Math.max(Integer.parseInt(properties.getProperty("LimitOfNormal", "399")), Integer.parseInt(properties.getProperty("LimitOfWeak", "299")) + 1),
				InRange.or(properties.getProperty("IntervalOfBehemothOnWeak", "8"), 1, 10, 8) * 60000,
				InRange.or(properties.getProperty("IntervalOfBehemothOnNormal", "5"), 1, 10, 5) * 60000,
				InRange.or(properties.getProperty("IntervalOfBehemothOnStrong", "3"), 1, 10, 3) * 60000,
				InRange.or(properties.getProperty("IntervalOfBomberOnWeak", "6"), 1, 10, 6) * 60000,
				InRange.or(properties.getProperty("IntervalOfBomberOnNormal", "4"), 1, 10, 4) * 60000,
				InRange.or(properties.getProperty("IntervalOfBomberOnStrong", "3"), 1, 10, 3) * 60000,
				Boolean.parseBoolean(properties.getProperty("MoveAtRandom", "True")),
				InRange.or(properties.getProperty("FixIntervalOfBaium", "7200"), 5, 12960, 7200) * 60000,
				InRange.or(properties.getProperty("RandomIntervalOfBaium", "5760"), 5, 12960, 5760) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfBaium", "120"), 120, 720, 120) * 60000,
				InRange.or(properties.getProperty("LimitUntilSleep", "30"), 30, 90, 30) * 60000,
				Boolean.parseBoolean(properties.getProperty("EnableSinglePlayerBaylor", "False")),
				InRange.or(properties.getProperty("FixIntervalOfBaylorSpawn", "1440"), 5, 2880, 1440) * 60000,
				InRange.or(properties.getProperty("RandomIntervalOfBaylorSpawn", "1440"), 5, 2880, 1440) * 60000,
				InRange.or(properties.getProperty("IntervalOfNextMonsterBaylor", "1"), 1, 10, 1) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfMobsBaylor", "120"), 1, 120, 120) * 60000,
				InRange.or(properties.getProperty("IntervalOfFrintezzaSpawn", "1440"), 5, 5760, 1440) * 60000,
				InRange.or(properties.getProperty("IntervalOfNextMonsterFrintezza", "1"), 1, 10, 1) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfMobsFrintezza", "120"), 120, 240, 120) * 60000,
				Boolean.parseBoolean(properties.getProperty("EnableSinglePlayer", "False")),
				InRange.or(properties.getProperty("FixIntervalOfSailrenSpawn", "1440"), 5, 2880, 1440) * 60000,
				InRange.or(properties.getProperty("RandomIntervalOfSailrenSpawn", "1440"), 5, 2880, 1440) * 60000,
				InRange.or(properties.getProperty("IntervalOfNextMonster", "1"), 1, 10, 1) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfMobs", "120"), 1, 120, 120) * 60000,
				InRange.or(properties.getProperty("FixIntervalOfValakas", "11520"), 5, 20160, 11520) * 60000,
				InRange.or(properties.getProperty("RandomIntervalOfValakas", "8640"), 5, 20160, 8640) * 60000,
				InRange.or(properties.getProperty("AppTimeOfValakas", "20"), 5, 60, 10) * 60000,
				InRange.or(properties.getProperty("ActivityTimeOfValakas", "120"), 120, 720, 120) * 60000,
				Integer.parseInt(properties.getProperty("CapacityOfLairOfValakas", "200")),
				InRange.or(properties.getProperty("FixIntervalOfHalter", "172800"), 300, 864000, 172800) * 6000,
				InRange.or(properties.getProperty("RandomIntervalOfHalter", "86400"), 300, 864000, 86400) * 6000,
				InRange.or(properties.getProperty("AppTimeOfHalter", "20"), 5, 60, 20) * 6000,
				InRange.or(properties.getProperty("ActivityTimeOfHalter", "21600"), 7200, 86400, 21600) * 1000,
				InRange.or(properties.getProperty("FightTimeOfHalter", "7200"), 7200, 21600, 7200) * 6000,
				InRange.or(properties.getProperty("CallRoyalGuardHelperCount", "6"), 1, 6, 6),
				InRange.or(properties.getProperty("CallRoyalGuardHelperInterval", "10"), 1, 60, 10) * 6000,
				InRange.or(properties.getProperty("IntervalOfDoorOfAlter", "5400"), 60, 5400, 5400) * 6000,
				InRange.or(properties.getProperty("TimeOfLockUpDoorOfAltar", "180"), 60, 600, 180) * 6000,
				Integer.parseInt(properties.getProperty("RegistrationTime", "10")),
				Integer.parseInt(properties.getProperty("MinPartyCount", "4")),
				Integer.parseInt(properties.getProperty("MaxPartyCount", "5")),
				Integer.parseInt(properties.getProperty("MinPlayerCount", "7")),
				Integer.parseInt(properties.getProperty("MaxPlayerCount", "45")),
				Integer.parseInt(properties.getProperty("TimeLimit", "35")));
	}

	public BossSettings withNurseAntRespawnDelay(int value)
	{
		return new BossSettings(value, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withFixIntervalOfAntharas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, value, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withRandomIntervalOfAntharas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, value, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withAppTimeOfAntharas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, value, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withActivityTimeOfAntharas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, value, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withOldAntharas(boolean value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, value, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withLimitOfWeak(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, value, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withLimitOfNormal(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, value, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBehemothOnWeak(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, value, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBehemothOnNormal(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, value, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBehemothOnStrong(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, value, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBomberOnWeak(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, value, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBomberOnNormal(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, value, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfBomberOnStrong(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, value, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withMoveAtRandom(boolean value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, value, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withFixIntervalOfBaium(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, value, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withRandomIntervalOfBaium(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, value, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withActivityTimeOfBaium(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, value, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withLimitUntilSleep(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, value, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfFrintezzaSpawn(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, value, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfNextMonsterFrintezza(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, value, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withActivityTimeOfMobsFrintezza(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, value, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withEnableSinglePlayer(boolean value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, value, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withFixIntervalOfSailrenSpawn(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, value, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withRandomIntervalOfSailrenSpawn(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, value, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withIntervalOfNextMonster(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, value, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withActivityTimeOfMobs(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, value, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withFixIntervalOfValakas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, value, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withRandomIntervalOfValakas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, value, appTimeOfValakas, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withAppTimeOfValakas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, value, activityTimeOfValakas, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withActivityTimeOfValakas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, value, capacityOfLairOfValakas, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}

	public BossSettings withCapacityOfLairOfValakas(int value)
	{
		return new BossSettings(nurseAntRespawnDelay, fixIntervalOfAntharas, randomIntervalOfAntharas, appTimeOfAntharas, activityTimeOfAntharas, oldAntharas, limitOfWeak, limitOfNormal, intervalOfBehemothOnWeak, intervalOfBehemothOnNormal, intervalOfBehemothOnStrong, intervalOfBomberOnWeak, intervalOfBomberOnNormal, intervalOfBomberOnStrong, moveAtRandom, fixIntervalOfBaium, randomIntervalOfBaium, activityTimeOfBaium, limitUntilSleep, enableSinglePlayerBaylor, fixIntervalOfBaylorSpawn, randomIntervalOfBaylorSpawn, intervalOfNextMonsterBaylor, activityTimeOfMobsBaylor, intervalOfFrintezzaSpawn, intervalOfNextMonsterFrintezza, activityTimeOfMobsFrintezza, enableSinglePlayer, fixIntervalOfSailrenSpawn, randomIntervalOfSailrenSpawn, intervalOfNextMonster, activityTimeOfMobs, fixIntervalOfValakas, randomIntervalOfValakas, appTimeOfValakas, activityTimeOfValakas, value, fixIntervalOfHalter, randomIntervalOfHalter, appTimeOfHalter, activityTimeOfHalter, fightTimeOfHalter, callRoyalGuardHelperCount, callRoyalGuardHelperInterval, intervalOfDoorOfAlter, timeOfLockUpDoorOfAltar, registrationTime, minPartyCount, maxPartyCount, minPlayerCount, maxPlayerCount, timeLimit);
	}
}
