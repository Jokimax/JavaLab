package org.jokimax.studentmanagement.util.filter;

import org.jokimax.studentmanagement.model.Student;

public class GroupFilter extends Filter {
    private String nameFilter;
    private Student student;

    public GroupFilter(int minId, int maxId, String nameFilter, Student student) {
        super(minId, maxId);
        this.nameFilter = nameFilter;
        this.student = student;
    }

    public String getNameFilter() {
        return nameFilter;
    }

    public Student getStudent() {
        return student;
    }
}
