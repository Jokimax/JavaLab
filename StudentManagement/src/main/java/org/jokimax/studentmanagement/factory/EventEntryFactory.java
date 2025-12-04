package org.jokimax.studentmanagement.factory;

import org.jokimax.studentmanagement.model.Event;
import org.jokimax.studentmanagement.model.EventEntry;
import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

import java.time.LocalDate;

public class EventEntryFactory {
    private static int id = 1;

    public static EventEntry createEventEntry(Event event, Student student) {
        EventEntry res = new EventEntry(id, event, student);
        student.addEvent(res);
        event.addEventEntry(res);
        id++;
        return res;
    }

    public static EventEntry createEventEntry(int id, Event event, Student student, boolean attended) {
        EventEntry res = new EventEntry(id, event, student);
        student.addEvent(res);
        event.addEventEntry(res);
        res.setAttended(attended);
        if(EventEntryFactory.id <= id) {
            EventEntryFactory.id = id + 1;
        }
        return res;
    }
}
