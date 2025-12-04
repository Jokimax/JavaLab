package org.jokimax.studentmanagement.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jokimax.studentmanagement.factory.*;
import org.jokimax.studentmanagement.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Excel (.xlsx) duomenų importo ir eksporto valdiklis.
 */
public class ExcelFileManager {
    /**
     * Išsaugo studentus, grupes ir renginius į Excel failą.
     */
    public static void saveData(String filePath, ArrayList<Student> students, ArrayList<Group> groups) throws IOException {
        Workbook workbook = new XSSFWorkbook();

        ArrayList<Event> events = new ArrayList<>();
        for(Group group : groups) {
            events.addAll(group.getEvents());
        }

        saveStudents(workbook, students);
        saveGroups(workbook, groups);
        saveGroupMemberships(workbook, groups);
        saveEvents(workbook, events);
        saveEventAttendance(workbook, events);

        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
        }
        workbook.close();
    }

    private static void saveStudents(Workbook workbook, ArrayList<Student> students) {
        Sheet sheet = workbook.createSheet("Students");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Name");

        int rowNum = 1;
        for (Student student : students) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(student.getId());
            row.createCell(1).setCellValue(student.getName());
        }
    }

    private static void saveGroups(Workbook workbook, ArrayList<Group> groups) {
        Sheet sheet = workbook.createSheet("Groups");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Type");
        header.createCell(2).setCellValue("Name");
        header.createCell(3).setCellValue("Description");

        int rowNum = 1;
        for (Group group : groups) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(group.getId());
            row.createCell(1).setCellValue(group.getType());
            row.createCell(2).setCellValue(group.getName());
            row.createCell(3).setCellValue(group.getDescription());
        }
    }

    private static void saveGroupMemberships(Workbook workbook, ArrayList<Group> groups) {
        Sheet sheet = workbook.createSheet("StudentGroups");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("GroupID");
        header.createCell(1).setCellValue("StudentID");

        int rowNum = 1;
        for (Group group : groups) {
            for (Student student : group.getStudents()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(group.getId());
                row.createCell(1).setCellValue(student.getId());
            }
        }
    }

    private static void saveEvents(Workbook workbook, ArrayList<Event> events) {
        Sheet sheet = workbook.createSheet("Events");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Name");
        header.createCell(2).setCellValue("Description");
        header.createCell(3).setCellValue("GroupID");
        header.createCell(4).setCellValue("Date");
        header.createCell(5).setCellValue("Happened");

        int rowNum = 1;
        for (Event event : events) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(event.getId());
            row.createCell(1).setCellValue(event.getName());
            row.createCell(2).setCellValue(event.getDescription());
            row.createCell(3).setCellValue(event.getGroup().getId());
            row.createCell(4).setCellValue(event.getDate().toString());
            row.createCell(5).setCellValue(event.isHappened());
        }
    }

    private static void saveEventAttendance(Workbook workbook, ArrayList<Event> events) {
        Sheet sheet = workbook.createSheet("Attendance");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("EventID");
        header.createCell(1).setCellValue("StudentID");
        header.createCell(2).setCellValue("Attended");

        int rowNum = 1;
        for (Event event : events) {
            for (EventEntry entry : event.getEventEntries()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(event.getId());
                row.createCell(1).setCellValue(entry.getStudent().getId());
                row.createCell(2).setCellValue(entry.isAttended());
            }
        }
    }

    /**
     * Išsaugo studentus, grupes ir renginius į Excel failą.
     */
    public static void loadData(String filePath, ArrayList<Student> students, ArrayList<Group> groups) throws IOException {
        students.clear();
        groups.clear();
        ArrayList<Event> events = new ArrayList<>();

        try (FileInputStream fileIn = new FileInputStream(filePath)) {
            Workbook workbook = new XSSFWorkbook(fileIn);

            loadStudents(workbook.getSheet("Students"), students);
            loadGroups(workbook.getSheet("Groups"), groups);
            loadGroupMemberships(workbook.getSheet("StudentGroups"), students, groups);
            loadEvents(workbook.getSheet("Events"), groups, events);
            loadEventAttendance(workbook.getSheet("Attendance"), students, events);

            workbook.close();
        }
    }

    private static void loadStudents(Sheet sheet, ArrayList<Student> students) {
        HashMap<Integer, Student> map = new HashMap<>();
        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            int id = (int) row.getCell(0).getNumericCellValue();
            String name = row.getCell(1).getStringCellValue();
            Student s = StudentFactory.createStudent(id, name);
            students.add(s);
            map.put(id, s);
        }
    }

    private static void loadGroups(Sheet sheet, ArrayList<Group> groups) {
        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            int id = (int) row.getCell(0).getNumericCellValue();
            String type = row.getCell(1).getStringCellValue();
            String name = row.getCell(2).getStringCellValue();
            String desc = row.getCell(3).getStringCellValue();
            groups.add(GroupFactory.createGroup(id, type, name, desc));
        }
    }

    private static void loadGroupMemberships(Sheet sheet, ArrayList<Student> students, ArrayList<Group> groups) {
        HashMap<Integer, Student> studentMap = new HashMap<>();
        for (Student student : students) studentMap.put(student.getId(), student);

        HashMap<Integer, Group> groupMap = new HashMap<>();
        for (Group group : groups) groupMap.put(group.getId(), group);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            int groupId = (int) row.getCell(0).getNumericCellValue();
            int studentId = (int) row.getCell(1).getNumericCellValue();
            Group group = groupMap.get(groupId);
            Student student = studentMap.get(studentId);
            group.addStudent(student);
        }
    }

    private static void loadEvents(Sheet sheet, ArrayList<Group> groups, ArrayList<Event> events) {
        HashMap<Integer, Group> groupMap = new HashMap<>();
        for (Group group : groups) groupMap.put(group.getId(), group);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            int id = (int) row.getCell(0).getNumericCellValue();
            String name = row.getCell(1).getStringCellValue();
            String desc = row.getCell(2).getStringCellValue();
            Group group = groupMap.get((int) row.getCell(3).getNumericCellValue());
            LocalDate date = LocalDate.parse(row.getCell(4).getStringCellValue());
            boolean happened = row.getCell(5).getBooleanCellValue();

            events.add(EventFactory.createEvent(id, name, desc, group, date, happened));
        }
    }

    private static void loadEventAttendance(Sheet sheet, ArrayList<Student> students, ArrayList<Event> events) {
        HashMap<Integer, Event> eventMap = new HashMap<>();
        for (Event event : events) eventMap.put(event.getId(), event);

        HashMap<Integer, Student> studentMap = new HashMap<>();
        for (Student student : students) studentMap.put(student.getId(), student);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            Event event = eventMap.get((int) row.getCell(0).getNumericCellValue());
            Student student = studentMap.get((int) row.getCell(1).getNumericCellValue());
            boolean attended = row.getCell(2).getBooleanCellValue();

            for (EventEntry entry : event.getEventEntries()) {
                if (entry.getStudent().equals(student)) {
                    entry.setAttended(attended);
                    break;
                }
            }
        }
    }
}
