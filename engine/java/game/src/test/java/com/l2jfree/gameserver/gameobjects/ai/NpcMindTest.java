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
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiPredicate;

import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.gameobjects.L2Creature;
import com.l2jfree.gameserver.gameobjects.L2Npc;
import com.l2jfree.gameserver.gameobjects.L2Object;
import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.gameobjects.instance.L2NpcWalkerInstance;
import com.l2jfree.gameserver.model.L2NpcWalkerNode;
import com.l2jfree.gameserver.model.quest.Quest;
import com.l2jfree.gameserver.model.skills.L2Skill;

/**
 * The think of an NPC is prepared on {@code l2jfree-npc} and applied on {@code l2jfree-world}. No geodata is raised:
 * the sight rule goes through the seam of {@link AbstractAI}.
 */
class NpcMindTest
{
	private static final String NPC = "l2jfree-npc";
	private static final String WORLD = "l2jfree-world";
	private static final long SECONDS = 5;

	/** One actor with an accessor that records where and what it was asked to move. */
	private static final class Stage
	{
		final L2Creature actor = mock(L2Creature.class);
		final L2Creature.AIAccessor accessor = mock(L2Creature.AIAccessor.class);
		final AtomicBoolean visible = new AtomicBoolean(true);
		final AtomicBoolean dead = new AtomicBoolean();
		final List<String> movedOn = new CopyOnWriteArrayList<>();
		/** What the accessor was asked, in order: move, attack, cast. */
		final List<String> order = new CopyOnWriteArrayList<>();
		final List<String> attackedOn = new CopyOnWriteArrayList<>();
		final List<String> castOn = new CopyOnWriteArrayList<>();
		final List<List<Integer>> moved = new CopyOnWriteArrayList<>();
		final Semaphore seen = new Semaphore(0);

		Stage()
		{
			when(actor.isVisible()).thenAnswer(invocation -> visible.get());
			when(actor.isDead()).thenAnswer(invocation -> dead.get());
			when(actor.hasAI()).thenReturn(true);
			when(accessor.getActor()).thenReturn(actor);
			doAnswer(invocation -> {
				movedOn.add(Thread.currentThread().getName());
				order.add("move");
				moved.add(List.<Integer> of(invocation.getArgument(0), invocation.getArgument(1),
						invocation.getArgument(2)));
				seen.release();
				return null;
			}).when(accessor).moveTo(anyInt(), anyInt(), anyInt());
			doAnswer(invocation -> {
				attackedOn.add(Thread.currentThread().getName());
				order.add("attack");
				seen.release();
				return null;
			}).when(accessor).doAttack(any(L2Creature.class));
			doAnswer(invocation -> {
				castOn.add(Thread.currentThread().getName());
				order.add("cast");
				seen.release();
				return null;
			}).when(accessor).doCast(any(L2Skill.class));
		}

		void awaitMoves(int count) throws InterruptedException
		{
			assertThat(seen.tryAcquire(count, SECONDS, TimeUnit.SECONDS)).isTrue();
		}
	}

	/** An AI that proposes apart and thinks whatever the test says. */
	private static final class ThoughtAI extends L2CreatureAI
	{
		volatile Runnable thought = () -> {};
		final List<String> thoughtOn = new CopyOnWriteArrayList<>();
		final List<String> attackedOn = new CopyOnWriteArrayList<>();
		final AtomicInteger dropped = new AtomicInteger();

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
			thoughtOn.add(Thread.currentThread().getName());
			thought.run();
		}

		@Override
		protected void onEvtAttacked(L2Creature attacker)
		{
			attackedOn.add(Thread.currentThread().getName());
		}

		@Override
		protected void onIntentionIdle()
		{
		}

		@Override
		void onDecisionDropped()
		{
			dropped.incrementAndGet();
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
		final List<String> thoughtOn = new CopyOnWriteArrayList<>();

		PlayerThoughtAI(L2Creature.AIAccessor accessor)
		{
			super(accessor);
		}

		@Override
		protected void onEvtThink()
		{
			thoughtOn.add(Thread.currentThread().getName());
		}
	}

	private static final class RecordingQuest extends Quest
	{
		final List<String> seenOn = new CopyOnWriteArrayList<>();

		RecordingQuest()
		{
			super(0, "NpcMindTestQuest", "a quest that records the thread it ran on");
		}

		@Override
		public String onAdvEvent(String event, L2Npc npc, L2Player player)
		{
			seenOn.add(Thread.currentThread().getName());
			return null;
		}
	}

