package com.rcpky.functionalProgramming.functionalInterfaces.custom_consumer;


import java.util.function.Consumer;

public class CustomConsumerExample {

    public static void main(String[] args) {

        UserConsumer printUser= user -> System.out.println("User Name is "+user.getName());
        UserConsumer logUser= user -> System.out.println("User Age is "+ user.getAge());

        UserConsumer printAndLogUser= printUser.andThen(logUser);

        printUser.accept(new User("Pintu", 25));
        logUser.accept(new User("Prateek", 25));
        printAndLogUser.accept(new User("Mishra", 25));


        Consumer<User> printUser2= user -> System.out.println("User Name is "+user.getName());
        Consumer<User> logUser2= user -> System.out.println("User Age is "+ user.getAge());

        Consumer<User> printAndLogUser2= printUser2.andThen(logUser2);

        printUser2.accept(new User("Pintu", 25));
        logUser2.accept(new User("Prateek", 25));
        printAndLogUser2.accept(new User("Mishra", 25));

    }
}
