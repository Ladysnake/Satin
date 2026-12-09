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
package org.ladysnake.satintestcore.item;

import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ladysnake.satintestcore.SatinTestCore;
import org.ladysnake.satintestcore.block.SatinTestBlocks;

public class SatinTestItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SatinTestCore.MOD_ID);

    public static final DeferredItem<DebugItem> DEBUG_ITEM =
            ITEMS.register("debug_item", () -> new DebugItem(new Item.Settings()));

    public static final DeferredItem<BlockItem> DEBUG_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("debug_block", SatinTestBlocks.DEBUG_BLOCK);
}
