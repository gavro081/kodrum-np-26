package day2;


import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

abstract class Employee implements Comparable<Employee>{
    protected String id;
    protected String level;
    private double rate;

    public Employee(String id, String level, double rate) {
        this.id = id;
        this.level = level;
        this.rate = rate;
    }

    public String getId() {
        return id;
    }

    public String getLevel() {
        return level;
    }

    abstract double getSalary();

    public double getRate() {
        return rate;
    }

    @Override
    public int compareTo(Employee o) {
        int diff = Double.compare(o.getSalary(), this.getSalary());
        if (diff != 0) return diff;
        diff = this.getLevel().compareTo(o.getLevel());
        if (diff != 0) return diff;
        return this.getId().compareTo(o.getId());
    }
}

class HourlyEmployee extends Employee {
    double hours;

    public HourlyEmployee(String id, String level, double rate, double hours) {
        super(id, level, rate);
        this.hours = hours;
    }

    @Override
    public String toString() {
        // Employee ID: 157f3d Level: level10 Salary: 2390.72 Regular hours: 40.00 Overtime hours: 23.14
        // slucaj a: 10h
        // slucaj b: 65h
        return String.format(
                "Employee ID: %s Level: %s Salary: %.2f Regular hours: %.2f Overtime hours: %.2f",
                getId(), getLevel(), getSalary(), Math.min(hours, 40), Math.max(0, hours - 40)
        );
    }

    @Override
    double getSalary() {
        return getRate() * Math.min(40, hours) +
                getRate() * 1.5 * Math.max(hours - 40, 0);
    }

}

class FreelanceEmployee extends Employee {
    List<Integer> ticketPoints;

    public FreelanceEmployee(String id, String level, double rate, List<Integer> ticketPoints) {
        super(id, level, rate);
        this.ticketPoints = ticketPoints;
    }

    @Override
    public String toString() {
        // Employee ID: 596ed2 Level: level10 Salary: 1290.00 Tickets count: 9 Tickets points: 43
        return String.format(
                "Employee ID: %s Level: %s Salary: %.2f Tickets count: %d Tickets points: %d",
                getId(), getLevel(), getSalary(),
                ticketPoints.size(),
                ticketPoints.stream().mapToInt(s -> s).sum()
        );
    }

    @Override
    double getSalary() {
        int sum = ticketPoints.stream().mapToInt(i -> i).sum();
        return sum * getRate();
    }
}

class PayrollSystem {
    Map<String,Double> hourlyRateByLevel;
    Map<String,Double> ticketRateByLevel;
    List<Employee> employees;

    PayrollSystem(Map<String,Double> hourlyRateByLevel, Map<String,Double> ticketRateByLevel){
        this.hourlyRateByLevel = hourlyRateByLevel;
        this.ticketRateByLevel = ticketRateByLevel;
        employees = new ArrayList<>();
    }

    void readEmployees (InputStream is) throws IOException {
        // Доколку вработениот е HourlyEmployee: H;ID;level;hours;
        // Доколку вработениот е FreelanceEmployee: F;ID;level;ticketPoints1;ticketPoints2;...;ticketPointsN;
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;
        while ((line = br.readLine()) != null){
            String[] parts = line.split(";");
            String employeeType = parts[0];
            if (employeeType.equals("H")){
                // hourly employee
                String id = parts[1];
                String level = parts[2];
                Double rate = hourlyRateByLevel.get(level);
                double hours = Double.parseDouble(parts[3]);

                HourlyEmployee hourlyEmployee = new HourlyEmployee(id, level, rate, hours);
                employees.add(hourlyEmployee);

            } else if (employeeType.equals("F")) {
                // freelance employee
                String id = parts[1];
                String level = parts[2];
                Double rate = ticketRateByLevel.get(level);

//                for (String part : Arrays.stream(parts).skip(3).toList()){
//                int points = Integer.parseInt(part);
//                pointsList.add(points);
//                }

                List<Integer> pointsList = new ArrayList<>();
                for (int i = 3; i < parts.length; i++) {
                    int points = Integer.parseInt(parts[i]);
                    pointsList.add(points);
                }

                FreelanceEmployee freelanceEmployee = new FreelanceEmployee(id, level, rate, pointsList);
                employees.add(freelanceEmployee);
            }
        }
    }

    Map<String, Set<Employee>> printEmployeesByLevels (OutputStream os, Set<String> levels){
        // LEVEL -> Set<Employee>
        Map<String, Set<Employee>> map = new TreeMap<>();
        //
        employees.stream()
                .filter(e -> levels.contains(e.getLevel()))
                .forEach(e -> {
//                    if (!map.containsKey(e.getLevel())){
//                        map.put(e.getLevel(), new HashSet<>());
//                    }
                    map.putIfAbsent(e.getLevel(), new TreeSet<>());
                    Set<Employee> employeeSet = map.get(e.getLevel());
                    employeeSet.add(e);
                });
        return map;
    }
}


public class PayrollSystemTest {

    public static void main(String[] args) throws IOException {

        Map<String, Double> hourlyRateByLevel = new LinkedHashMap<>();
        Map<String, Double> ticketRateByLevel = new LinkedHashMap<>();
        for (int i = 1; i <= 10; i++) {
            hourlyRateByLevel.put("level" + i, 10 + i * 2.2);
            ticketRateByLevel.put("level" + i, 5 + i * 2.5);
        }

        PayrollSystem payrollSystem = new PayrollSystem(hourlyRateByLevel, ticketRateByLevel);

        System.out.println("READING OF THE EMPLOYEES DATA");
        payrollSystem.readEmployees(System.in);

        System.out.println("PRINTING EMPLOYEES BY LEVEL");
        Set<String> levels = new LinkedHashSet<>();
        for (int i=5;i<=10;i++) {
            levels.add("level"+i);
        }
        Map<String, Set<Employee>> result = payrollSystem.printEmployeesByLevels(System.out, levels);
        result.forEach((level, employees) -> {
            System.out.println("LEVEL: "+ level);
            System.out.println("Employees: ");
            employees.forEach(System.out::println);
            System.out.println("------------");
        });


    }
}