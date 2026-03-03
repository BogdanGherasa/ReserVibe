package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Main {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 8080;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("       RESERVIBE - RESERVATION CLIENT     ");
        System.out.println("=========================================");
        System.out.println("Connecting to server at " + SERVER_ADDRESS + ":" + SERVER_PORT + "...");

        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected successfully!");

            Thread listenerThread = new Thread(() -> {
                try {
                    String serverResponse;
                    while ((serverResponse = in.readLine()) != null) {
                        System.out.println("\n[SERVER]: " + serverResponse);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.println("\nConnection to the server lost.");
                }
            });
            listenerThread.setDaemon(true);
            listenerThread.start();

            System.out.println("Enter commands (LIST, RESERVE <id>, MY, CANCEL <id>, EXIT):");
            System.out.print("> ");

            while (true) {
                if (scanner.hasNextLine()) {
                    String command = scanner.nextLine();
                    out.println(command);

                    if ("EXIT".equalsIgnoreCase(command.trim())) {
                        System.out.println("Closing client...");
                        break;
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Error: Could not connect to the server.");
            System.err.println("Make sure the SERVER is running on port " + SERVER_PORT);
        }
    }
}
