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
package com.l2jfree.gameserver.gameobjects.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiPredicate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * The think of an NPC runs on the world thread as a draft that is applied right after, step by step. The world here is a
 * queue that the test drains by hand, so no thread is involved. No geodata is raised: the sight rule goes through the
 * seam of {@link AbstractAI}.
 */
class NpcMindTest
{
	/** The tasks the world was asked to run later; the test is the world thread and runs them when it says so. */
	private static final class ManualWorld implements NpcMind.World
	{
		final Queue<Runnable> tasks = new ArrayDeque<>();
		boolean onWorldThread = true;

		@Override
		public boolean onWorldThread()
		{
			return onWorldThread;
		}

		@Override
		public void later(Runnable task)
		{
			tasks.add(task);
		}

		void runTasks()
		{
			while (!tasks.isEmpty())
				tasks.poll().run();
		}
	}

	private final ManualWorld world = new ManualWorld();
	private NpcMind.World before;

	@BeforeEach
	void useTheManualWorld()
	{
		before = NpcMind.useWorld(world);
	}

	@AfterEach
	void putTheWorldBack()
	{
		NpcMind.useWorld(before);
	}

	/** One actor with an accessor that records what it was asked to do, in order. */
	private static final class Stage
	{
		final L2Creature actor = mock(L2Creature.class);
		final L2Creature.AIAccessor accessor = mock(L2Creature.AIAccessor.class);
		final AtomicBoolean visible = new AtomicBoolean(true);
		final AtomicBoolean dead = new AtomicBoolean();
		/** What the accessor was asked: move, attack, cast. */
		final List<String> order = new ArrayList<>();
		final List<List<Integer>> moved = new ArrayList<>();
		/** What runs when the accessor is asked to attack; a step of the application that does something to the actor. */
		Runnable onAttack = () -> {};

		Stage()
		{
			when(actor.isVisible()).thenAnswer(invocation -> visible.get());
			when(actor.isDead()).thenAnswer(invocation -> dead.get());
			when(actor.hasAI()).thenReturn(true);
			when(accessor.getActor()).thenReturn(actor);
			doAnswer(invocation -> {
				order.add("move");
				moved.add(List.<Integer> of(invocation.getArgument(0), invocation.getArgument(1),
						invocation.getArgument(2)));
				return null;
			}).when(accessor).moveTo(anyInt(), anyInt(), anyInt());
			doAnswer(invocation -> {
				order.add("attack");
				onAttack.run();
				return null;
			}).when(accessor).doAttack(any(L2Creature.class));
			doAnswer(invocation -> {
				order.add("cast");
				return null;
			}).when(accessor).doCast(any(L2Skill.class));
		}
	}

	/** An AI that proposes apart and thinks whatever the test says. */
	private static final class ThoughtAI extends L2CreatureAI
	{
		Runnable thought = () -> {};
		int thoughts;

		ThoughtAI(L2Creature.AIAccessor accessor)
		{
			super(accessor);
		}

		@Override
		boolean proposesApart()
		{
			return true;
		}

		@Override
		protected void onEvtThink()
		{
			thoughts++;
			thought.run();
		}

		@Override
		protected void onEvtAttacked(L2Creature attacker)
		{
		}

		@Override
		protected void onIntentionIdle()
		{
		}

		void attack(L2Creature victim)
		{
			performAttack(victim);
		}

		void cast(L2Skill skill)
		{
			performCast(skill);
		}

		void castThen(L2Skill skill, Runnable onCast)
		{
			performCast(skill, onCast);
		}

		void target(L2Object target)
		{
			setActorTarget(target);
		}

		L2Object seenTarget()
		{
			return actorTarget();
		}

		void act(Runnable action)
		{
			performOnWorld(action);
		}

		void toPoint(int x, int y, int z)
		{
			moveTo(x, y, z);
		}

