package com.rcpky.generics.eventbus;

public class UserCreatedEvent implements  Event {
    private Long userId;

    public UserCreatedEvent(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

}
