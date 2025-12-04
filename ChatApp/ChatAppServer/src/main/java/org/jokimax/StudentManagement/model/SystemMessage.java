package org.jokimax.StudentManagement.model;

/**
 * Sisteminė žinutė (be naudotojo).
 */
public class SystemMessage extends Message {

    public SystemMessage(String message) {
        super(message);
    }

    public SystemMessage(String message, String time) {
        super(message, time);
    }

    @Override
    public String getMessage() {
        return "[SYSTEM]\n" + time.toString() + "\n" + message + "\n\n";
    }
}