		void toPawn(L2Object pawn, int offset)
		{
			moveToPawn(pawn, offset);
		}
	}

	private static final class PlayerThoughtAI extends L2PlayerAI
	{
		int thoughts;

		PlayerThoughtAI(L2Creature.AIAccessor accessor)
		{
			super(accessor);
		}

		@Override
		protected void onEvtThink()
		{
			thoughts++;
		}
	}

	private static L2Creature visibleTarget()
	{
		L2Creature target = mock(L2Creature.class);
		when(target.isVisible()).thenReturn(true);
		return target;
	}

	/** Runs {@code body} with {@code rule} as the sight rule and puts the previous one back. */
	private static void withSight(BiPredicate<L2Creature, L2Object> rule, Runnable body)
	{
		BiPredicate<L2Creature, L2Object> before = AbstractAI.sight;
		AbstractAI.sight = rule;
		try
		{
			body.run();
		}
		finally
		{
			AbstractAI.sight = before;
		}
	}

	@Test
	void aThoughtIsAppliedAtOnceInTheSameTask()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> ai.toPoint(1, 2, 3);

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(ai.thoughts).isEqualTo(1);
		assertThat(stage.moved).containsExactly(List.of(1, 2, 3));
		assertThat(world.tasks).isEmpty();
	}

	@Test
	void theThoughtDoesNotMoveTheActorWhileItThinks()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicBoolean movedDuringThought = new AtomicBoolean();
		ai.thought = () -> {
			ai.toPoint(4, 5, 6);
			movedDuringThought.set(!stage.moved.isEmpty());
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(movedDuringThought).isFalse();
		assertThat(stage.moved).containsExactly(List.of(4, 5, 6));
	}

	@Test
	void aThoughtThatMovesTwiceMovesToTheLastPointOnly()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			ai.toPoint(2, 2, 2);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.moved).containsExactly(List.of(2, 2, 2));
	}

	@Test
	void aDeadActorDoesNotMove()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			stage.dead.set(true);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.moved).isEmpty();
	}

	@Test
	void anActorThatLeftTheWorldDoesNotMove()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			stage.visible.set(false);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.moved).isEmpty();
	}

	@Test
	void aTargetThatIsNotVisibleAnyMoreIsNotFollowed()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature target = mock(L2Creature.class);
		AtomicBoolean visible = new AtomicBoolean(true);
		when(target.isVisible()).thenAnswer(invocation -> visible.get());
		AtomicInteger asked = new AtomicInteger();
		withSight((actor, seen) -> {
			asked.incrementAndGet();
			return true;
		}, () -> {
			ai.thought = () -> {
				ai.toPawn(target, 40);
				visible.set(false);
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.moved).isEmpty();
		assertThat(asked).hasValue(0);
	}

	@Test
	void aTargetTheSightRuleHidesIsNotFollowed()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature target = visibleTarget();
		AtomicInteger asked = new AtomicInteger();
		withSight((actor, seen) -> {
			asked.incrementAndGet();
			return false;
		}, () -> {
			ai.thought = () -> ai.toPawn(target, 40);
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(asked).hasValue(1);
		assertThat(stage.moved).isEmpty();
	}

	@Test
	void aMoveToAPointAsksNoSightButStillDropsADeadActor()
	{
		Stage alive = new Stage();
		ThoughtAI aliveAi = new ThoughtAI(alive.accessor);
		Stage dead = new Stage();
		ThoughtAI deadAi = new ThoughtAI(dead.accessor);
		AtomicInteger asked = new AtomicInteger();
		withSight((actor, seen) -> {
			asked.incrementAndGet();
			return false;
		}, () -> {
			aliveAi.thought = () -> aliveAi.toPoint(7, 8, 9);
			deadAi.thought = () -> {
				deadAi.toPoint(7, 8, 9);
				dead.dead.set(true);
			};
			aliveAi.notifyEvent(CtrlEvent.EVT_THINK);
			deadAi.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(alive.moved).containsExactly(List.of(7, 8, 9));
		assertThat(dead.moved).isEmpty();
		assertThat(asked).hasValue(0);
	}

	@Test
	void aPlayersThoughtRunsAtOnceOnTheCaller()
	{
		Stage stage = new Stage();
		PlayerThoughtAI ai = new PlayerThoughtAI(stage.accessor);
		world.onWorldThread = false;

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(ai.thoughts).isEqualTo(1);
		assertThat(world.tasks).isEmpty();
	}

	@Test
	void anNpcThoughtAskedFromAnotherThreadIsATaskOfTheWorld()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> ai.toPoint(1, 2, 3);
		world.onWorldThread = false;

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(ai.thoughts).isZero();
		assertThat(world.tasks).hasSize(1);

		world.onWorldThread = true;
		world.runTasks();

		assertThat(ai.thoughts).isEqualTo(1);
		assertThat(stage.moved).containsExactly(List.of(1, 2, 3));
	}

	@Test
	void anAttackAndACastAreAppliedInTheOrderAsked()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.toPoint(1, 1, 1);
				ai.attack(victim);
				ai.cast(mock(L2Skill.class));
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).containsExactly("move", "attack", "cast");
	}

	@Test
	void aVictimTheSightRuleHidesIsNotHitButTheMoveStays()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();

		withSight((actor, seen) -> false, () -> {
			ai.thought = () -> {
				ai.attack(victim);
				ai.toPoint(3, 3, 3);
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).containsExactly("move");
	}

	@Test
	void aMoveTowardAPawnThatIsRefusedLeavesTheMoveBeforeIt()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature pawn = visibleTarget();

		withSight((actor, seen) -> false, () -> {
			ai.thought = () -> {
				ai.toPoint(4, 4, 4);
				ai.toPawn(pawn, 20);
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.moved).containsExactly(List.of(4, 4, 4));
	}

	@Test
	void anActorThatDiedDoesNotHitOrCast()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.attack(victim);
				ai.cast(mock(L2Skill.class));
				stage.dead.set(true);
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).isEmpty();
	}

	// rule 1 of the application: the actor is alive and in the world before every step, and its intention is the one the
	// think began with

	@Test
	void anApplicationStopsWhenTheActorDiesBetweenTwoSteps()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();
		stage.onAttack = () -> stage.dead.set(true);

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.attack(victim);
				ai.toPoint(1, 1, 1);
				ai.cast(mock(L2Skill.class));
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).containsExactly("attack");
	}

	@Test
	void anApplicationStopsWhenTheActorLeavesTheWorldBetweenTwoSteps()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();
		stage.onAttack = () -> stage.visible.set(false);

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.attack(victim);
				ai.toPoint(1, 1, 1);
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).containsExactly("attack");
	}

	@Test
	void aThoughtThatChangesItsOwnMindKeepsItsDecision()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			ai.setIntention(CtrlIntention.AI_INTENTION_IDLE);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.moved).containsExactly(List.of(1, 1, 1));
	}

	// rule 2: a step that changes the intention of the actor at once ends the application

	@Test
	void anApplicationStopsWhenAStepChangesTheIntention()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();
		stage.onAttack = () -> ai.setIntention(CtrlIntention.AI_INTENTION_IDLE);

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.attack(victim);
				ai.toPoint(2, 2, 2);
				ai.cast(mock(L2Skill.class));
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
		});

		assertThat(stage.order).containsExactly("attack");
	}

	@Test
	void anActionThatChangesTheIntentionEndsTheApplicationToo()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.act(() -> ai.setIntention(CtrlIntention.AI_INTENTION_IDLE));
			ai.toPoint(2, 2, 2);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.moved).isEmpty();
	}

	// rule 3: a think of the same NPC that is asked for during its think or its application is one think, the next task

	@Test
	void manyRequestsOfOneNpcDuringItsThoughtMakeOneLaterThought()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicInteger calls = new AtomicInteger();
		ai.thought = () -> {
			if (calls.incrementAndGet() == 1)
			{
				ai.notifyEvent(CtrlEvent.EVT_THINK);
				ai.notifyEvent(CtrlEvent.EVT_THINK);
				ai.notifyEvent(CtrlEvent.EVT_THINK);
				assertThat(ai.thoughts).as("not nested").isEqualTo(1);
			}
			ai.toPoint(calls.get(), 0, 0);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(world.tasks).hasSize(1);
		world.runTasks();

		assertThat(ai.thoughts).isEqualTo(2);
		assertThat(stage.moved).containsExactly(List.of(1, 0, 0), List.of(2, 0, 0));
	}

	@Test
	void aRequestOfOneNpcDuringItsApplicationIsTheNextTaskToo()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicBoolean asked = new AtomicBoolean();
		ai.thought = () -> {
			if (!asked.getAndSet(true))
				ai.act(() -> {
					ai.notifyEvent(CtrlEvent.EVT_THINK);
					ai.notifyEvent(CtrlEvent.EVT_THINK);
				});
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(ai.thoughts).isEqualTo(1);
		assertThat(world.tasks).hasSize(1);
		world.runTasks();

		assertThat(ai.thoughts).isEqualTo(2);
	}

	@Test
	void aThoughtThatWasQueuedAndIsAskedForAgainRunsOnce()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		world.onWorldThread = false;
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(world.tasks).hasSize(1);

		world.onWorldThread = true;
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		world.runTasks();

		assertThat(ai.thoughts).isEqualTo(1);
	}

	// rule 4: a think of another NPC that a think or an application asks for (a faction call, a quest) is the next task

	@Test
	void aThoughtOfAnotherNpcIsTheNextTaskOfTheWorld()
	{
		Stage first = new Stage();
		Stage second = new Stage();
		ThoughtAI a = new ThoughtAI(first.accessor);
		ThoughtAI b = new ThoughtAI(second.accessor);
		a.thought = () -> {
			a.toPoint(1, 1, 1);
			b.notifyEvent(CtrlEvent.EVT_THINK);
			assertThat(b.thoughts).as("not nested").isZero();
		};
		b.thought = () -> b.toPoint(2, 2, 2);

		a.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(first.moved).containsExactly(List.of(1, 1, 1));
		assertThat(second.moved).isEmpty();
		assertThat(world.tasks).hasSize(1);
		world.runTasks();

		assertThat(second.moved).containsExactly(List.of(2, 2, 2));
	}

	@Test
	void aThoughtOfAnotherNpcAskedByAnApplicationIsTheNextTaskOfTheWorld()
	{
		Stage first = new Stage();
		Stage second = new Stage();
		ThoughtAI a = new ThoughtAI(first.accessor);
		ThoughtAI b = new ThoughtAI(second.accessor);
		a.thought = () -> a.act(() -> b.notifyEvent(CtrlEvent.EVT_THINK));
		b.thought = () -> b.toPoint(2, 2, 2);

		a.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(b.thoughts).isZero();
		world.runTasks();

		assertThat(second.moved).containsExactly(List.of(2, 2, 2));
	}

	@Test
	void aThoughtOfAnotherNpcReachedFromAThoughtKeepsItsOwnDecision()
	{
		Stage first = new Stage();
		Stage second = new Stage();
		ThoughtAI a = new ThoughtAI(first.accessor);
		ThoughtAI b = new ThoughtAI(second.accessor);
		a.thought = () -> {
			b.toPoint(9, 9, 9);
			a.toPoint(1, 1, 1);
		};

		a.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(first.moved).containsExactly(List.of(1, 1, 1));
		// what is not the draft of the thinking AI goes straight to its accessor
		assertThat(second.moved).containsExactly(List.of(9, 9, 9));
	}

	@Test
	void aThoughtThatFailsLeavesNoDecisionBehindAndTheNextOneRuns()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicBoolean fail = new AtomicBoolean(true);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			if (fail.getAndSet(false))
				throw new IllegalStateException("a think that fails");
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(stage.moved).isEmpty();

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(stage.moved).containsExactly(List.of(1, 1, 1));
	}

	@Test
	void anActionIsHeldForTheApplicationAndKeepsItsPlaceInTheOrder()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		List<String> order = new ArrayList<>();
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			ai.act(() -> order.add("action after " + stage.order));
			ai.toPoint(2, 2, 2);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(order).containsExactly("action after [move]");
		assertThat(stage.order).containsExactly("move", "move");
	}

	@Test
	void anActionOfAnActorThatDiedIsNotRun()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicInteger ran = new AtomicInteger();
		ai.thought = () -> {
			ai.act(ran::incrementAndGet);
			stage.dead.set(true);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(ran).hasValue(0);
	}

	@Test
	void anActionOutsideAThoughtRunsAtOnce()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicInteger ran = new AtomicInteger();

		ai.act(ran::incrementAndGet);

		assertThat(ran).hasValue(1);
	}

	@Test
	void aCastIsMadeOnTheTargetTheThoughtAskedForAndTheOldTargetComesBack()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature old = mock(L2Creature.class);
		L2Creature ally = mock(L2Creature.class);
		when(ally.isVisible()).thenReturn(true);
		AtomicReference<L2Object> target = new AtomicReference<>(old);
		when(stage.actor.getTarget()).thenAnswer(invocation -> target.get());
		doAnswer(invocation -> {
			target.set(invocation.getArgument(0));
			return null;
		}).when(stage.actor).setTarget(any());
		List<L2Object> castAt = new ArrayList<>();
		doAnswer(invocation -> {
			castAt.add(target.get());
			return null;
		}).when(stage.accessor).doCast(any(L2Skill.class));
		ai.thought = () -> {
			// as the combat AIs do: the target is the ally for the moment of the cast only
			ai.target(ally);
			assertThat(ai.seenTarget()).isSameAs(ally);
			ai.cast(mock(L2Skill.class));
			ai.target(old);
			assertThat(ai.seenTarget()).isSameAs(old);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(castAt).containsExactly(ally);
		assertThat(target.get()).isSameAs(old);
	}

	@Test
	void whatACastChangesHappensJustBeforeTheCast()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> ai.castThen(mock(L2Skill.class), () -> stage.order.add("tick"));

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.order).containsExactly("tick", "cast");
	}

	@Test
	void whatACastChangesIsNotChangedWhenTheCastIsDropped()
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicInteger ticks = new AtomicInteger();
		ai.thought = () -> {
			ai.castThen(mock(L2Skill.class), ticks::incrementAndGet);
			stage.dead.set(true);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);

		assertThat(stage.order).isEmpty();
		assertThat(ticks).hasValue(0);
	}

	@Test
	void theCombatAIsProposeApartAndThePlayerAIDoesNot()
	{
		// no constructor: the real ones need a template and a self analysis, and this only reads the override
		assertThat(mock(L2AttackableAI.class, CALLS_REAL_METHODS).proposesApart()).isTrue();
		assertThat(mock(L2ControllableMobAI.class, CALLS_REAL_METHODS).proposesApart()).isTrue();
		assertThat(mock(L2SiegeGuardAI.class, CALLS_REAL_METHODS).proposesApart()).isTrue();
		assertThat(mock(L2FortSiegeGuardAI.class, CALLS_REAL_METHODS).proposesApart()).isTrue();
		assertThat(mock(L2NpcWalkerAI.class, CALLS_REAL_METHODS).proposesApart()).isTrue();
		assertThat(mock(L2PlayerAI.class, CALLS_REAL_METHODS).proposesApart()).isFalse();
	}
}
