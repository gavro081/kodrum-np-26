package day1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

class Student implements Comparable<Student>{
    private String name;
    private int age;
    private double gpa;
    private List<String> courses;

    public Student(String name, int age, double gpa, List<String> courses) {
        this.name = name;
        this.age = age;
        this.gpa = gpa;
        this.courses = courses;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getGpa() {
        return gpa;
    }

    public List<String> getCourses() {
        return courses;
    }

    @Override
    public String toString() {
        return String.format("%s (age %d, gpa %.2f)", name, age, gpa);
    }


    // sortiraj po prosek, a ako prosekot e ist, sortiraj po ime
    @Override
    public int compareTo(Student o) {
        double thisGpa = this.gpa;
        double otherGpa = o.gpa;
        int compare = Double.compare(thisGpa, otherGpa);
        if (compare != 0) return compare;
        // cim stignalo do tuka znaci compare == 0; thisGpa == otherGpa; treba da sortiram po ime
        String thisName = this.name;
        String otherName = o.name;
        return thisName.compareTo(otherName);
    }

}

public class StreamExample {
    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("Filip", 21, 8.9, Arrays.asList("Math101", "OOP", "Databases")));
        students.add(new Student("Aleksandar", 23, 9.4, Arrays.asList("Math101", "Algorithms")));
        students.add(new Student("Ognen", 22, 7.8, Arrays.asList("OOP", "Databases")));
        students.add(new Student("Marija", 20, 9.4, Arrays.asList("Algorithms", "Databases")));
        students.add(new Student("Elena", 24, 6.5, Arrays.asList("Math101")));

        // za kraj na stream
        // opcija 1: forEach()
        // opcija 2: soberi vo lista/set/mapa
        // opcija 3: nekakva agregacija - suma, prosek, count, itn itn


        // filter
        students.stream()
                .filter(s -> s.getGpa() >= 8.5)
                .forEach(s -> System.out.println(s));

        // map

        // sekogas koga pravime map vo int/double koristime mapToInt/mapToDouble
        double asDouble = students.stream()
                .mapToDouble(s -> s.getGpa())
                .average().getAsDouble();

        int sum = students.stream()
                .mapToInt(s -> s.getCourses().size())
                .sum();

        students.stream()
                .map(s -> s.getName())
                .forEach(s -> System.out.println(s));

        // List<String> list = students.stream().map(s -> s.getName())
        // .toList(); <--- nema da raboti na ispit

        List<String> list = students.stream().map(s -> s.getName())
                .collect(Collectors.toList());


        // ako imame thenComparing vo Comparator vo sorted, mora objektot da se kastira
        // namesto (s -> s.getGpa())
        // mora ((Student s) -> s.getGpa())
        students.stream()
                .sorted(Comparator.comparing((Student s) -> s.getGpa()).thenComparing(s -> s.getName()))
                .map(s -> s.getName())
                .forEach(s -> System.out.println(s));


        // bez thenComparing nema potreba od kastiranje
        students.stream()
                .sorted(Comparator.comparing(s -> s.getGpa()))
                .map(s -> s.getName())
                .forEach(s -> System.out.println(s));

    }
}
