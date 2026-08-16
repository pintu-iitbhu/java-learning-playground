package com.rcpky.functionalProgramming.functionalInterfaces.custom_predicate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


public class UserPredicateExample {

    public static List<User> filterUsers(List<User> users, UserPredicate predicate) {
        return users.stream()
                .filter(predicate::test)
                .collect(Collectors.toList());
    }

    public static void main(String[] args) {

        User pintu = new User("Pintu", 25, "Delhi", true);
        User amit = new User("Amit", 26, "Delhi", true);
        User rahul = new User("Rahul", 27, "Delhi", false);

        List<User> users = Arrays.asList(pintu, amit, rahul);

        users.stream()
        .filter(User::isActive)
        .forEach(System.out::println);

        UserPredicate isActive = user -> user.isActive();
        UserPredicate isAdult= user -> user.getAge()>=18;
        UserPredicate isEligible= user -> user.getAge()>=18 && user.isActive();


        for(User user : users){
            System.out.println( user.getName() + " isActive: " + isActive.test(user) + " isAdult: " + isAdult.test(user) + " isEligible: " + isEligible.test(user));
        }

        List<User> adults =
                filterUsers(users, isAdult);

        List<User> activeUsers =
                filterUsers(users, isActive);

        List<User> eligibleUsers =
                filterUsers(users, isEligible);

        System.out.println("Adults:");
        adults.forEach(System.out::println);

        System.out.println("\nActive users:");
        activeUsers.forEach(System.out::println);

        System.out.println("\nEligible users:");
        eligibleUsers.forEach(System.out::println);

    }
}
