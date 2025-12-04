package org.jokimax.studentmanagement.model;

/**
 * Kursų grupės tipas.
 */
public class Course extends Group {
    public Course(int id, String name, String description) {
        super(id, name, description);
    }

    /** {@inheritDoc} */
    @Override
    public String getType() {
        return "Course";
    }
}
