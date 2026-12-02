/*
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 */
package com.l2jfree.gameserver.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The save at logout runs off the world thread and the delete follows it on the world thread, whatever the write does.
 */
class DisconnectionBackgroundWriteTest
{
	/** Holds what it is given until the test lets it run, so that the order of the two threads is the test's. */
	private static final class Held implements Executor
	{
		final Queue<Runnable> held = new ArrayDeque<>();
		
		@Override
		public void execute(Runnable task)
		{
			held.add(task);
		}
		
		void runAll()
		{
			while (!held.isEmpty())
				held.poll().run();
		}
	}
	
	@Test
	@DisplayName("the continuation waits on the write and runs on the world executor")
	void continuationFollowsTheWriteOnTheWorldExecutor()
	{
		Held background = new Held();
		Held world = new Held();
		List<String> order = new ArrayList<>();
		
		Disconnection.writeThen("Hero", () -> {
			order.add("write");
			return true;
		}, background, world, () -> order.add("then"));
		
		assertThat(order).isEmpty();
		background.runAll();
		assertThat(order).containsExactly("write");
		assertThat(world.held).hasSize(1);
		world.runAll();
		assertThat(order).containsExactly("write", "then");
	}
	
	@Test
	@DisplayName("a write that does not commit is tried three times on the same copy, then the character is deleted anyway")
	void failedWriteIsRetriedThenTheContinuationStillRuns()
	{
		Held background = new Held();
		Held world = new Held();
		AtomicInteger calls = new AtomicInteger();
		AtomicInteger then = new AtomicInteger();
		BooleanSupplier neverCommits = () -> {
			calls.incrementAndGet();
			return false;
		};
		
		Disconnection.writeThen("Hero", neverCommits, background, world, then::incrementAndGet);
		background.runAll();
		world.runAll();
		
		assertThat(calls).hasValue(3);
		assertThat(then).hasValue(1);
	}
	
	@Test
	@DisplayName("a write that commits on the second attempt stops there")
	void retryStopsAtTheFirstCommit()
	{
		Held background = new Held();
		Held world = new Held();
		AtomicInteger calls = new AtomicInteger();
		
		Disconnection.writeThen("Hero", () -> calls.incrementAndGet() == 2, background, world, () -> {
		});
		background.runAll();
		
		assertThat(calls).hasValue(2);
	}
	
	@Test
	@DisplayName("a write that throws does not keep the continuation from running")
	void throwingWriteStillContinues()
	{
		Held background = new Held();
		Held world = new Held();
		AtomicInteger then = new AtomicInteger();
		
		Disconnection.writeThen("Hero", () -> {
			throw new IllegalStateException("database is gone");
		}, background, world, then::incrementAndGet);
		background.runAll();
		world.runAll();
		
		assertThat(then).hasValue(1);
	}
	
	@Test
	@DisplayName("a closed background pool does not lose the claimed row: the write runs in place, then the continuation")
	void closedPoolWritesInPlace()
	{
		Held world = new Held();
		List<String> order = new ArrayList<>();
		Executor closed = task -> {
			throw new RejectedExecutionException("stopping");
		};
		
		Disconnection.writeThen("Hero", () -> {
			order.add("write");
			return true;
		}, closed, world, () -> order.add("then"));
		
		assertThat(order).containsExactly("write", "then");
		assertThat(world.held).isEmpty();
	}
}
