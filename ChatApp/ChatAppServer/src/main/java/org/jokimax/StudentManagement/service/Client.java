package org.jokimax.StudentManagement.service;

import org.jokimax.StudentManagement.Main;
import org.jokimax.StudentManagement.manager.RoomManager;
import org.jokimax.StudentManagement.manager.UserManager;
import org.jokimax.StudentManagement.model.Room;
import org.jokimax.StudentManagement.model.User;
import org.jokimax.StudentManagement.model.UserMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Kliento klasė, kuri apdoroja vieno prisijungusio vartotojo veiksmus ir komandas.
 */
public class Client implements Runnable {
    private Socket socket;
    private User user;
    private Room room;

    private RoomManager roomManager;
    private UserManager userManager;

    private BufferedReader input;
    private PrintWriter output;

    /**
     * Sukuria klientą su pateiktu „socket“ ryšiu.
     */
    public Client(Socket socket) {
        this.socket = socket;

        roomManager = RoomManager.getInstance();
        userManager = UserManager.getInstance();

        try {
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Pagrindinis kliento darbo ciklas (thread).
     */
    @Override
    public void run() {
        try {
            String line;
            while ((line = input.readLine()) != null) {
                processLine(line);
            }

        } catch (IOException ignored) {

        } finally {
            cleanup();
        }
    }

    /**
     * Apdoroja iš kliento gautą eilutę (komandą arba žinutę).
     */
    private void processLine(String line) {
        if (line.startsWith("\\")) {
            if (line.startsWith("\\login")) {
                String[] parts = line.split(" ");
                if (parts.length < 3) {
                    output.println("Enter username and password!");
                    return;
                }
                login(parts[1], parts[2]);
            } else if (line.startsWith("\\register")) {
                String[] parts = line.split(" ");
                if (parts.length < 3) {
                    output.println("Enter username and password!");
                    return;
                }
                register(parts[1], parts[2]);
            } else if (line.startsWith("\\logout")) {
                logout();
            } else if (line.startsWith("\\join")) {
                String[] parts = line.split(" ");
                if (parts.length < 2) {
                    output.println("Enter the rooms name!");
                    return;
                }
                join(parts[1]);
            } else if (line.startsWith("\\create")) {
                String[] parts = line.split(" ");
                if (parts.length < 2) {
                    output.println("Enter the rooms name!");
                    return;
                }
                create(parts[1]);
            } else if (line.startsWith("\\msg")) {
                String[] parts = line.split(" ");
                if (parts.length < 2) {
                    output.println("Enter the username of the user you want to message!");
                    return;
                }
                msg(parts[1]);
            } else if (line.startsWith("\\leave")) {
                leave();
            } else if (line.startsWith("\\disconnect")) {

            } else {
                output.println("Unrecognized command! Available commands " +
                        "\n \\login [USERNAME] [PASSWORD]" +
                        "\n \\register [USERNAME] [PASSWORD]" +
                        "\n \\logout" +
                        "\n \\join [ROOM_NAME]" +
                        "\n \\create [ROOM_NAME]" +
                        "\n \\msg [USERNAME]" +
                        "\n \\leave" +
                        "\n \\disconnect");
            }
        } else {
            processMessage(line);
        }
        output.flush();
    }

    /**
     * Vartotojo prisijungimas.
     */
    private void login(String username, String password) {
        if (user != null) {
            output.println("Already logged in!");
            return;
        }

        user = userManager.login(username, password);
        if (user == null) {
            output.println("Login data incorrect!");
        } else {
            output.println("Successfully logged into account " + username + ".");
        }
    }

    /**
     * Naujo vartotojo registracija.
     */
    private void register(String username, String password) {
        if (user != null) {
            output.println("Already logged in!");
            return;
        }

        User newUser = userManager.register(username, password);
        if (newUser == null) {
            output.println("Account with that username already exists!");
        } else {
            output.println("Successfully created account " + username + ".");
        }
    }

    /**
     * Atsijungia vartotojas nuo sistemos.
     */
    private void logout() {
        if (user == null) {
            output.println("Not logged in!");
        } else {
            if (room != null) {
                room.removeClient(this);
            }
            room = null;
            user = null;
            output.println("Logged out successfully!");
        }
    }

    /**
     * Prisijungiama prie viešo kambario.
     */
    private void join(String name) {
        if (user == null) {
            output.println("Not logged in!");
            return;
        }

        if (room != null) {
            output.println("In a room! Do \\leave to leave.");
            return;
        }

        room = roomManager.getRoom(name);
        if (room == null) {
            output.println("Room " + name + " doesn't exist create it using \\create " + name + "!");
        } else {
            room.addClient(this);
            output.println("Successfully joined room " + name + ".");
            output.print(room.getChat());
        }
    }

    /**
     * Sukuriamas naujas kambarys.
     */
    private void create(String name) {
        if (user == null) {
            output.println("Not logged in!");
            return;
        }

        if (room != null) {
            output.println("In a room! Do /leave to leave.");
            return;
        }

        room = roomManager.createRoom(name);
        if (room == null) {
            output.println("Room " + name + " already exists join it using \\join " + name + "!");
        } else {
            room.addClient(this);
            output.println("Successfully created room " + name + "!");
            output.print(room.getChat());
        }
    }

    /**
     * Pradedamas privatus pokalbis su kitu vartotoju.
     */
    private void msg(String username) {
        if (user == null) {
            output.println("Not logged in!");
            return;
        }

        if (room != null) {
            output.println("In a room! Do \\leave to leave.");
            return;
        }

        User otherUser = userManager.getUser(username);
        if (otherUser == null) {
            output.println("User with username " + username + " doesn't exist.");
            return;
        }

        room = roomManager.getPrivateChat(user, otherUser);
        room.addClient(this);
        output.println("Now messaging " + username + " privately.");
        output.print(room.getChat());
    }

    /**
     * Išeinama iš kambario.
     */
    private void leave() {
        if (room == null) {
            output.println("Not in a room!");
            return;
        }

        String name = room.getName();
        room.removeClient(this);
        room = null;
        output.println("Left " + name + " room.");
    }

    /**
     * Išsiunčiama žinutė į esamą kambarį.
     */
    private void processMessage(String message) {
        if (room != null) {
            UserMessage newMessage = new UserMessage(user, message);
            room.addMessage(newMessage);
        } else {
            output.println("Sending message failed. Not connected to any rooms!");
        }
    }

    /**
     * Uždaromi resursai atsijungus klientui.
     */
    private void cleanup() {
        try {
            Main.removeClient(this);
            if (room != null) room.removeClient(this);
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Gaunama nauja žinutė iš kambario.
     */
    public void receiveNewMessage(String message) {
        output.print(message);
        output.flush();
    }
}
