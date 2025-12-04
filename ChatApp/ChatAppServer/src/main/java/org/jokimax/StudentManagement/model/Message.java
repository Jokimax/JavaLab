package org.jokimax.StudentManagement.model;

import java.time.LocalDateTime;

/**
 * Bendra abstrakti žinutės klasė.
 */
public abstract class Message {

    protected String message;
    protected LocalDateTime time;

    /**
     * Sukuria žinutę su nurodytu laiku.
     */
    public Message(String message, String time) {
        this.message = message;
        this.time = LocalDateTime.parse(time);
    }

    /**
     * Sukuria žinutę su dabartiniu laiku.
     */
    public Message(String message) {
        this.message = message;
        time = LocalDateTime.now();
    }

    /**
     * Grąžina žinutę formatuotą.
     */
    public abstract String getMessage();

    /**
     * Grąžina žinutės laiką.
     */
    public LocalDateTime getTime() {
        return time;
    }

    /**
     * Grąžina neapdorotą tekstą.
     */
    public String getMessageRaw() {
        return message;
    }
}
