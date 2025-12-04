package org.jokimax.StudentManagement.model;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Vartotojo (naudotojo) modelis.
 */
public class User {

    private int id;
    private String username;
    private String encryptedPassword;

    /**
     * Sukuria vartotoją ir užšifruoja slaptažodį.
     */
    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        encryptedPassword = encoder.encode(password);
    }

    /**
     * Sukuria vartotoją iš jau užšifruoto slaptažodžio (naudojama „load“).
     */
    public User(int id, String username, String encryptedPassword, int unused) {
        this.id = id;
        this.username = username;
        this.encryptedPassword = encryptedPassword;
    }

    /**
     * Patikrina slaptažodžio teisingumą.
     */
    public boolean login(String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.matches(password, encryptedPassword);
    }

    /**
     * Grąžina vartotojo ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Grąžina vartotojo vardą.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Grąžina užšifruotą slaptažodį.
     */
    public String getEncryptedPassword() {
        return encryptedPassword;
    }
}
