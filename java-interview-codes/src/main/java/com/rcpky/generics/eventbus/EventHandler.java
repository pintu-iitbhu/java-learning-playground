package com.rcpky.generics.eventbus;

public interface EventHandler<T extends Event>{
    void handle(T event);
}
