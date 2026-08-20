package day1;

import java.util.ArrayList;
import java.util.List;

enum Department {
    HR, ENGINEERING
}

abstract class Employee implements Comparable<Employee> {
    // sekogas private OSVEN ako klasa nasleduva od nego, togas e protected
    // zabeleska za ova gore: moze da raboti i so private ama posigurno e so protected
    protected int id;
    protected String name;
    protected Department department;

    public Employee(int id, String name, Department department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    @Override
    public String toString() {
        // id - name - department
        // 1 - filip - engineering
//        String output = id + " - " + name + " - " + department;
        return String.format("%d - %s - %s", id, name, department);
    }

    @Override
    public int compareTo(Employee o) {
        double thisSalary = this.getSalary();
        double otherSalary = o.getSalary();
        return Double.compare(thisSalary, otherSalary);
    }

    abstract double getSalary();

}

class FullTimeEmployee extends Employee {
    private double monthlySalary;

    public FullTimeEmployee(int id, String name, Department department, double monthlySalary) {
        super(id, name, department);
        this.monthlySalary = monthlySalary;
    }

    double getSalary(){
        return monthlySalary;
    }
}

class ContractEmployee extends Employee {
    private double hourlyRate;
    private int hoursWorked;

    public ContractEmployee(int id, String name, Department department, double hourlyRate, int hoursWorked){
        super(id, name, department);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    double getSalary(){
        return hourlyRate * hoursWorked;
    }
}


public class OopExample {
    public static void main(String[] args) {
//        Employee employee1 = new Employee(1, "filip", Department.ENGINEERING); // <---- ova NE SMEE bidejki e abstraktna klasata
        Employee contract = new ContractEmployee(1, "filip", Department.ENGINEERING, 15, 40);
        Employee employee2 = new ContractEmployee(3, "petar", Department.ENGINEERING, 15, 50);
        Employee employee3 = new ContractEmployee(5, "petar", Department.ENGINEERING, 3, 50);
        Employee fullTime = new FullTimeEmployee(2, "aleksandar", Department.HR, 2000);
        List<Employee> employeeList = new ArrayList<>();
        employeeList.add(contract);
        employeeList.add(fullTime);
        employeeList.add(employee2);
        employeeList.add(employee3);

        employeeList
                .stream()
                .sorted()
                .forEach(s -> System.out.println(s.getSalary()));

        // za sorted da raboti treba edno od dvete:
        // opcija 1: nasleduvanje na Comparable i implementirana compareTo() metoda
        // opcija 2: vo zagradite na sorted da ima Comparator.comparing(...)
    }
}
