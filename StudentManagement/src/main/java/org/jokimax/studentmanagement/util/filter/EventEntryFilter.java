package org.jokimax.studentmanagement.util.filter;

import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

import java.util.Map;

public class EventEntryFilter extends Filter {
    private String nameFilter;
    private Group group;
    private Student student;
    private boolean attended;

    public EventEntryFilter(int minId, int maxId, String nameFilter, Group group, Student student, boolean attended) {
        super(minId, maxId);
        this.nameFilter = nameFilter;
        this.group = group;
        this.student = student;
        this.attended = attended;
    }

    public String getNameFilter() {
        return nameFilter;
    }

    public Group getGroup() {
        return group;
    }

    public Student getStudent() {
        return student;
    }

    public boolean getAttended() {
        return attended;
    }
}
