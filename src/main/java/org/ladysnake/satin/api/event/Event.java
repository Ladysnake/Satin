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

import java.lang.reflect.Array;
import java.util.Arrays;

// stub!!
public final class Event<T> {
    private final InvokerFactory<T> invokerFactory;
    private final Object lock = new Object();
    private T[] listeners;
    private volatile T invoker;

    @SuppressWarnings("unchecked")
    Event(Class<T> type, InvokerFactory<T> invokerFactory) {
        this.invokerFactory = invokerFactory;
        this.listeners = (T[]) Array.newInstance(type, 0);
        this.invoker = invokerFactory.apply(this.listeners);
    }

    public void register(T listener) {
        synchronized (this.lock) {
            this.listeners = Arrays.copyOf(this.listeners, this.listeners.length + 1);
            this.listeners[this.listeners.length - 1] = listener;
            this.invoker = this.invokerFactory.apply(this.listeners);
        }
    }

    public T invoker() {
        return this.invoker;
    }

    @FunctionalInterface
    public interface InvokerFactory<T> {
        T apply(T[] listeners);
    }
}
