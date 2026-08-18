package com.rcpky.generics;

import com.rcpky.generics.models.Product;
import com.rcpky.generics.models.User;

import java.util.List;
import java.util.function.Predicate;

public class Demo {

    public  static void main( String[] args )
    {
        InMemoryRepository<Long, User> userRepository = new InMemoryRepository<>();
        userRepository.save(1L, new User("1", "John", 12));
        userRepository.save(2L, new User("2", "Jane", 15));
        userRepository.save(3L, new User("3", "Jack", 25));
        userRepository.save(4L, new User("4", "Jill", 30));
        userRepository.save(5L, new User("5", "Joe", 18));
        userRepository.save(6L, new User("6", "Jill", 16));


        userRepository.findById(1L).ifPresent(user -> System.out.println(user.getName()));
        userRepository.findById(2L).ifPresent(user -> System.out.println(user.getName()));
        userRepository.deleteById(2L);
        List<User> userList= userRepository.findAll();


        Predicate<User> filterUser = user -> user.getAge() > 500;

        List<User> filteredUserList = CollectionUtils.filter(userList, filterUser);
        filteredUserList.forEach(user -> System.out.println(user.getName()));

        InMemoryRepository<String, Product> productRepository = new InMemoryRepository<>();
        productRepository.save("1", new Product("1", "Phone", 100));
        productRepository.save("2", new Product("2", "Tablet", 200));
        productRepository.save("3", new Product("3", "Laptop", 300));
        productRepository.save("4", new Product("4", "Tablet", 400));
        productRepository.save("5", new Product("5", "Laptop", 500));
        productRepository.save("6", new Product("6", "Tablet", 600));
        productRepository.save("7", new Product("7", "Laptop", 700));
        productRepository.save("8", new Product("8", "Tablet", 800));
        productRepository.save("9", new Product("9", "Laptop", 900));
        productRepository.save("10", new Product("10", "Tablet", 1000));

        productRepository.findById("1").ifPresent(product -> System.out.println(product.getName()));
        productRepository.findById("2").ifPresent(product -> System.out.println(product.getName()));
        productRepository.deleteById("2");
        List<Product> products = productRepository.findAll();

//        Repository repo = new InMemoryRepository<>();
//        repo.save("1", new User("1", "John", 100,1));
//        repo.save("2", new Product("2", "Tablet", 200));
//
//
//        repo.findById("1").ifPresent(entity -> System.out.println(entity.getClass().getName()));
//        repo.findById("2").ifPresent(entity -> System.out.println(entity.getClass().getName()));
//        repo.deleteById("2");
//        repo.findAll().forEach(entity -> System.out.println(entity.getClass().getName()));

    }
}
