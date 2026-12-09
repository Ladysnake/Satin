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
package org.ladysnake.satintestcore.block;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ladysnake.satintestcore.SatinTestCore;

public class SatinTestBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SatinTestCore.MOD_ID);

    public static final DeferredBlock<Block> DEBUG_BLOCK = BLOCKS.register("debug_block",
            () -> new Block(Block.Settings.copy(Blocks.AMETHYST_BLOCK)));
}
