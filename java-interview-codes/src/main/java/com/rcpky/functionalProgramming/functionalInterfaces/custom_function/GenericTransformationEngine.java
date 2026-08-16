package com.rcpky.functionalProgramming.functionalInterfaces.custom_function;

import com.rcpky.functionalProgramming.lambdaExpressions.User;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GenericTransformationEngine {

    static <T, R> List<R> transform(List<T> input, Function<T, R> function){
        return input.stream().map(function).collect(Collectors.toList());
    }


    public static  void main(String[] args) {


        Function<User, UserDTO> userToUserDTO = user -> new UserDTO(user.getName(), user.getAge());
        Function<User, String>  userToName = user -> user.toString();

        List<User> users = List.of(
                new User("pintu", 29, 25000, "patna"),
                new User("mishra", 28, 26000, "blr"),
                new User("parth", 14, 27000, "blr"),
                new User("prateek", 29, 30000, "patna"),
                new User("asmita", 8, 29000, "mumbai"),
                new User("pooja", 7, 27000, "mumbai")
        );

        List<UserDTO> userDTOs = transform(users, userToUserDTO);
        List<String> userNames = transform(users, userToName);

        System.out.println(userDTOs.stream().map(UserDTO::getAge).collect(Collectors.toList()));
        userNames.forEach(n-> System.out.println(n));



    }
}
