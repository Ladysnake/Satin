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
package org.ladysnake.satinrenderlayer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.ladysnake.satin.api.event.EntitiesPreRenderCallback;
import org.ladysnake.satin.api.event.ShaderEffectRenderCallback;
import org.ladysnake.satin.api.managed.ManagedCoreShader;
import org.ladysnake.satin.api.managed.ManagedFramebuffer;
import org.ladysnake.satin.api.managed.ManagedShaderEffect;
import org.ladysnake.satin.api.managed.ShaderEffectManager;
import org.ladysnake.satin.api.managed.uniform.Uniform1f;
import org.ladysnake.satin.api.util.RenderLayerHelper;
import org.ladysnake.satintestcore.SatinTestCore;
import org.ladysnake.satintestcore.block.SatinTestBlocks;

@Mod(value = SatinTestCore.MOD_ID, dist = Dist.CLIENT)
public final class SatinRenderLayerTest {
    public static final String MOD_ID = "satinrenderlayer";

    public SatinRenderLayerTest(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        modBus.addListener(SatinRenderLayerTest::onCommonSetup);
        modBus.addListener(SatinRenderLayerTest::onRegisterRenderers);
        modBus.addListener(SatinRenderLayerTest::onEntityAttributes);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        RenderLayerHelper.registerBlockRenderLayer(SatinTestBlocks.DEBUG_BLOCK.get(), BLOCK_RENDER_LAYER);
        EntitiesPreRenderCallback.EVENT.register((camera, frustum, tickDelta) -> uniformSTime.set((ticks + tickDelta) * 0.05f));
        NeoForge.EVENT_BUS.addListener(SatinRenderLayerTest::onClientTick);
        ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
            MinecraftClient client = MinecraftClient.getInstance();
            illusionEffect.render(tickDelta);
            client.getFramebuffer().beginWrite(true);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);
            illusionBuffer.draw(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight(), false);
            illusionBuffer.clear();
            client.getFramebuffer().beginWrite(true);
            RenderSystem.disableBlend();
        });
    }

    /* * * * ManagedShaderEffect-based RenderLayer entity rendering * * * */

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<IronGolemEntity>> ILLUSION_GOLEM = ENTITY_TYPES.register("illusion_golem", id -> EntityType.Builder.create(IronGolemEntity::new, SpawnGroup.CREATURE).dimensions(EntityType.IRON_GOLEM.getWidth(), EntityType.IRON_GOLEM.getHeight()).build(id.toString()));

    public static final ManagedShaderEffect illusionEffect = ShaderEffectManager.getInstance().manage(Identifier.of("satinrenderlayer", "shaders/post/illusion.json"), effect -> effect.setUniformValue("ColorModulate", 1.2f, 0.7f, 0.2f, 1.0f));
    public static final ManagedFramebuffer illusionBuffer = illusionEffect.getTarget("final");

    public static final RenderLayer BLOCK_RENDER_LAYER = illusionBuffer.getRenderLayer(RenderLayer.getTranslucent());

    static {
        RenderLayerHelper.registerBlockRenderLayer(BLOCK_RENDER_LAYER);
    }

    /* * * * ManagedShaderProgram-based RenderLayer entity rendering * * * */

    public static final DeferredHolder<EntityType<?>, EntityType<WitherEntity>> RAINBOW_WITHER = ENTITY_TYPES.register("rainbow_wither", id -> EntityType.Builder.create((EntityType<WitherEntity> entityType, World world) -> {
        WitherEntity witherEntity = new WitherEntity(entityType, world);
        witherEntity.setAiDisabled(true);
        return witherEntity;
    }, SpawnGroup.CREATURE).dimensions(EntityType.WITHER.getWidth(), EntityType.WITHER.getHeight()).build(id.toString()));

    public static final ManagedCoreShader rainbow = ShaderEffectManager.getInstance().manageCoreShader(Identifier.of("satinrenderlayer", "rainbow"));
    private static final Uniform1f uniformSTime = rainbow.findUniform1f("STime");

    private static int ticks;

    private static void onClientTick(ClientTickEvent.Post event) {
        ticks++;
    }

    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ILLUSION_GOLEM.get(), IllusionGolemEntityRenderer::new);
        event.registerEntityRenderer(RAINBOW_WITHER.get(), RainbowWitherEntityRenderer::new);
    }

    public static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ILLUSION_GOLEM.get(), IronGolemEntity.createIronGolemAttributes().build());
        event.put(RAINBOW_WITHER.get(), WitherEntity.createWitherAttributes().build());
    }
}
