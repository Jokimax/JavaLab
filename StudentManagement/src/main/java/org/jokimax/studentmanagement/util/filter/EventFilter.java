package org.jokimax.studentmanagement.util.filter;

import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

import java.time.LocalDate;

public class EventFilter extends Filter {
    private String nameFilter;
    private Group group;
    private Student student;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean happened;
    public EventFilter(int minId, int maxId, String nameFilter, Group group, Student student, LocalDate startDate, LocalDate endDate, boolean happened) {
        super(minId, maxId);
        this.nameFilter = nameFilter;
        this.group = group;
        this.student = student;
        this.startDate = startDate;
        this.endDate = endDate;
        this.happened = happened;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean getHappened() {
        return happened;
    }
}
