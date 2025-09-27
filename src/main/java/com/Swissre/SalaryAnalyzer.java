package com.Swissre;

import java.io.*;
import java.util.*;

public class SalaryAnalyzer {
    public static void main(String[] args) throws IOException {

        String filePath = args[0];
        Map<String, Employee> employees = new HashMap<>();
        Employee ceo = null;

        // Read CSV
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                String id = parts[0];
                String firstName = parts[1];
                String lastName = parts[2];
                int salary = Integer.parseInt(parts[3]);
                String managerId = parts.length > 4 ? parts[4] : "";
                Employee emp = new Employee(id, firstName, lastName, salary, managerId.isEmpty() ? null : managerId);
                employees.put(id, emp);
                if (emp.managerId == null) ceo = emp;
            }
        }

        // Build org tree
        for (Employee emp : employees.values()) {
            if (emp.managerId != null) {
                Employee manager = employees.get(emp.managerId);
                if (manager != null) manager.subordinates.add(emp);
            }
        }

        // Salary analysis
        for (Employee manager : employees.values()) {
            if (!manager.subordinates.isEmpty()) {
                double avgSubSalary = manager.subordinates.stream().mapToInt(e -> e.salary).average().orElse(0);
                double minSalary = avgSubSalary * 1.2;
                double maxSalary = avgSubSalary * 1.5;
                if (manager.salary < minSalary) {
                    System.out.printf("Manager: %s earns less than they should by %.2f%n", manager.getFullName(), minSalary - manager.salary);
                } else if (manager.salary > maxSalary) {
                    System.out.printf("Manager: %s earns more than they should by %.2f%n", manager.getFullName(), manager.salary - maxSalary);
                }
            }
        }

        // Reporting line analysis
        for (Employee emp : employees.values()) {
            int depth = getDepth(emp, employees);
            if (depth > 4) {
                System.out.printf("Employee: %s has a reporting line too long by %d%n", emp.getFullName(), depth - 4);
            }
        }
    }

    public static int getDepth(Employee emp, Map<String, Employee> employees) {
        int depth = 0;
        Employee current = emp;
        while (current.managerId != null) {
            depth++;
            current = employees.get(current.managerId);
        }
        return depth;
    }
}
// Command to run the project: java -cp target/classes com.Swissre.SalaryAnalyzer employeesData.csv
//Command to run tests: mvn test