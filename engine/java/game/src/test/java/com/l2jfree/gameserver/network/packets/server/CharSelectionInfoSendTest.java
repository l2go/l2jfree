/*
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 */
package com.l2jfree.gameserver.network.packets.server;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.l2jfree.gameserver.network.packets.L2ServerPacket;

/** The list of characters is read and sent off the world thread, and what followed it still follows it. */
class CharSelectionInfoSendTest
{
	private final Queue<Runnable> background = new ArrayDeque<>();
	private final Executor held = background::add;
	private final List<String> order = new ArrayList<>();
	
	@Test
	@DisplayName("nothing is read on the caller, the list is sent, then the follow-up runs")
	void readsOffTheCallerThenSendsThenFollowsUp()
	{
		L2ServerPacket packet = null;
		CharSelectionInfo.loadThenSend(() -> {
			order.add("load");
			return packet;
		}, sent -> order.add("send"), () -> order.add("afterwards"), held);
		
		assertThat(order).isEmpty();
		background.poll().run();
		assertThat(order).containsExactly("load", "send", "afterwards");
	}
	
	@Test
	@DisplayName("a list that cannot be read is not sent, and the follow-up still runs")
	void failedLoadStillFollowsUp()
	{
		CharSelectionInfo.loadThenSend(() -> {
			throw new IllegalStateException("database is gone");
		}, sent -> order.add("send"), () -> order.add("afterwards"), held);
		
		background.poll().run();
		assertThat(order).containsExactly("afterwards");
	}
}
