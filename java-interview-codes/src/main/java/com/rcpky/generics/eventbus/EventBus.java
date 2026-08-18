package com.rcpky.generics.eventbus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EventBus {

    private final HashMap<Class<? extends Event>, List<EventHandler<? extends Event>>> handlers= new HashMap<>();


    public <T extends Event> void registerHandler(EventHandler<T> handler, Class<T> eventType) {
        handlers.computeIfAbsent(
                eventType,
                k -> new ArrayList<>())
                .add(handler);
    }

    public <T extends Event> void publish(T event) {
        boolean handled = false;
        Class<?> eventClass = event.getClass();
        while (eventClass != null && Event.class.isAssignableFrom(eventClass)) {
            List<EventHandler<? extends Event>> eventHandlers = this.handlers.get(eventClass);
            if (eventHandlers != null) {
                for (EventHandler<? extends Event> handler : eventHandlers) {
                    inVokeHandler(handler, event);
                }
                handled = true;
            }
            eventClass = eventClass.getSuperclass();
        }
        if (!handled) {
            System.out.println("No handlers found for event: " + event.getClass().getName());
        }
    }

    private <T extends Event> void inVokeHandler(EventHandler<? extends Event> handler, T event) {
        invokeHandlerUnchecked(handler, event);
    }

    @SuppressWarnings("unchecked")
    private <T extends Event> void invokeHandlerUnchecked(EventHandler<? extends Event> handler, T event){

        EventHandler<T> handler1 = (EventHandler<T>) handler;
        handler1.handle(event);
    }

}
