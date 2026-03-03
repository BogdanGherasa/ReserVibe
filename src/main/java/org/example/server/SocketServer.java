package org.example.server;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.example.service.ReservationService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class SocketServer {

    @ConfigProperty(name = "server.port", defaultValue = "8080")
    int port;

    @Inject
    ReservationService reservationService;

    private final AtomicInteger clientCounter = new AtomicInteger(0);

    void onStart(@Observes StartupEvent ev) {
        new Thread(this::runServer).start();
    }

    private void runServer() {
        System.out.println("=========================================");
        System.out.println("SERVER STARTED ON PORT " + port);
        System.out.println("Waiting for connections...");
        System.out.println("=========================================");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {

                Socket clientSocket = serverSocket.accept();

                int clientId = clientCounter.incrementAndGet();
                String clientToken = "Client-" + clientId;

                ClientHandler handler = new ClientHandler(clientSocket, reservationService, clientToken);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Critical server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
