package com.rcpky.functionalProgramming.functionalInterfaces.custom_consumer;

@FunctionalInterface
public interface UserConsumer {
    void accept(User t);

    default UserConsumer andThen(UserConsumer after) {
        return (User t) -> {
            accept(t);
            after.accept(t);
        };
    }
}
