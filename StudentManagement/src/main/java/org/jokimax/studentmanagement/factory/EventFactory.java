package org.jokimax.studentmanagement.factory;

import org.jokimax.studentmanagement.model.Event;
import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

import java.time.LocalDate;

public class EventFactory {
    private static int id = 1;

    public static Event createEvent(String name, String description, Group group, LocalDate date) {
        Event res = new Event(id, name, description, group, date);
        group.addEvent(res);
        for (Student student : group.getStudents()) {
            EventEntryFactory.createEventEntry(res, student);
        }
        id++;
        return res;
    }

    public static Event createEvent(int id, String name, String description, Group group, LocalDate date, boolean happened) {
        Event res = new Event(id, name, description, group, date);
        res.setHappened(happened);
        group.addEvent(res);
        for (Student student : group.getStudents()) {
            EventEntryFactory.createEventEntry(res, student);
        }
        if(EventFactory.id <= id) {
            EventFactory.id = id + 1;
        }
        return res;
    }
}
