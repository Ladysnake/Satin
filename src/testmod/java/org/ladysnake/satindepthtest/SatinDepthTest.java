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
package org.ladysnake.satindepthtest;

import net.minecraft.client.MinecraftClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.ladysnake.satin.api.event.PostWorldRenderCallbackV2;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satintestcore.SatinTestCore;
import org.ladysnake.satintestcore.item.SatinTestItems;

@Mod(value = SatinTestCore.MOD_ID, dist = Dist.CLIENT)
public class SatinDepthTest {
    public static final String MOD_ID = "satindepthtest";

    public SatinDepthTest(IEventBus modBus) {
        modBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        SatinDepthTest.init();
    }

    private static void init() {
        ShaderEffectRenderCallback.EVENT.register(DepthFx.INSTANCE);
        PostWorldRenderCallbackV2.EVENT.register(DepthFx.INSTANCE);
        NeoForge.EVENT_BUS.addListener(SatinDepthTest::onClientTick);
        SatinTestItems.DEBUG_ITEM.get().registerDebugMode(MOD_ID, (world, player, hand) -> {
            if (world.isClient) {
                DepthFx.INSTANCE.testShader.release();
            }
        });
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        DepthFx.INSTANCE.onEndTick(MinecraftClient.getInstance());
    }
}
