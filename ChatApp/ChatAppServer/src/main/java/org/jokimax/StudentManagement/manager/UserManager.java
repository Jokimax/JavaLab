package org.jokimax.StudentManagement.manager;

import org.jokimax.StudentManagement.model.User;

import java.util.HashMap;

/**
 * Tvarko visus vartotojus ir autentifikaciją.
 */
public class UserManager {
    private static UserManager instance;

    private int currId = 1;

    private HashMap<String, User> users = new HashMap<>();

    /**
     * Privatus konstruktorius (Singleton).
     */
    private UserManager() {}

    /**
     * Grąžina vienintelį UserManager egzempliorių.
     */
    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    /**
     * Prisijungimas prie sistemos.
     */
    public User login(String username, String password) {
        User user = users.get(username);
        if (user == null) return null;

        if (user.login(password)) return user;
        return null;
    }

    /**
     * Registruoja naują vartotoją.
     */
    public User register(String username, String password) {
        if (users.containsKey(username)) return null;

        User user = new User(currId, username, password);
        currId++;
        users.put(username, user);
        return user;
    }

    /**
     * Grąžina vartotoją pagal vardą.
     */
    public User getUser(String username) {
        return users.get(username);
    }

    /**
     * Grąžina visus registruotus vartotojus.
     */
    public HashMap<String, User> getUsers() {
        return users;
    }

    /**
     * Grąžina einamą ID.
     */
    public int getCurrId() {
        return currId;
    }

    /**
     * Nustato einamą ID.
     */
    public void setCurrId(int currId) {
        this.currId = currId;
    }
}
