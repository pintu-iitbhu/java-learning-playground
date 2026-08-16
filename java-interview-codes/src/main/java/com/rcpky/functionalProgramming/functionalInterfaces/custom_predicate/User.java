package com.rcpky.functionalProgramming.functionalInterfaces.custom_predicate;


public class User {
    public String name;
    public int age;
    public String city;
    public boolean isActive;

    public User(String name, int age, String city, boolean isActive) {
        this.name = name;
        this.age = age;
        this.city = city;
        this.isActive = isActive;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCity() {
        return city;
    }

    public boolean isActive() {
        return isActive;
    }


}
