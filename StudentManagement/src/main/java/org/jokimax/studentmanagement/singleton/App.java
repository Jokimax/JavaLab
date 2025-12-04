package org.jokimax.studentmanagement.singleton;

import com.opencsv.exceptions.CsvValidationException;
import org.jokimax.studentmanagement.model.*;
import org.jokimax.studentmanagement.util.CSVFileManager;
import org.jokimax.studentmanagement.util.ExcelFileManager;

import java.io.IOException;

import java.util.ArrayList;

public class App {
    private static App instance;

    private ArrayList<Student> students = new ArrayList<>();
    private ArrayList<Group> groups = new ArrayList<>();

    public static App getInstance() {
        if (instance == null) {
            instance = new App();
        }
        return instance;
    }

    public void setStudents(ArrayList<Student> students) {
        this.students = students;

    }

    public void setGroups(ArrayList<Group> groups) {
        this.groups = groups;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<Group> getGroups() {
        return groups;
    }

    public void saveToExcel() {
        try {
            ExcelFileManager.saveData("data.xlsx",  students, groups);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadFromExcel() {
        try {
            ExcelFileManager.loadData("data.xlsx", students, groups);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveToCSV() {
        try {
            CSVFileManager.saveData("data", students, groups);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadFromCSV() {
        try {
            CSVFileManager.loadData("data", students, groups);
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException(e);
        }
    }

    public void addStudent(Student newStudent) {
        students.add(newStudent);
    }

    public void addGroup(Group newGroup) {
        groups.add(newGroup);
    }

    public void removeStudent(Student student) {
        students.remove(student);
        for (Group group : groups) {
            if (group.getStudents().contains(student)) group.removeStudent(student);
        }
    }

    public void removeGroup(Group group) {
        groups.remove(group);
        for (Student student : students) {
            if (student.getGroups().contains(group)) student.removeGroup(group);
        }
    }
}
