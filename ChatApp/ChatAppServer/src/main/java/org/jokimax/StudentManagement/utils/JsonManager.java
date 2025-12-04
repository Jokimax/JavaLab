package org.jokimax.StudentManagement.utils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.jokimax.StudentManagement.manager.RoomManager;
import org.jokimax.StudentManagement.manager.UserManager;
import org.jokimax.StudentManagement.model.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Atsakingas už duomenų išsaugojimą ir užkrovimą iš JSON failo.
 */
public class JsonManager {

    private static final String FILE_NAME = "data.json";

    /**
     * Išsaugo naudotojus ir kambarius į JSON failą.
     */
    public static void save() {
        JSONObject jsonObject = new JSONObject();

        JSONArray usersJson = new JSONArray();
        UserManager userManager = UserManager.getInstance();

        for (User user : userManager.getUsers().values()) {
            JSONObject userJson = new JSONObject();
            userJson.put("id", user.getId());
            userJson.put("username", user.getUsername());
            userJson.put("password", user.getEncryptedPassword());
            usersJson.put(userJson);
        }

        jsonObject.put("users", usersJson);
        jsonObject.put("nextUserId", userManager.getCurrId());

        JSONArray roomsJson = new JSONArray();
        RoomManager roomManager = RoomManager.getInstance();

        for (var entry : roomManager.getRooms().entrySet()) {
            String key = entry.getKey();
            Room room = entry.getValue();

            JSONObject roomJson = new JSONObject();
            roomJson.put("key", key);
            roomJson.put("id", room.getId());
            roomJson.put("name", room.getName());

            JSONArray messagesJson = new JSONArray();
            for (Message message : room.getMessages()) {
                JSONObject mJson = new JSONObject();
                mJson.put("type", message instanceof UserMessage ? "user" : "system");
                mJson.put("time", message.getTime().toString());
                mJson.put("message", message.getMessageRaw());

                if (message instanceof UserMessage umsg) {
                    mJson.put("username", umsg.getUser().getUsername());
                }
                messagesJson.put(mJson);
            }

            roomJson.put("messages", messagesJson);
            roomsJson.put(roomJson);
        }

        jsonObject.put("rooms", roomsJson);
        jsonObject.put("nextRoomId", roomManager.getCurrId());

        try (FileWriter wr = new FileWriter(FILE_NAME)) {
            wr.write(jsonObject.toString(4));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Užkrauna naudotojus ir kambarius iš JSON failo.
     */
    public static void load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try {
            String text = Files.readString(file.toPath());
            JSONObject jsonObject = new JSONObject(text);

            UserManager userManager = UserManager.getInstance();
            RoomManager roomManager = RoomManager.getInstance();

            JSONArray usersJson = jsonObject.getJSONArray("users");
            for (int i = 0; i < usersJson.length(); i++) {
                JSONObject userJson = usersJson.getJSONObject(i);
                User user = new User(
                        userJson.getInt("id"),
                        userJson.getString("username"),
                        userJson.getString("password"),
                        0
                );
                userManager.getUsers().put(user.getUsername(), user);
            }

            userManager.setCurrId(jsonObject.getInt("nextUserId"));

            JSONArray roomsJson = jsonObject.getJSONArray("rooms");
            for (int i = 0; i < roomsJson.length(); i++) {
                JSONObject roomJson = roomsJson.getJSONObject(i);

                String key = roomJson.getString("key");
                Room room = new Room(roomJson.getInt("id"), roomJson.getString("name"));

                JSONArray messagesJson = roomJson.getJSONArray("messages");
                for (int j = 0; j < messagesJson.length(); j++) {
                    JSONObject messageJson = messagesJson.getJSONObject(j);
                    String type = messageJson.getString("type");
                    String message = messageJson.getString("message");
                    String time = messageJson.getString("time");

                    if (type.equals("system")) {
                        room.addMessageWithoutBroadcast(new SystemMessage(message, time));
                    } else {
                        User user = userManager.getUser(messageJson.getString("username"));
                        room.addMessageWithoutBroadcast(new UserMessage(user, message, time));
                    }
                }

                roomManager.getRooms().put(key, room);
            }

            roomManager.setCurrId(jsonObject.getInt("nextRoomId"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
