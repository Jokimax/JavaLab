package org.jokimax.studentmanagement.util;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import org.jokimax.studentmanagement.factory.*;
import org.jokimax.studentmanagement.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * CSV duomenų importo ir eksporto valdiklis.
 */
public class CSVFileManager {
    /**
     * Išsaugo studentus, grupes ir renginius į CSV failus.
     */
    public static void saveData(String folderPath, ArrayList<Student> students, ArrayList<Group> groups) throws IOException {
        new File(folderPath).mkdirs();

        ArrayList<Event> events = new ArrayList<>();
        for(Group group : groups) {
            events.addAll(group.getEvents());
        }

        saveStudents(folderPath + "/students.csv", students);
        saveGroups(folderPath + "/groups.csv", groups);
        saveGroupMemberships(folderPath + "/student_groups.csv", groups);
        saveEvents(folderPath + "/events.csv", events);
        saveEventAttendance(folderPath + "/attendance.csv", events);
    }

    private static void saveStudents(String path, ArrayList<Student> students) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"ID", "Name"});
            for (Student student : students)
                writer.writeNext(new String[]{String.valueOf(student.getId()), student.getName()});
        }
    }

    private static void saveGroups(String path, ArrayList<Group> groups) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"ID", "Type", "Name", "Description"});
            for (Group group : groups)
                writer.writeNext(new String[]{String.valueOf(group.getId()), group.getType(), group.getName(), group.getDescription()});
        }
    }

    private static void saveGroupMemberships(String path, ArrayList<Group> groups) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"GroupID", "StudentID"});
            for (Group group : groups) {
                for (Student student : group.getStudents()) {
                    writer.writeNext(new String[]{String.valueOf(group.getId()), String.valueOf(student.getId())});
                }
            }
        }
    }

    private static void saveEvents(String path, ArrayList<Event> events) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"ID", "Name", "Description", "GroupID", "Date", "Happened"});
            for (Event event : events)
                writer.writeNext(new String[]{
                        String.valueOf(event.getId()),
                        event.getName(),
                        event.getDescription(),
                        String.valueOf(event.getGroup().getId()),
                        event.getDate().toString(),
                        String.valueOf(event.isHappened())
                });
        }
    }

    private static void saveEventAttendance(String path, ArrayList<Event> events) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(path))) {
            writer.writeNext(new String[]{"EventID", "StudentID", "Attended"});
            for (Event event : events) {
                for (EventEntry entry : event.getEventEntries()) {
                    writer.writeNext(new String[]{
                            String.valueOf(event.getId()),
                            String.valueOf(entry.getStudent().getId()),
                            String.valueOf(entry.isAttended())
                    });
                }
            }
        }
    }

    /**
     * Užkrauna studentus, grupes ir renginius iš CSV failų.
     */
    public static void loadData(String folderPath, ArrayList<Student> students, ArrayList<Group> groups) throws IOException, CsvValidationException {
        students.clear();
        groups.clear();
        ArrayList<Event> events = new ArrayList<>();

        loadStudents(folderPath + "/students.csv", students);
        loadGroups(folderPath + "/groups.csv", groups);
        loadGroupMemberships(folderPath + "/student_groups.csv", students, groups);
        loadEvents(folderPath + "/events.csv", groups, events);
        loadEventAttendance(folderPath + "/attendance.csv", students, events);
    }

    private static void loadStudents(String path, ArrayList<Student> students) throws IOException, CsvValidationException {
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line; reader.readNext();
            while ((line = reader.readNext()) != null)
                students.add(StudentFactory.createStudent(Integer.parseInt(line[0]), line[1]));
        }
    }

    private static void loadGroups(String path, ArrayList<Group> groups) throws IOException, CsvValidationException {
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line; reader.readNext();
            while ((line = reader.readNext()) != null)
                groups.add(GroupFactory.createGroup(Integer.parseInt(line[0]), line[1], line[2], line[3]));
        }
    }

    private static void loadGroupMemberships(String path, ArrayList<Student> students, ArrayList<Group> groups) throws IOException, CsvValidationException {
        HashMap<Integer, Student> studentMap = new HashMap<>();
        for (Student student : students) studentMap.put(student.getId(), student);

        HashMap<Integer, Group> groupMap = new HashMap<>();
        for (Group group : groups) groupMap.put(group.getId(), group);

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line; reader.readNext();
            while ((line = reader.readNext()) != null) {
                int groupId = Integer.parseInt(line[0]);
                int studentId = Integer.parseInt(line[1]);
                Group group = groupMap.get(groupId);
                Student student = studentMap.get(studentId);
                group.addStudent(student);
            }
        }
    }

    private static void loadEvents(String path, ArrayList<Group> groups, ArrayList<Event> events) throws IOException, CsvValidationException {
        HashMap<Integer, Group> groupMap = new HashMap<>();
        for (Group group : groups) groupMap.put(group.getId(), group);

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line; reader.readNext();
            while ((line = reader.readNext()) != null) {
                int id = Integer.parseInt(line[0]);
                String name = line[1];
                String desc = line[2];
                Group group = groupMap.get(Integer.parseInt(line[3]));
                LocalDate date = LocalDate.parse(line[4]);
                boolean happened = Boolean.parseBoolean(line[5]);
                events.add(EventFactory.createEvent(id, name, desc, group, date, happened));
            }
        }
    }

    private static void loadEventAttendance(String path, ArrayList<Student> students, ArrayList<Event> events) throws IOException, CsvValidationException {
        HashMap<Integer, Event> eventMap = new HashMap<>();
        for (Event event : events) eventMap.put(event.getId(), event);

        HashMap<Integer, Student> studentMap = new HashMap<>();
        for (Student student : students) studentMap.put(student.getId(), student);

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line; reader.readNext();
            while ((line = reader.readNext()) != null) {
                Event event = eventMap.get(Integer.parseInt(line[0]));
                Student student = studentMap.get(Integer.parseInt(line[1]));
                boolean attended = Boolean.parseBoolean(line[2]);

                for (EventEntry entry : event.getEventEntries()) {
                    if (entry.getStudent().equals(student)) {
                        entry.setAttended(attended);
                        break;
                    }
                }
            }
        }
    }
}
