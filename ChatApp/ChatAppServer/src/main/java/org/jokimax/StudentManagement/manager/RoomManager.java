package org.jokimax.StudentManagement.manager;

import org.jokimax.StudentManagement.model.Room;
import org.jokimax.StudentManagement.model.User;

import java.util.HashMap;

/**
 * Valdo visus pokalbių kambarius.
 */
public class RoomManager {
    private static RoomManager instance;

    private int currId = 1;

    private HashMap<String, Room> rooms = new HashMap<>();

    /**
     * Privatus konstruktorius (Singleton).
     */
    private RoomManager() {}

    /**
     * Grąžina vienintelį RoomManager egzempliorių.
     */
    public static RoomManager getInstance() {
        if (instance == null) {
            instance = new RoomManager();
        }
        return instance;
    }

    /**
     * Gaunamas viešas kambarys pagal pavadinimą.
     */
    public Room getRoom(String name) {
        String hashkey = "r-" + name;
        return rooms.get(hashkey);
    }

    /**
     * Sukuriamas naujas viešas kambarys.
     */
    public Room createRoom(String name) {
        String hashkey = "r-" + name;
        if (rooms.containsKey(hashkey)) return null;

        Room room = new Room(currId, name);
        currId++;

        rooms.put(hashkey, room);
        return room;
    }

    /**
     * Gaunamas arba sukuriamas privatus kambarys dviem vartotojams.
     */
    public Room getPrivateChat(User user1, User user2) {
        String name;
        if (user1.getUsername().compareTo(user2.getUsername()) > 0) {
            name = user1.getUsername() + " " + user2.getUsername();
        } else {
            name = user2.getUsername() + " " + user1.getUsername();
        }

        String hashkey = "p-" + name;
        if (rooms.containsKey(hashkey)) return rooms.get(hashkey);

        Room room = new Room(currId, name);
        currId++;

        rooms.put(hashkey, room);
        return room;
    }

    /**
     * Grąžina visų kambarių sąrašą.
     */
    public HashMap<String, Room> getRooms() {
        return rooms;
    }

    /**
     * Grąžina paskutinį ID.
     */
    public int getCurrId() {
        return currId;
    }

    /**
     * Nustato ID reikšmę.
     */
    public void setCurrId(int currId) {
        this.currId = currId;
    }
}
