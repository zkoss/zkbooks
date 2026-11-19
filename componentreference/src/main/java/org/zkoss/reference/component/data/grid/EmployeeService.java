package org.zkoss.reference.component.data.grid;

import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for a slow database query: it waits before returning a large result.
 */
public class EmployeeService {
    public static final int ROW_COUNT = 10000;
    private static final long QUERY_DELAY_MS = 1500;
    private static final String[] DEPARTMENTS = {"Engineering", "Design", "Marketing", "Sales", "Support"};

    public List<Employee> findAll() {
        try {
            Thread.sleep(QUERY_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        List<Employee> result = new ArrayList<>(ROW_COUNT);
        for (int i = 1; i <= ROW_COUNT; i++) {
            result.add(new Employee(i, "Employee " + i, DEPARTMENTS[i % DEPARTMENTS.length],
                    "employee" + i + "@example.com"));
        }
        return result;
    }
}
