package org.jokimax.StudentManagement.model;

/**
 * Vartotojo žinutė (su siuntėju).
 */
public class UserMessage extends Message {

    private User user;

    /**
     * Sukuria vartotojo žinutę.
     */
    public UserMessage(User user, String message) {
        super(message);
        this.user = user;
    }

    /**
     * Sukuria vartotojo žinutę su nurodytu laiku.
     */
    public UserMessage(User user, String message, String time) {
        super(message, time);
        this.user = user;
    }

    @Override
    public String getMessage() {
        return user.getUsername() + "\n" + time.toString() + "\n" + message + "\n\n";
    }

    /**
     * Grąžina žinutės siuntėją.
     */
    public User getUser() {
        return user;
    }
}
