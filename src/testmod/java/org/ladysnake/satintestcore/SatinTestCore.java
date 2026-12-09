/*
 * Satin
 * Copyright (C) 2019-2024 Ladysnake
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; If not, see <https://www.gnu.org/licenses>.
 */
package org.ladysnake.satintestcore;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.ladysnake.satintestcore.block.SatinTestBlocks;
import org.ladysnake.satintestcore.item.SatinTestItems;

@Mod(SatinTestCore.MOD_ID)
public class SatinTestCore {
    public static final String MOD_ID = "satintestcore";

    public SatinTestCore(IEventBus modBus) {
        SatinTestBlocks.BLOCKS.register(modBus);
        SatinTestItems.ITEMS.register(modBus);
    }
}
