package org.jokimax.StudentManagement;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Konsolinis klientas, prisijungiantis prie serverio ir siunčiantis / gaunantis žinutes.
 */
public class Main {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket( "127.0.0.1", 6969);

            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

            Thread listener = new Thread(() -> {
                char[] buffer = new char[1024];
                int len;
                try {
                    while ((len = input.read(buffer)) != -1) {
                        System.out.print(new String(buffer, 0, len));
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server!");
                }
            });

            listener.start();

            Scanner scanner = new Scanner(System.in);
            while (true) {
                String line = scanner.nextLine();
                System.out.print("\033[1F\33[K\n");
                System.out.flush();
                output.println(line);

                if (line.startsWith("\\disconnect")) {
                    break;
                }
            }

            socket.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}