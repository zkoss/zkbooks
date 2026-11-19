package org.zkoss.reference.component.data.tree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.zkoss.reference.component.data.Employee;
import org.zkoss.zul.DefaultTreeModel;
import org.zkoss.zul.DefaultTreeNode;
import org.zkoss.zul.TreeNode;

/**
 * Groups employees under their department: department nodes hold a String,
 * leaf nodes hold an Employee.
 */
public class EmployeeTreeModels {
    public static DefaultTreeModel<Object> byDepartment(List<Employee> employees) {
        Map<String, List<TreeNode<Object>>> departments = new LinkedHashMap<>();
        for (Employee e : employees) {
            departments.computeIfAbsent(e.getDepartment(), d -> new ArrayList<>())
                    .add(new DefaultTreeNode<>(e));
        }
        List<TreeNode<Object>> roots = new ArrayList<>();
        departments.forEach((name, members) -> roots.add(new DefaultTreeNode<>(name, members)));
        return new DefaultTreeModel<>(new DefaultTreeNode<>(null, roots));
    }
}
