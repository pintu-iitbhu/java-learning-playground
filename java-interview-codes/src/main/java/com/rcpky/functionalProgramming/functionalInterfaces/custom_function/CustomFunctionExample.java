package com.rcpky.functionalProgramming.functionalInterfaces.custom_function;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CustomFunctionExample {

    static List<UserDTO> getUsers(List<User> users) {
        return users.stream()
                .map(user -> new UserDTO(user.getName(), user.getAge()))
                .collect(Collectors.toList());
    }

    static List<UserDTO> getUsersUsingFucntion(List<User> users, UserFunction userFunction) {
        return users.stream()
                .map(userFunction::tarnsform)
                .collect(Collectors.toList());
    }

    static <T, R> R transform(T t, Function<T,R> function){
        return function.apply(t);
    }

    public static void main(String[] args) {

        //this is use of anonymous class which implements UserFunction interface
        UserFunction function = new UserFunction() {
            @Override
            public UserDTO tarnsform(User user) {
                return new UserDTO(user.getName(), user.getAge());
            }
        };

        UserFunction userFunction = user -> new UserDTO(user.getName(), user.getAge());
        Function<User, String> stringFunction = user -> user.getName();

        User pintu = new User("Pintu", 25);
        User amit = new User("Amit", 26);
        User rahul = new User("Rahul", 27);

        UserDTO pintuDTO = userFunction.tarnsform(pintu);
        UserDTO amitDTO = userFunction.tarnsform(amit);
        UserDTO rahulDTO = userFunction.tarnsform(rahul);

        List<User> users = List.of(
                new User("Pintu", 25),
                new User("Amit", 26),
                new User("Rahul", 27)
        );

        List<UserDTO> usersDTO = getUsers(users);
        List<UserDTO> usersDTOUsingFunction = getUsersUsingFucntion(users, userFunction);

        String name = transform(pintu, user -> user.getName());

        UserDTO userDTO = transform(pintu, user -> new UserDTO(user.getName(), user.getAge()));


    }
}
