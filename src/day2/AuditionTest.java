package day2;

import java.util.*;
import java.util.stream.Collectors;


class Candidate
//        implements Comparable<Candidate>
{
    private String code;
    private String name;
    private int age;

    public Candidate(String code, String name, int age) {
        this.code = code;
        this.name = name;
        this.age = age;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
//       003 Katarina 17
        return String.format("%s %s %d", code, name, age);
    }

//    @Override
//    public int compareTo(Candidate o) {
//        int diff = this.name.compareTo(o.name);
//        if (diff != 0) return diff;
//        diff = this.age - o.age;
//        return diff != 0 ? diff : this.code.compareTo(o.code);
//    }
}

class Audition {
//    Map<String, Set<Candidate>> candidateMap = new HashMap<>();
    Map<String, Set<Candidate>> candidateMap;

    public Audition() {
        this.candidateMap = new HashMap<>();
    }


    void addParticpant(String city, String code, String name, int age){
        Candidate candidate = new Candidate(code, name, age);

        // 1.
         candidateMap.putIfAbsent(city, new HashSet<>());
         Set<Candidate> candidates = candidateMap.get(city);

        // 2.
//        Set<Candidate> candidates = candidateMap.get(city);
//        if (candidates == null){
//            candidates = new HashSet<>();
//            candidateMap.put(city, candidates);
//        }

        boolean codeExists = false;

        for (Candidate c : candidates){
            if (c.getCode().equals(code)){
                codeExists = true;
            }
        }

        if (!codeExists){
            candidates.add(candidate);
        }

    }

    void listByCity(String city){
        Set<Candidate> candidates = candidateMap.get(city);
        candidates.stream()
                .sorted(Comparator.comparing((Candidate c) -> c.getName())
                        .thenComparing(c -> c.getAge())
                        .thenComparing(c -> c.getCode()))
                .collect(Collectors.toList())
                .forEach(c -> System.out.println(c));
    }
}

public class AuditionTest {
    public static void main(String[] args) {
        Audition audition = new Audition();
        List<String> cities = new ArrayList<String>();
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String[] parts = line.split(";");
            if (parts.length > 1) {
                audition.addParticpant(parts[0], parts[1], parts[2],
                        Integer.parseInt(parts[3]));
            } else {
                cities.add(line);
            }
        }
        for (String city : cities) {
            System.out.printf("+++++ %s +++++\n", city);
            audition.listByCity(city);
        }
        scanner.close();
    }
}
