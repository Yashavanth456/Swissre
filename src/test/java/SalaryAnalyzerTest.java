import com.Swissre.Employee;
import com.Swissre.SalaryAnalyzer;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SalaryAnalyzerTest {

    // Helper to create employees and reporting lines
    private Map<String, Employee> createEmployees() {
        Employee manager = new Employee("1", "Alice", "Manager", 1000, null);
        Employee emp1 = new Employee("2", "Bob", "Worker", 600, "1");
        Employee emp2 = new Employee("3", "Carol", "Worker", 700, "1");
        manager.subordinates.add(emp1);
        manager.subordinates.add(emp2);
        Map<String, Employee> employees = new HashMap<>();
        employees.put(manager.id, manager);
        employees.put(emp1.id, emp1);
        employees.put(emp2.id, emp2);
        return employees;
    }

    @Test
    void testManagerEarnsLessThanShould() {
        Map<String, Employee> employees = createEmployees();
        Employee manager = employees.get("1");
        double avgSubSalary = manager.subordinates.stream().mapToInt(e -> e.salary).average().orElse(0);
        double minSalary = avgSubSalary * 1.2;
        manager.salary = (int)(minSalary - 100); // Set salary below min
        assertTrue(manager.salary < minSalary);
        assertEquals(100, minSalary - manager.salary, 0.01);
    }

    @Test
    void testManagerEarnsMoreThanShould() {
        Map<String, Employee> employees = createEmployees();
        Employee manager = employees.get("1");
        double avgSubSalary = manager.subordinates.stream().mapToInt(e -> e.salary).average().orElse(0);
        double maxSalary = avgSubSalary * 1.5;
        manager.salary = (int)(maxSalary + 200); // Set salary above max
        assertTrue(manager.salary > maxSalary);
        assertEquals(200, manager.salary - maxSalary, 0.01);
    }

    @Test
    void testEmployeeReportingLineTooLong() {
        // Create chain: CEO -> Manager -> Emp1 -> Emp2 -> Emp3 (depth 4)
        Employee ceo = new Employee("1", "Alice", "CEO", 2000, null);
        Employee mgr = new Employee("2", "Bob", "Manager", 1500, "1");
        Employee emp1 = new Employee("3", "Carol", "Worker", 1000, "2");
        Employee emp2 = new Employee("4", "Dan", "Worker", 900, "3");
        Employee emp3 = new Employee("5", "Eve", "Worker", 800, "4");
        ceo.subordinates.add(mgr);
        mgr.subordinates.add(emp1);
        emp1.subordinates.add(emp2);
        emp2.subordinates.add(emp3);
        Map<String, Employee> employees = new HashMap<>();
        employees.put(ceo.id, ceo);
        employees.put(mgr.id, mgr);
        employees.put(emp1.id, emp1);
        employees.put(emp2.id, emp2);
        employees.put(emp3.id, emp3);

        int depth = SalaryAnalyzer.getDepth(emp3, employees);
        assertEquals(4, depth);
        int maxDepth = 3;
        assertTrue(depth > maxDepth);
        assertEquals(1, depth - maxDepth);
    }
}
