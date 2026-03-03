package org.example.server;

import org.example.entity.Slot;
import org.example.service.ReservationService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ReservationService reservationService;
    private final String clientToken;

    public ClientHandler(Socket socket, ReservationService service, String clientToken) {
        this.socket = socket;
        this.reservationService = service;
        this.clientToken = clientToken;
    }

    @Override
    public void run() {
        System.out.println("Client connected: " + clientToken);

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {

            out.println("WELCOME TO RESERVIBE! Your Session ID is: " + clientToken);
            out.println("Available commands: LIST, RESERVE <id>, MY, CANCEL <id>, EXIT");

            String inputLine;
            while ((inputLine = in.readLine()) != null) {

                String command = inputLine.trim();
                if (command.isEmpty()) continue;

                String[] parts = command.split("\\s+");
                String action = parts[0].toUpperCase();

                String response = "Unknown command.";

                try {
                    switch (action) {
                        case "LIST":
                            response = handleList();
                            break;
                        case "RESERVE":
                            if (parts.length < 2) response = "Error: Please specify the slot ID (e.g., RESERVE 1).";
                            else response = reservationService.reserveSlot(Long.parseLong(parts[1]), clientToken);
                            break;
                        case "MY":
                            response = handleMyReservations();
                            break;
                        case "CANCEL":
                            if (parts.length < 2) response = "Error: Please specify the reservation ID (e.g., CANCEL 5).";
                            else response = reservationService.cancelReservation(Long.parseLong(parts[1]), clientToken);
                            break;
                        case "EXIT":
                            out.println("Goodbye!");
                            return;
                        default:
                            response = "Invalid command. Available: LIST, RESERVE <id>, MY, CANCEL <id>, EXIT";
                    }
                } catch (NumberFormatException e) {
                    response = "Error: ID must be a numeric value.";
                } catch (Exception e) {
                    response = "Internal error: " + e.getMessage();
                    e.printStackTrace();
                }

                out.println(response);
            }

        } catch (IOException e) {
            System.out.println("Connection error with client " + clientToken + ": " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
            }
            System.out.println("Client disconnected: " + clientToken);
        }
    }

    private String handleList() {
        List<Slot> slots = reservationService.getAllSlots();
        if (slots.isEmpty()) return "No time slots available.";
        
        StringBuilder sb = new StringBuilder("Available Time Slots:\n");
        for (Slot s : slots) {
            String status = s.available ? "FREE" : "BOOKED";
            sb.append(String.format("[%d] %s - %s\n", s.id, s.time, status));
        }
        return sb.toString().trim();
    }

    private String handleMyReservations() {
        List<String> myRes = reservationService.getClientReservations(clientToken);
        if (myRes.isEmpty()) return "You have no active reservations.";
        return "Your Reservations:\n" + String.join("\n", myRes);
    }
}
