package day1;

import java.util.ArrayList;

public class ArrayListExample {
    public static void main(String[] args) {
        ArrayList<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);

        for (int element : list) {
            System.out.println(element);
        }
        int size = list.size();
        boolean contains = list.contains(2);

    }
}
