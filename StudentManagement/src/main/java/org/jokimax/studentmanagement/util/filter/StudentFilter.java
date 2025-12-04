package org.jokimax.studentmanagement.util.filter;

import org.jokimax.studentmanagement.model.Group;

public class StudentFilter extends Filter {
    private String nameFilter;
    private Group group;

    public StudentFilter(int minId, int maxId, String nameFilter, Group group) {
        super(minId, maxId);
        this.nameFilter = nameFilter;
        this.group = group;
    }

    public String getNameFilter() {
        return nameFilter;
    }

    public Group getGroup() {
        return group;
    }
}
