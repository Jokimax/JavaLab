package org.jokimax.studentmanagement.factory;

import org.jokimax.studentmanagement.model.Course;
import org.jokimax.studentmanagement.model.Extracurricular;
import org.jokimax.studentmanagement.model.Group;
import org.jokimax.studentmanagement.model.Student;

public class StudentFactory {
    private static int id = 1;

    public static Student createStudent(String name) {
        Student res = new Student(id, name);
        id++;
        return res;
    }

    public static Student createStudent(int id, String name) {
        Student res = new Student(id, name);
        if(StudentFactory.id <= id) {
            StudentFactory.id = id + 1;
        }
        return res;
    }
}
