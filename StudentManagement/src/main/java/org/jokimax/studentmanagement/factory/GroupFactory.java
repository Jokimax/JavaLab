package org.jokimax.studentmanagement.factory;

import org.jokimax.studentmanagement.model.*;

import java.time.LocalDate;

public class GroupFactory {
    private static int id = 1;

    public static Group createGroup(String type, String name, String description) {
        Group res = switch (type.toLowerCase()) {
            case "course" -> new Course(id, name, description);
            case "extracurricular" -> new Extracurricular(id, name, description);
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };
        id++;
        return res;
    }

    public static Group createGroup(int id, String type, String name, String description) {
        Group res = switch (type.toLowerCase()) {
            case "course" -> new Course(id, name, description);
            case "extracurricular" -> new Extracurricular(id, name, description);
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };
        if(GroupFactory.id <= id) {
            GroupFactory.id = id + 1;
        }
        return res;
    }
}
