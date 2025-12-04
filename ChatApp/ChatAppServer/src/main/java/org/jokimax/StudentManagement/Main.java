package org.jokimax.StudentManagement;

import org.jokimax.StudentManagement.service.Client;
import org.jokimax.StudentManagement.utils.JsonManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pagrindinė serverio paleidimo klasė.
 *  @author Jonas Žilys Inf grp 2 pogrp 2
 */
public class Main {

    /** Prisijungę klientai */
    private static List<Client> connectedClients = Collections.synchronizedList(new ArrayList<>());

    /**
     * Programos paleidimo taškas.
     */
    public static void main(String[] args) {
        JsonManager.load();

        try {
            ServerSocket serverSocket = new ServerSocket(6969);
            Runtime.getRuntime().addShutdownHook(new Thread(JsonManager::save));

            while (true) {
                Socket clientSocket = serverSocket.accept();

                Client client = new Client(clientSocket);
                connectedClients.add(client);
                new Thread(client).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Pašalina klientą iš prisijungusių sąrašo.
     */
    public static void removeClient(Client client) {
        connectedClients.remove(client);
    }
}
