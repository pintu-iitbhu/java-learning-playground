package com.rcpky.generics.usecases;

import com.rcpky.generics.CollectionUtils;
import com.rcpky.generics.InMemoryRepository;
import com.rcpky.generics.models.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class CollectionsUtilityExample {

    public  static void main(String[] args) {

        InMemoryRepository<Long, User> userRepository = new InMemoryRepository<>();
        userRepository.save(1L, new User("1", "John", 12));
        userRepository.save(2L, new User("2", "Jane", 15));
        userRepository.save(3L, new User("3", "Jack", 27));
        userRepository.save(4L, new User("4", "Jill", 36));
        userRepository.save(5L, new User("5", "Joe", 18));
        userRepository.save(6L, new User("6", "Jill", 17));

        List<User> userList= userRepository.findAll();

        Predicate<User> filterUser = user -> user.getAge() < 18;
        List<User> filteredUserList = CollectionUtils.filter(userList, filterUser);
        filteredUserList.forEach(user -> System.out.println(user.getName()));

        System.out.println("\n");
        Function<User, String> nameMapper = user -> user.getName() + " - " + user.getAge();
        List<String> names = CollectionUtils.map(filteredUserList, nameMapper);
        names.forEach(System.out::println);

        System.out.println("\n");

        List<Integer> numbers = List.of(5,6,7,8,9,10,1,2,3,4);
        List<Number> numbers2 = new ArrayList<>();
        CollectionUtils.copyOf(numbers, numbers2);
        numbers2.forEach(System.out::println);

        Comparator<Number> integerComparator = (n1, n2) -> n1.intValue() - n2.intValue();
        CollectionUtils.sort(numbers,integerComparator);
        numbers.forEach(System.out::println);

    //Why is the natural-ordering signature bounded?
    //What does T extends Comparable<? super T> mean?
    //Why isn't T extends Comparable<T> always the best choice?
    //Why does the comparator parameter use ? super T?
    //Why not use Comparator<T>?
    //Explain this using PECS.
    //What is the difference between Comparable and Comparator?
    //What happens if Employee doesn't implement Comparable and you call the first sort()?
    //Could you implement natural ordering using a Comparator internally?
    //What would happen if the list contains null?
    //What is the time complexity of your implementation?
    //What would change if you used Collections.sort() instead?
    //Why does Java's Collections.sort() use a signature similar to this?
    //Can Comparator<Number> sort a List<Integer>?
    //Can Comparator<Integer> sort a List<Number>? Why or why not?


    }
}
