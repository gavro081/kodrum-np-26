package day2;

//package midterms.m1;

import java.util.*;
import java.util.stream.*;

class Course {
    private String code;
    private String name;
    private int credits;
    private int difficulty;
    private int enrolledStudents;

    public Course(String code, String name, int credits, int difficulty, int enrolledStudents) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.difficulty = difficulty;
        this.enrolledStudents = enrolledStudents;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getEnrolledStudents() {
        return enrolledStudents;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", code, name);
    }
}


class Department {
    private String name;
    private List<Course> courses;

    public Department(String name, List<Course> courses) {
        this.name = name;
        this.courses = courses;
    }

    public String getName() {
        return name;
    }

    public List<Course> getCourses() {
        return courses;
    }

    @Override
    public String toString() {
        return name;
    }
}


class University {

    private List<Department> departments;

    public University(List<Department> departments) {
        this.departments = departments;
    }


    public List<String> getAllCourseNames() {
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .map(c -> c.getName())
                .collect(Collectors.toList());

    }

    public List<Course> getCoursesWithMinCredits(int minCredits) {
        // Врати ги курсевите со credits ≥ minCredits.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .filter(c -> c.getCredits() >= minCredits)
                .collect(Collectors.toList());
    }

    public List<Course> getCoursesByDifficultyRange(int min, int max) {
        // Return all courses with difficulty between min and max (inclusive).
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .filter(c -> c.getDifficulty() >= min && c.getDifficulty() <= max)
                .collect(Collectors.toList());
    }

    public int getTotalStudentCount() {
        // Врати го вкупниот број студенти запишани во сите курсеви.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .mapToInt(c -> c.getEnrolledStudents())
                .sum();
    }

    public List<String> getPopularCourseCodes(int minStudents) {
        // Return the course codes of all courses with at least minStudents.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .filter(c -> c.getEnrolledStudents() >= minStudents)
                .map(c -> c.getCode())
                .collect(Collectors.toList());
    }

    public Optional<Course> getHardestCourse() {
        // Врати го курсот со највисока тежина.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .max(Comparator.comparingInt(c -> c.getDifficulty()));
    }

    public Map<Integer, List<Course>> groupByDifficulty() {
        // Групирај ги сите курсеви по нивната тежина.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .collect(Collectors.groupingBy(c -> c.getDifficulty()));
    }

