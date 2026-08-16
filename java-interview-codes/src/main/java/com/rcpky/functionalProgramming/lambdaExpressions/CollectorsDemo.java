package com.rcpky.functionalProgramming.lambdaExpressions;

import java.util.*;
import java.util.stream.Collectors;

public class CollectorsDemo {


    public  static void main(String[] args) {


        List<User> users = List.of(
                new User("Pintu", 29, 25000, "patna"),
                new User("Mishra", 28, 26000,"blr"),
                new User("parth", 14, 27000, "blr"),
                new User("Prateek", 29, 30000, "patna"),
                new User("Asmita", 8, 29000,"mumbai"),
                new User("Pooja", 7, 27000, "mumbai")
        );

        // groupingBy
        // map address to user list


        Map<String, List<User>> map= users.stream()
                .collect(Collectors.groupingBy(User::getAddress));



        map.forEach((address, users1) -> System.out.println(address + " : " + users1.stream().map(User::getName).collect(Collectors.toList())));


        Map<String, Optional<User>> map2= users.stream()
                .collect(Collectors.groupingBy(
                        User::getAddress,
                        Collectors.maxBy(Comparator.comparingInt(User::getSalary))));

        map2.forEach((address, user) -> System.out.println(address + " : " + user.get().getName()));



        Map<Boolean, List<User>> userList = users.stream()
                .collect(Collectors.partitioningBy(user -> user.getAge() >= 18));

        userList.forEach((age, users1) -> System.out.println(age + " : " + users1.stream().map(User::getName).collect(Collectors.toList())));







    }
}
