package org.jokimax.studentmanagement.model;

/**
 * Neformalaus ugdymo grupės tipas.
 */
public class Extracurricular extends Group {
    public Extracurricular(int id, String name, String description) {
        super(id, name, description);
    }

    /** {@inheritDoc} */
    @Override
    public String getType() {
        return "Extracurricular";
    }
}
