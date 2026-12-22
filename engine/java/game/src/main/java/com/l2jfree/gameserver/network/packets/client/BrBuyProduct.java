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
package com.l2jfree.gameserver.network.packets.client;

import com.l2jfree.gameserver.gameobjects.L2Player;
import com.l2jfree.gameserver.network.packets.PacketReader;
import com.l2jfree.gameserver.network.packets.Session;
import com.l2jfree.gameserver.network.packets.server.ExBrBuyProduct;

/** [C] D0:68 BR_BuyProduct ch[dd] */
public record BrBuyProduct()
{
	//private int				_unk1, _unk2;
	
	public static BrBuyProduct read(PacketReader in)
	{
		/*_unk1 = */in.readD();
		/*_unk2 = */in.readD();
		return new BrBuyProduct();
	}
	
	public void handle(Session session)
	{
		L2Player player = session.player();
		if (player == null)
			return;
		
		session.send(new ExBrBuyProduct(ExBrBuyProduct.RESULT_WRONG_PRODUCT));
		
		// no AF here
	}
}
