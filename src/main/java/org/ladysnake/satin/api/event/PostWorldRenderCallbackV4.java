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
package org.ladysnake.satin.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

@FunctionalInterface
public interface PostWorldRenderCallbackV4 {
    /**
     * Fired after Minecraft has rendered everything in the world, before it renders hands, HUDs and GUIs.
     *
     * Same as {@link PostWorldRenderCallbackV3}, but the depth map is only frozen when any listener requests
     * it through {@link #requestsDepth}.
     */
    Event<PostWorldRenderCallbackV4> EVENT = EventFactory.createArrayBacked(PostWorldRenderCallbackV4.class,
            (listeners) -> {
                ListenerHolder.LISTENERS = listeners;
                return (matrices, projectionMat, modelViewMath, camera, tickDelta) -> {
                    PostWorldRenderCallbackV3.EVENT.invoker().onWorldRendered(matrices, projectionMat, modelViewMath, camera, tickDelta);
                    for (PostWorldRenderCallbackV4 handler : listeners) {
                        handler.onWorldRendered(matrices, projectionMat, modelViewMath, camera, tickDelta);
                    }
                };
            });

    /**
     * @param posingStack a blank {@link MatrixStack} that can be used for rendering custom elements
     * @param projectionMat the base projection matrix for world rendering
     * @param modelViewMat the model-view matrix corresponding to the camera's perspective
     * @param camera the camera from which perspective the world is being rendered
     * @param tickDelta fraction of time between two consecutive ticks (before 0 and 1)
     */
    void onWorldRendered(MatrixStack posingStack, Matrix4f projectionMat, Matrix4f modelViewMat, Camera camera, float tickDelta);

    /**
     * Whether the still depth map should be frozen this frame.
     */
    default boolean requestsDepth(MatrixStack posingStack, Matrix4f projectionMat, Matrix4f modelViewMat, Camera camera, float tickDelta) {
        return false;
    }

    static boolean anyRequestsDepth(MatrixStack posingStack, Matrix4f projectionMat, Matrix4f modelViewMat, Camera camera, float tickDelta) {
        for (PostWorldRenderCallbackV4 handler : ListenerHolder.LISTENERS) {
            if (handler.requestsDepth(posingStack, projectionMat, modelViewMat, camera, tickDelta)) {
                return true;
            }
        }
        return false;
    }

    static boolean hasListeners() {
        return ListenerHolder.LISTENERS.length > 0;
    }

    final class ListenerHolder {
        private static PostWorldRenderCallbackV4[] LISTENERS = new PostWorldRenderCallbackV4[0];

        private ListenerHolder() {
        }
    }
}