	/**
	 * Waits until every think queued so far has been prepared and applied. The NPC thread is one thread, so a think of
	 * another AI starts only after the earlier ones, and their application, are over.
	 */
	private static void drain() throws InterruptedException
	{
		Stage other = new Stage();
		ThoughtAI ai = new ThoughtAI(other.accessor);
		CountDownLatch done = new CountDownLatch(1);
		ai.thought = done::countDown;
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		assertThat(done.await(SECONDS, TimeUnit.SECONDS)).isTrue();
	}

	private static void await(CountDownLatch latch)
	{
		try
		{
			assertThat(latch.await(SECONDS, TimeUnit.SECONDS)).isTrue();
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

	private static L2Creature visibleTarget()
	{
		L2Creature target = mock(L2Creature.class);
		when(target.isVisible()).thenReturn(true);
		return target;
	}

	/** Runs {@code body} with {@code rule} as the sight rule and puts the previous one back. */
	private static void withSight(BiPredicate<L2Creature, L2Object> rule, ThrowingBody body) throws Exception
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

	private interface ThrowingBody
	{
		void run() throws Exception;
	}

	@Test
	void aThoughtIsPreparedOnTheNpcThreadAndAppliedOnTheWorldThread() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> ai.toPoint(1, 2, 3);

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(1);

		assertThat(ai.thoughtOn).containsExactly(NPC);
		assertThat(stage.movedOn).containsExactly(WORLD);
		assertThat(stage.moved).containsExactly(List.of(1, 2, 3));
	}

	@Test
	void theThreadThatPreparesNeverMovesTheActor() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicBoolean movedDuringThought = new AtomicBoolean();
		ai.thought = () -> {
			ai.toPoint(4, 5, 6);
			movedDuringThought.set(!stage.moved.isEmpty());
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(1);

		assertThat(movedDuringThought).isFalse();
		assertThat(stage.movedOn).doesNotContain(NPC);
	}

	@Test
	void aDeadActorDoesNotMove() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			stage.dead.set(true);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		drain();

		assertThat(stage.moved).isEmpty();
	}

	@Test
	void anActorThatLeftTheWorldDoesNotMove() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			stage.visible.set(false);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		drain();

