# ReserVibe - Real-time Reservation System

ReserVibe is a hybrid reservation system that combines the power of the **Quarkus** framework with a custom **Java Socket Server** to provide a real-time, lightweight booking experience. It uses **Hibernate ORM with Panache** for seamless database interactions and **PostgreSQL** for reliable data persistence.

## 🚀 Features

- **Hybrid Architecture**: Leverages Quarkus for dependency injection and lifecycle management, while maintaining a high-performance Socket Server for client connections.
- **Real-time Interaction**: Clients connect via TCP sockets to receive instant updates and perform actions.
- **Persistence**: Fully integrated with PostgreSQL using Hibernate ORM.
- **Multi-client Support**: Handles multiple concurrent client sessions using a threaded architecture.
- **Command-Line Interface**: Simple and intuitive command-based interaction for users.

## 🏗️ Architecture

The project is divided into several key components:
- **Server**: A custom `SocketServer` that listens for incoming TCP connections.
- **Client Handlers**: Each connected client is managed by a dedicated `ClientHandler` thread.
- **Service Layer**: `ReservationService` handles the business logic, ensuring thread-safe transactions.
- **Entities**: Panache-based `Slot` and `Reservation` models for simplified database operations.

## 🛠️ Tech Stack

- **Java 21**
- **Quarkus 3.15+**
- **Hibernate ORM (Panache)**
- **PostgreSQL**
- **Maven**

## 🚦 Getting Started

### Prerequisites

- JDK 21 or higher
- Maven 3.9+
- PostgreSQL instance running

### Database Setup

1. Create a database named `postgres` (or as configured in `application.properties`).
2. Update `src/main/resources/application.properties` with your database credentials if they differ from the defaults.

### Running the Server

Start the Quarkus application in development mode:

```bash
mvn quarkus:dev
```

This will initialize the database schema and start the Socket Server on port `8080`.

### Running the Client

You can run the client using the `Main` class. If you are using an IDE, simply run `org.example.Main`. Alternatively, use Maven:

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## 🎮 Commands

Once connected, the client supports the following commands:

- `LIST`: View all available and booked time slots.
- `RESERVE <id>`: Book a specific time slot by its ID.
- `MY`: View your active reservations for the current session.
- `CANCEL <id>`: Cancel one of your reservations by its ID.
- `EXIT`: Safely disconnect from the server.

## 📝 License

This project is open-source and available under the [MIT License](LICENSE).
