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
package com.l2jfree.gameserver.event;

import java.util.function.Consumer;

import com.l2jfree.gameserver.WorldServices;
import com.l2jfree.gameserver.network.presentation.ClientPresenter;

/**
 * Where the world tells what happened in it. The clients of the players are told at once, on the thread that publishes,
 * in the order of publishing.
 */
public final class WorldEvents
{
	private Consumer<WorldEvent> _observer = event -> {};
	
	private WorldEvents()
	{
	}
	
	public static WorldEvents current()
	{
		return WorldServices.current().get(WorldEvents.class, WorldEvents::new);
	}
	
	/** Lets a scenario write down what happens; set before the world starts to move. */
	public void observe(Consumer<WorldEvent> observer)
	{
		_observer = observer;
	}
	
	public void publish(WorldEvent event)
	{
		_observer.accept(event);
		ClientPresenter.present(event);
	}
}