		assertThat(stage.moved).isEmpty();
	}

	@Test
	void aTargetThatIsNotVisibleAnyMoreIsNotFollowed() throws Exception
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
			drain();
		});

		assertThat(stage.moved).isEmpty();
		assertThat(asked).hasValue(0);
	}

	@Test
	void aTargetTheSightRuleHidesIsNotFollowed() throws Exception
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
			drain();
		});

		assertThat(asked).hasValue(1);
		assertThat(stage.moved).isEmpty();
		assertThat(stage.movedOn).isEmpty();
	}

	@Test
	void aMoveToAPointAsksNoSightButStillDropsADeadActor() throws Exception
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
			alive.awaitMoves(1);
			drain();
		});

		assertThat(alive.moved).containsExactly(List.of(7, 8, 9));
		assertThat(dead.moved).isEmpty();
		assertThat(asked).hasValue(0);
	}

	@Test
	void aPlayersThoughtRunsOnTheThreadThatCalled() throws Exception
	{
		L2Player player = mock(L2Player.class);
		when(player.isVisible()).thenReturn(true);
		when(player.hasAI()).thenReturn(true);
		L2Creature.AIAccessor accessor = mock(L2Creature.AIAccessor.class);
		when(accessor.getActor()).thenReturn(player);
		PlayerThoughtAI ai = new PlayerThoughtAI(accessor);

		Thread caller = new Thread(() -> ai.notifyEvent(CtrlEvent.EVT_THINK), "somebody-else");
		caller.start();
		caller.join(SECONDS * 1000);

		assertThat(ai.thoughtOn).containsExactly("somebody-else");
		assertThat(ai.proposesApart()).isFalse();
	}

	@Test
	void anEventThatIsNotAThoughtStaysOnTheThreadThatCalled() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);

		Thread caller = new Thread(() -> ai.notifyEvent(CtrlEvent.EVT_ATTACKED, mock(L2Creature.class)), "somebody-else");
		caller.start();
		caller.join(SECONDS * 1000);

		assertThat(ai.attackedOn).containsExactly("somebody-else");
	}

	@Test
	void twoThoughtsInARowApplyOnlyTheLaterPoint() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		CountDownLatch firstStarted = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		AtomicInteger calls = new AtomicInteger();
		ai.thought = () -> {
			if (calls.incrementAndGet() == 1)
			{
				firstStarted.countDown();
				await(release);
				ai.toPoint(1, 1, 1);
			}
			else
				ai.toPoint(2, 2, 2);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		await(firstStarted);
		// the first think is still running; the second is queued behind it
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		release.countDown();
		stage.awaitMoves(1);
		drain();

		assertThat(stage.moved).containsExactly(List.of(2, 2, 2));
		assertThat(ai.dropped).hasValue(1);
	}

	@Test
	void anAttackAndACastAreAppliedOnTheWorldThreadInTheOrderAsked() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature victim = visibleTarget();
		L2Skill skill = mock(L2Skill.class);
		AtomicBoolean actedDuringThought = new AtomicBoolean();

		withSight((actor, seen) -> true, () -> {
			ai.thought = () -> {
				ai.toPoint(1, 1, 1);
				ai.attack(victim);
				ai.cast(skill);
				actedDuringThought.set(!stage.order.isEmpty());
			};
			ai.notifyEvent(CtrlEvent.EVT_THINK);
			stage.awaitMoves(3);
		});

		assertThat(actedDuringThought).isFalse();
		assertThat(stage.order).containsExactly("move", "attack", "cast");
		assertThat(stage.attackedOn).containsExactly(WORLD);
		assertThat(stage.castOn).containsExactly(WORLD);
		assertThat(ai.dropped).hasValue(0);
	}

	@Test
	void aVictimTheSightRuleHidesIsNotHitButTheMoveStays() throws Exception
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
			stage.awaitMoves(1);
			drain();
		});

		assertThat(stage.order).containsExactly("move");
		assertThat(ai.dropped).hasValue(1);
	}

	@Test
	void aMoveTowardAPawnThatIsRefusedLeavesTheMoveBeforeIt() throws Exception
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
			stage.awaitMoves(1);
			drain();
		});

		assertThat(stage.moved).containsExactly(List.of(4, 4, 4));
	}

	@Test
	void anActorThatDiedDoesNotHitOrCast() throws Exception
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
			drain();
		});

		assertThat(stage.order).isEmpty();
		assertThat(ai.dropped).hasValue(1);
	}

	@Test
	void anActionIsHeldForTheWorldThreadAndKeepsItsPlaceInTheOrder() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		List<String> actedOn = new CopyOnWriteArrayList<>();
		AtomicBoolean actedDuringThought = new AtomicBoolean();
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			ai.act(() -> {
				stage.order.add("act");
				actedOn.add(Thread.currentThread().getName());
				stage.seen.release();
			});
			ai.toPoint(2, 2, 2);
			actedDuringThought.set(stage.order.contains("act"));
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(3);

		assertThat(actedDuringThought).isFalse();
		assertThat(stage.order).containsExactly("move", "act", "move");
		assertThat(actedOn).containsExactly(WORLD);
	}

	@Test
	void anActionOfAnActorThatDiedIsNotRun() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.act(() -> stage.order.add("act"));
			stage.dead.set(true);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		drain();

		assertThat(stage.order).isEmpty();
	}

	@Test
	void anActionOutsideAThoughtRunsAtOnceOnTheCaller()
	{
		ThoughtAI ai = new ThoughtAI(new Stage().accessor);
		List<String> ranOn = new CopyOnWriteArrayList<>();

		ai.act(() -> ranOn.add(Thread.currentThread().getName()));

		assertThat(ranOn).containsExactly(Thread.currentThread().getName());
	}

	@Test
	void aChangeOfIntentionFromOutsideDropsTheDecisionOnItsWay() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		ai.thought = () -> {
			started.countDown();
			await(release);
			ai.toPoint(1, 1, 1);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		await(started);
		ai.setIntention(CtrlIntention.AI_INTENTION_IDLE);
		release.countDown();
		drain();

		assertThat(stage.moved).isEmpty();
		assertThat(ai.dropped).hasValue(1);
	}

	@Test
	void aWalkerWhoseMoveWasDroppedGoesBackOneNodeAndTriesAgain() throws Exception
	{
		L2NpcWalkerAI walker = mock(L2NpcWalkerAI.class, CALLS_REAL_METHODS);
		L2NpcWalkerInstance actor = mock(L2NpcWalkerInstance.class);
		when(actor.isMoving()).thenReturn(false);
		doReturn(actor).when(walker).getActor();
		set(walker, "_route", new L2NpcWalkerNode[3]);
		set(walker, "_currentPos", 0);
		set(walker, "_walkingToNextPoint", true);

		walker.onDecisionDropped();

		assertThat(walker.isWalkingToNextPoint()).isFalse();
		assertThat(get(walker, "_currentPos")).isEqualTo(2);
	}

	/** The walker is a mock without its constructor, so its private state is set where the class keeps it. */
	private static void set(Object target, String field, Object value) throws Exception
	{
		Field f = L2NpcWalkerAI.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(target, value);
	}

	private static Object get(Object target, String field) throws Exception
	{
		Field f = L2NpcWalkerAI.class.getDeclaredField(field);
		f.setAccessible(true);
		return f.get(target);
	}

	@Test
	void aThoughtThatFailsLeavesNoDecisionBehind() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			throw new IllegalStateException("a think that fails half way");
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		drain();
		assertThat(stage.moved).isEmpty();

		// the next think starts from an empty draft
		ai.thought = () -> ai.toPoint(5, 5, 5);
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(1);

		assertThat(stage.moved).containsExactly(List.of(5, 5, 5));
	}

	@Test
	void aThoughtThatEntersAgainJoinsTheRunningOne() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		AtomicInteger depth = new AtomicInteger();
		ai.thought = () -> {
			if (depth.incrementAndGet() == 1)
			{
				ai.toPoint(1, 1, 1);
				ai.notifyEvent(CtrlEvent.EVT_THINK);
			}
			else
				ai.toPoint(7, 7, 7);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(1);
		drain();

		assertThat(ai.thoughtOn).containsExactly(NPC, NPC);
		assertThat(stage.moved).containsExactly(List.of(7, 7, 7));
	}

	@Test
	void aThoughtOfAnotherAiReachedFromAThoughtKeepsItsOwnDecision() throws Exception
	{
		Stage first = new Stage();
		Stage second = new Stage();
		ThoughtAI ai = new ThoughtAI(first.accessor);
		ThoughtAI other = new ThoughtAI(second.accessor);
		other.thought = () -> other.toPoint(9, 9, 9);
		ai.thought = () -> {
			ai.toPoint(1, 1, 1);
			other.notifyEvent(CtrlEvent.EVT_THINK);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		first.awaitMoves(1);
		second.awaitMoves(1);
		drain();

		assertThat(first.moved).containsExactly(List.of(1, 1, 1));
		assertThat(second.moved).containsExactly(List.of(9, 9, 9));
		assertThat(other.thoughtOn).containsExactly(NPC);
	}

	@Test
	void aCastIsMadeOnTheTargetTheThoughtAskedForAndTheOldTargetComesBack() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		L2Creature old = mock(L2Creature.class);
		L2Creature ally = mock(L2Creature.class);
		when(ally.isVisible()).thenReturn(true);
		AtomicReference<L2Object> target = new AtomicReference<>(old);
		when(stage.actor.getTarget()).thenAnswer(invocation -> target.get());
		List<String> targetSetOn = new CopyOnWriteArrayList<>();
		doAnswer(invocation -> {
			targetSetOn.add(Thread.currentThread().getName());
			target.set(invocation.getArgument(0));
			return null;
		}).when(stage.actor).setTarget(any());
		List<L2Object> castAt = new CopyOnWriteArrayList<>();
		doAnswer(invocation -> {
			castAt.add(target.get());
			stage.seen.release();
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
		stage.awaitMoves(1);
		drain();

		assertThat(castAt).containsExactly(ally);
		assertThat(target.get()).isSameAs(old);
		// the actor's target is written by the world thread only, in the order the think wrote it
		assertThat(targetSetOn).containsOnly(WORLD);
	}

	@Test
	void whatACastChangesHappensOnTheWorldThreadJustBeforeTheCast() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		ai.thought = () -> ai.castThen(mock(L2Skill.class), () -> {
			stage.order.add("tick on " + Thread.currentThread().getName());
		});

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		stage.awaitMoves(1);
		drain();

		assertThat(stage.order).containsExactly("tick on " + WORLD, "cast");
	}

	@Test
	void whatACastChangesIsNotChangedWhenTheCastIsDropped() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		CountDownLatch firstStarted = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		AtomicInteger calls = new AtomicInteger();
		AtomicInteger ticks = new AtomicInteger();
		ai.thought = () -> {
			if (calls.incrementAndGet() == 1)
			{
				firstStarted.countDown();
				await(release);
				ai.castThen(mock(L2Skill.class), ticks::incrementAndGet);
			}
			else
				ai.toPoint(2, 2, 2);
		};

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		await(firstStarted);
		ai.notifyEvent(CtrlEvent.EVT_THINK);
		release.countDown();
		stage.awaitMoves(1);
		drain();

		assertThat(stage.castOn).isEmpty();
		assertThat(ticks).hasValue(0);
	}

	@Test
	void aQuestCalledFromAThoughtSeesTheNpcThread() throws Exception
	{
		Stage stage = new Stage();
		ThoughtAI ai = new ThoughtAI(stage.accessor);
		RecordingQuest quest = new RecordingQuest();
		ai.thought = () -> quest.notifyEvent("event", null, null);

		ai.notifyEvent(CtrlEvent.EVT_THINK);
		drain();

		assertThat(quest.seenOn).containsExactly(NPC);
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
