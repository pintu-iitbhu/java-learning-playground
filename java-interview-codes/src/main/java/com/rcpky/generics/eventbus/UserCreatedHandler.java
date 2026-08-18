package com.rcpky.generics.eventbus;

public class UserCreatedHandler implements EventHandler<UserCreatedEvent> {
    @Override
    public void handle(UserCreatedEvent event) {
        System.out.println("UserCreatedHandler: " + event.getUserId());
    }
}
