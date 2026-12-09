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
package org.ladysnake.satincustomformattest;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.util.Identifier;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform4f;
import org.ladysnake.satintestcore.SatinTestCore;
import org.ladysnake.satintestcore.item.SatinTestItems;

@Mod(value = SatinTestCore.MOD_ID, dist = Dist.CLIENT)
public final class SatinCustomFormatTest {
    public static final String MOD_ID = "satincustomformattest";

    private boolean renderingBlit = false;
    // this shader has the same overall effect as Minecraft's blit,
    // but blits the texture around between various framebuffer formats
    private final ManagedShaderEffect testShader = ShaderEffectManager.getInstance().manage(Identifier.of(MOD_ID, "shaders/post/blit.json"));
    // note that this is applied ~4x, so may be more intense than expected.
    private final Uniform4f color = testShader.findUniform4f("ColorModulate");

    public SatinCustomFormatTest(IEventBus modBus) {
        modBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
            if (renderingBlit) {
                testShader.render(tickDelta);
            }
        });
        SatinTestItems.DEBUG_ITEM.get().registerDebugMode(MOD_ID, (world, player, hand) -> {
            if (world.isClient) {
                renderingBlit = !renderingBlit;
                color.set((float) Math.random() * 0.5f + 0.75f, (float) Math.random() * 0.5f + 0.75f, (float) Math.random() * 0.5f + 0.75f, 1.0f);
            }
        });
    }
}

