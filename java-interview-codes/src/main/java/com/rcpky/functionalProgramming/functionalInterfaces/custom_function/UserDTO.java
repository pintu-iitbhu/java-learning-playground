package com.rcpky.functionalProgramming.functionalInterfaces.custom_function;

public class UserDTO {
    public  String name;
    public int age;

    public UserDTO(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
