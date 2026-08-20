package day1;

import java.util.*;

public class SetExample {
    public static void main(String[] args) {
        // ne dozvoluva duplikati

        Set<Integer> hashSet = new HashSet<>(); // ne e biten redosledot
        Set<Integer> treeSet = new TreeSet<>(); // cuva sortirani
        Set<Integer> linkedHashSet = new LinkedHashSet<>(); // cuva po redosled na vnesuvanje

        List<Integer> list = List.of(5,2,4,3,4,6,4,4,4,4,4,4);

        for (int number : list){
            // set.add(value)
            hashSet.add(number);
            treeSet.add(number);
            linkedHashSet.add(number);
        }

        for (int number : hashSet){
            System.out.println(number);
        }

        hashSet.forEach(System.out::println);
        System.out.println();
        treeSet.forEach(System.out::println);
        System.out.println();
        linkedHashSet.forEach(System.out::println);


        System.out.println();
        // 2.
        hashSet.remove(2);

        hashSet.forEach(System.out::println);
        System.out.println();

        // 3.
        boolean contains = hashSet.contains(3);
        System.out.println(contains);

        contains = hashSet.contains(10);
        System.out.println(contains);

        hashSet.size();

    }
}
