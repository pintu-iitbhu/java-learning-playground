package com.rcpky.functionalProgramming.lambdaExpressions;


import java.util.Comparator;
import java.util.List;

public class SortingExample {

    public  static void main(String[] args) {

        List<User> users = List.of(
                new User("Pintu", 29, 25000, "patna"),
                new User("Amit", 28, 26000,"blr"),
                new User("Rahul", 27, 27000, "hyd")
        );

        users.stream().sorted( (user1, user2) -> user1.getAge() - user2.getAge()).forEach(user -> System.out.println(user.getName()));



        Comparator<User> ageComparator = Comparator.comparingInt(User::getAge);
        Comparator<User> salaryComparator = Comparator.comparingInt(User::getSalary);

        users.stream().sorted(ageComparator).forEach(user -> System.out.println(user.getName()));

        System.out.println("\n");
        users.stream().sorted(salaryComparator).forEach(user -> System.out.println(user.getName()));

        Comparator<User> ageComparator2=  Comparator.comparing(User::getAge);
        System.out.println("\n");
        users.stream().sorted(ageComparator2).forEach(user -> System.out.println(user.getName()));




    }
}
