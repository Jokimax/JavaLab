package org.jokimax.StudentManagement.model;

import org.jokimax.StudentManagement.service.Client;

import java.util.ArrayList;

/**
 * Atstovauja pokalbių kambarį.
 */
public class Room {

    private int id;
    private String name;

    private ArrayList<User> users = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();
    private ArrayList<Client> connectedClients = new ArrayList<>();

    /**
     * Sukuria kambarį su ID ir pavadinimu.
     */
    public Room(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Prideda naudotoją į kambarį.
     */
    public void addUser(User user) {
        users.add(user);
    }

    /**
     * Prideda klientą prie kambario.
     */
    public void addClient(Client client) {
        connectedClients.add(client);
    }

    /**
     * Pašalina klientą iš kambario.
     */
    public void removeClient(Client client) {
        connectedClients.remove(client);
    }

    /**
     * Prideda žinutę ir išsiunčia visiems klientams.
     */
    public void addMessage(Message message) {
        messages.add(message);
        for (Client client : connectedClients) {
            client.receiveNewMessage(message.getMessage());
        }
    }

    /**
     * Prideda žinutę neišsiunčiant klientams.
     */
    public void addMessageWithoutBroadcast(Message msg) {
        messages.add(msg);
    }

    /**
     * Grąžina visą kambario pokalbių istoriją.
     */
    public String getChat() {
        StringBuilder chat = new StringBuilder("[ROOM] " + name + "\n");
        for (Message message : messages) {
            chat.append(message.getMessage());
        }

        return chat.toString();
    }

    /**
     * Grąžina kambario ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Grąžina kambario pavadinimą.
     */
    public String getName() {
        return name;
    }

    /**
     * Grąžina visas žinutes.
     */
    public ArrayList<Message> getMessages() {
        return messages;
    }
}