    public Map<String, Integer> getCourseEnrollmentMap() {
        // Врати мапа: код на курс → број студенти.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .collect(Collectors.toMap(
                        c -> c.getCode(),
                        c -> c.getEnrolledStudents()
                ));
    }

    public double getAverageEnrollmentPerCourse() {
        // Врати ја просечната бројка на студенти по курс.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .mapToDouble(c -> c.getEnrolledStudents())
                .average().getAsDouble();
    }

    public List<String> getSortedCourseCodes() {
        // Врати ги кодовите на сите курсеви, сортирани азбучно.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .map(c -> c.getCode())
                .sorted()
                .collect(Collectors.toList());
    }

    public Map<String, List<String>> getDepartmentToCourseNames() {
        // Врати мапа: име на департман → имиња на курсеви.
        return departments.stream()
                .collect(Collectors.toMap(
                        d -> d.getName(),
                        d -> d.getCourses().stream().map(c -> c.getName()).collect(Collectors.toList())
                ));
    }

    public List<Course> getAllCourses() {
        // return a flat list containing all courses from all departments.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .collect(Collectors.toList());
    }

    public Optional<Department> getMostPopularDepartment() {
        // Return the department with the highest total number of enrolled students.

//        departments.stream()
//                .sorted(Comparator.comparing((Department d) ->
//                        d.getCourses().stream().mapToInt(c -> c.getEnrolledStudents()).sum()
//                ).reversed())
//                .findFirst();

        return departments.stream()
                .max(Comparator.comparing(
                        d -> d.getCourses()
                                .stream()
                                .mapToInt(c -> c.getEnrolledStudents())
                        .sum()
                ));
    }

    public Map<Integer, Integer> getStudentsByDifficulty() {
        //Return a map:
        //difficulty → total number of students enrolled in courses with that difficulty.

        // List<Courses>

        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .collect(Collectors.toMap(
                        c -> c.getDifficulty(),
                        c -> c.getEnrolledStudents(),
                        Integer::sum
                ));

    }

    public Map<String, Integer> getTotalCreditsPerDepartment() {
        // Return a map: departmentName → total sum of credits of its courses.
        return departments.stream()
                .collect(Collectors.toMap(
                        d -> d.getName(),
                        d -> d.getCourses().stream().mapToInt(c -> c.getCredits()).sum()
                ));
    }

    public List<Course> getTop3HardestCourses() {
        // Return the three courses with the highest difficulty.

        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .sorted(Comparator.comparingInt((Course c) -> c.getDifficulty()).reversed())
                .limit(3).collect(Collectors.toList());
    }


    public Map<String, Double> getAverageDifficultyPerDepartment() {
        // Return a map: departmentName → average difficulty.
        return departments.stream()
                .collect(Collectors.toMap(
                        d -> d.getName(),
                        d -> d.getCourses().stream().mapToDouble(c -> c.getDifficulty()).average().getAsDouble()
                ));
    }



    public IntSummaryStatistics getEnrollmentStatistics() {
        // Return an IntSummaryStatistics object over enrolled students, containing:
        // count, sum, min, max, average.
        return departments.stream()
                .map(d -> new ArrayList<>(d.getCourses()))
                .flatMap(l -> l.stream())
                .mapToInt(c -> c.getEnrolledStudents())
                .summaryStatistics();
    }


    public University mergeFourSmallestDepartments() {
//        Find the four departments with the smallest total number of students.
//                Merge them using reduce.
//                The merged department name must be: "DeptA & DeptB & DeptC & DeptD".
//                All courses must be concatenated.
//        Return a new University object with the updated department list.
        List<Department> smallest = departments.stream()
                .sorted(Comparator.comparingInt(
                        d -> d.getCourses().stream().mapToInt(c -> c.getEnrolledStudents()).sum()))
                .limit(4).collect(Collectors.toList());

        Department department = smallest.stream()
                .reduce((d1, d2) -> {
                    String name = d1.getName() + " & " + d2.getName();
                    List<Course> mergedCourses = Stream.concat(
                            d1.getCourses().stream(),
                            d2.getCourses().stream()
                    ).collect(Collectors.toList());

                    return new Department(name, mergedCourses);
                }).get();

        List<Department> newDepartments = new ArrayList<>(departments);
        newDepartments.add(department);
        newDepartments.removeAll(smallest);
//        for (Department d : smallest){
//            newDepartments.remove(smallest);
//        }
        return new University(newDepartments);
    }
}

public class UniversityTest {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        List<Department> departments = new ArrayList<>();

        departments.add(new Department("Computer Science", Arrays.asList(
                new Course("SP", "Structural Programming", 6, 5, 1100),
                new Course("APS", "Algorithms", 6, 8, 500),
                new Course("OOP", "Object-Oriented Programming", 6, 7, 1000),
                new Course("NP", "Advanced Programming", 6, 9, 600)
        )));

        departments.add(new Department("Mathematics", Arrays.asList(
                new Course("CAL1", "Calculus I", 6, 6, 230),
                new Course("ALG", "Linear Algebra", 6, 7, 210),
                new Course("STAT", "Statistics", 6, 6, 170),
                new Course("CAL2", "Calculus II", 6, 8, 190)
        )));

        departments.add(new Department("Physics", Arrays.asList(
                new Course("PHY1", "Mechanics", 5, 7, 150),
                new Course("PHY2", "Electromagnetism", 5, 8, 140),
                new Course("PHY3", "Quantum Physics", 6, 9, 100),
                new Course("PHY4", "Optics", 4, 6, 130)
        )));

        departments.add(new Department("Chemistry", Arrays.asList(
                new Course("CH1", "Organic Chemistry", 6, 8, 120),
                new Course("CH2", "Inorganic Chemistry", 5, 7, 140),
                new Course("CH3", "Physical Chemistry", 6, 9, 110),
                new Course("CH4", "Analytical Chemistry", 5, 6, 130)
        )));

        departments.add(new Department("Biology", Arrays.asList(
                new Course("BIO1", "Cell Biology", 6, 7, 200),
                new Course("BIO2", "Genetics", 6, 8, 160),
                new Course("BIO3", "Ecology", 5, 6, 180),
                new Course("BIO4", "Biochemistry", 6, 9, 140)
        )));

