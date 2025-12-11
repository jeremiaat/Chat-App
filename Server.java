import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.*;
import java.awt.*;

public class Server {

    // The port that the server will listen on.
    private static final int PORT = 9090;

    // A set of all the print writers for all the clients. This is used for broadcasting messages.
    private static Set<PrintWriter> clientWriters = new HashSet<>();

    public static void main(String[] args) {
        // Create the server GUI
        JFrame frame = new JFrame("Chat Server");
        JTextArea messageArea = new JTextArea(16, 50);
        messageArea.setEditable(false);
        frame.getContentPane().add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JTextField textField = new JTextField(50);
        textField.addActionListener(e -> {
            String message = "SERVER: " + textField.getText();
            textField.setText("");
            synchronized (clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message);
                }
            }
            final String msg = message;
            SwingUtilities.invokeLater(() -> messageArea.append(msg + "\n"));
        });
        frame.getContentPane().add(textField, BorderLayout.SOUTH);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);

        messageArea.append("The chat server is running on port " + PORT + "\n");
        // A thread pool for handling client connections efficiently.
        ExecutorService pool = Executors.newFixedThreadPool(500);
        try (ServerSocket listener = new ServerSocket(PORT)) {
            while (true) {
                // Wait for a client to connect, then submit a new task to the thread pool.
                pool.execute(new ClientHandler(listener.accept(), messageArea));
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> messageArea.append("Server startup error: " + e.getMessage() + "\n"));
        }
    }

    /**
     * A handler for a client connection. It runs in a separate thread.
     */
    private static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private JTextArea messageArea;

        public ClientHandler(Socket socket, JTextArea messageArea) {
            this.socket = socket;
            this.messageArea = messageArea;
        }

        public void run() {
            try {
                // Initialize streams for communication with the client.
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Add the client's print writer to the set of all writers.
                // This needs to be synchronized because other threads might be accessing it.
                synchronized (clientWriters) {
                    clientWriters.add(out);
                }

                SwingUtilities.invokeLater(() -> messageArea.append("Accepted new connection from " + socket.getInetAddress() + "\n"));

                // Accept messages from this client and broadcast them.
                String message;
                while ((message = in.readLine()) != null) {
                    final String msg = message;
                    SwingUtilities.invokeLater(() -> messageArea.append("Received: " + msg + "\n"));
                    synchronized (clientWriters) {
                        for (PrintWriter writer : clientWriters) {
                            writer.println(msg);
                        }
                    }
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> messageArea.append("Error with client: " + e.getMessage() + "\n"));
            } finally {
                // When the client disconnects, remove its writer and close the socket.
                if (out != null) {
                    synchronized (clientWriters) {
                        clientWriters.remove(out);
                    }
                }
                try {
                    socket.close();
                    SwingUtilities.invokeLater(() -> messageArea.append("Closed connection with " + socket.getInetAddress() + "\n"));
                } catch (IOException e) {
                    // Ignore
                }
            }
        }
    }
}
