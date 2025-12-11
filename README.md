# Java Swing Chat Application

This is a classic client-server chat application built with Java, demonstrating core concepts of network programming with sockets and GUI development with Swing. It features a multi-threaded server that can handle multiple clients simultaneously and a user-friendly graphical interface for chatting.

## Features

- **Multi-Client Support**: The server uses a thread pool to manage connections from multiple clients concurrently.
- **Graphical User Interface**: Both the client and server have a clean GUI built with Java Swing.
- **Modern Chat UI**: The client-side chat window is styled to resemble modern messaging apps like Telegram, with colored message bubbles for sent and received messages.
- **Bidirectional Communication**: Clients can chat with each other, and the server administrator can broadcast messages to all connected clients.
- **Graceful Disconnection**: The server and client handle disconnections properly, releasing resources and updating logs.

## Technologies Used

- **Java**: Core programming language.
- **Java Sockets**: For network communication between the client and server.
- **Java Swing**: For building the graphical user interface.
- **Multithreading**: The server uses an `ExecutorService` to handle each client in a separate thread.

## How to Run the Application

You will need to have a Java Development Kit (JDK) installed on your system to compile and run the application.

### 1. Compile the Code

Open a terminal or command prompt, navigate to the root directory of the project (`Chat App/`), and compile the `.java` files:

```sh
javac Server.java Client.java
```

### 2. Start the Server

In the same terminal, start the server. A GUI window will appear to log server activity.

```sh
java Server
```

### 3. Start One or More Clients

Open a **new terminal window** for each client you wish to run. In each new terminal, execute the following command:

```sh
java Client
```