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
package com.l2jfree.platform;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * Features that were removed must not come back as code. The tables of the ones that kept data are dropped by the
 * migration V1_11 of the world schema; this test keeps their packages and classes out of the build.
 */
@Tag("architecture")
class RemovedFeaturesTest
{
	private static JavaClasses classes;
	
	@BeforeAll
	static void importClasses()
	{
		classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
				.importPackages("com.l2jfree");
	}
	
	private static void notPresent(String reason, String... packages)
	{
		noClasses().should().resideInAnyPackage(packages).because(reason).check(classes);
	}
	
	@Test
	void telnetStatusAndEditorsAreGone()
	{
		notPresent("the telnet status server, Elayne, the geo editor connection and Faenor were removed",
				"com.l2jfree.gameserver.elayne..", "com.l2jfree.gameserver.geoeditorcon..",
				"com.l2jfree.gameserver.script.faenor..", "com.l2jfree.gameserver.status..",
				"com.l2jfree.status.commands..");
		noClasses().should().haveSimpleName("StatusServer").orShould().haveSimpleName("StatusThread")
				.orShould().haveSimpleName("StatusCommand").because("the telnet status server was removed").check(classes);
	}
	
	@Test
	void funEventsAreGone()
	{
		notPresent("the Capture the Flag, Team versus Team, Deathmatch, VIP and Scavenger Hunt events were removed",
				"com.l2jfree.gameserver.model.entity.events..");
	}
	
	@Test
	void communityBoardIsGone()
	{
		notPresent("the community board, with its forums, mail and auction, was removed",
				"com.l2jfree.gameserver.communitybbs..");
	}
	
	@Test
	void weddingAndLotteryAreGone()
	{
		noClasses().should().haveSimpleName("Couple").orShould().haveSimpleName("CoupleManager")
				.orShould().haveSimpleName("Lottery").orShould().haveSimpleName("L2WeddingManagerInstance")
				.because("the wedding and the adena lottery were removed").check(classes);
	}
}