        departments.add(new Department("Economics", Arrays.asList(
                new Course("MIC", "Microeconomics", 6, 6, 250),
                new Course("MAC", "Macroeconomics", 6, 7, 240),
                new Course("FIN", "Finance", 6, 8, 220),
                new Course("ACC", "Accounting", 6, 5, 260)
        )));

        departments.add(new Department("Languages", Arrays.asList(
                new Course("ENG", "English Language", 4, 4, 300),
                new Course("GER", "German Language", 4, 5, 180),
                new Course("FRE", "French Language", 4, 5, 160),
                new Course("ITA", "Italian Language", 4, 4, 170)
        )));

        departments.add(new Department("History", Arrays.asList(
                new Course("HIS1", "Ancient History", 5, 6, 140),
                new Course("HIS2", "Medieval History", 5, 7, 130),
                new Course("HIS3", "Modern History", 5, 6, 150),
                new Course("HIS4", "Contemporary History", 5, 7, 140)
        )));

        University university = new University(departments);

        String method = sc.nextLine().trim();

        System.out.println("Testing method: " + method);

        if (method.equals("getAllCourseNames")) {
            university.getAllCourseNames().forEach(System.out::println);

        } else if (method.equals("getCoursesWithMinCredits")) {
            int x = sc.nextInt();
            university.getCoursesWithMinCredits(x).forEach(System.out::println);

        } else if (method.equals("getTotalStudentCount")) {
            System.out.println(university.getTotalStudentCount());

        } else if (method.equals("getHardestCourse")) {
            System.out.println(university.getHardestCourse());

        } else if (method.equals("groupByDifficulty")) {
            university.groupByDifficulty().forEach((k, v) -> {
                System.out.println(String.format("Difficulty: %d", k));
                v.forEach(System.out::println);
            });

        } else if (method.equals("getCourseEnrollmentMap")) {
            university.getCourseEnrollmentMap().forEach((k, v) -> System.out.println(String.format("%s -> %d", k, v)));

        } else if (method.equals("getAverageEnrollmentPerCourse")) {
            System.out.println(university.getAverageEnrollmentPerCourse());

        } else if (method.equals("getSortedCourseCodes")) {
            university.getSortedCourseCodes().forEach(System.out::println);

        } else if (method.equals("getDepartmentToCourseNames")) {
            university.getDepartmentToCourseNames().forEach((k,v) -> {
                System.out.println(String.format("Department: %s", k));
                v.forEach(System.out::println);
            });

        } else if (method.equals("getAllCourses")) {
            university.getAllCourses().forEach(System.out::println);

        } else if (method.equals("getMostPopularDepartment")) {
            System.out.println(university.getMostPopularDepartment());

        } else if (method.equals("getStudentsByDifficulty")) {
            university.getStudentsByDifficulty().forEach((k,v) -> System.out.println(String.format("%s -> %d", k, v)));

        } else if (method.equals("getCoursesByDifficultyRange")) {
            int min = sc.nextInt();
            int max = sc.nextInt();
            university.getCoursesByDifficultyRange(min, max).forEach(System.out::println);

        } else if (method.equals("getPopularCourseCodes")) {
            int minStudents = sc.nextInt();
            university.getPopularCourseCodes(minStudents).forEach(System.out::println);

        } else if (method.equals("getTotalCreditsPerDepartment")) {
            university.getTotalCreditsPerDepartment().forEach((k,v) -> System.out.println(String.format("%s -> %d", k, v)));

        } else if (method.equals("getTop3HardestCourses")) {
            university.getTop3HardestCourses().forEach(System.out::println);

        } else if (method.equals("getAverageDifficultyPerDepartment")) {
            university.getAverageDifficultyPerDepartment().forEach((k,v)-> System.out.println(String.format("%s -> %.2f", k, v)));

        } else if (method.equals("getEnrollmentStatistics")) {
            System.out.println(university.getEnrollmentStatistics());

        } else if (method.equals("mergeFourSmallestDepartments")) {
            University updated = university.mergeFourSmallestDepartments();
            System.out.println("Merged University Departments:");
            updated.getDepartmentToCourseNames().forEach((k,v) -> {
                System.out.println(String.format("Department: %s", k));
                v.forEach(System.out::println);
            });

        } else {
            System.out.println("Unknown method!");
        }
    }
}

