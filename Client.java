import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

public class Client {

    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int SERVER_PORT = 9090;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private JFrame frame = new JFrame("Chatter");
    private JTextField textField = new JTextField(50);
    private JTextPane messagePane = new JTextPane();
    private HTMLEditorKit editorKit = new HTMLEditorKit();
    private HTMLDocument document = new HTMLDocument();
    private String userName;

    public Client() {
        // --- UI Color and Font Scheme ---
        Color backgroundColor = new Color(240, 240, 240); // A light gray
        Color messagePaneColor = Color.WHITE;
        Color textColor = new Color(50, 50, 50);
        Font appFont = new Font("Segoe UI", Font.PLAIN, 14); // A clean, modern font

        // Layout GUI
        frame.getContentPane().setBackground(backgroundColor);

        messagePane.setEditable(false);
        messagePane.setEditorKit(editorKit);
        messagePane.setDocument(document);
        messagePane.setBackground(messagePaneColor);
        messagePane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(backgroundColor);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        JLabel messageLabel = new JLabel("Message: ");
        messageLabel.setFont(appFont);
        messageLabel.setForeground(textColor);
        panel.add(messageLabel, BorderLayout.WEST);
        panel.add(textField, BorderLayout.CENTER);

        frame.getContentPane().add(new JScrollPane(messagePane), BorderLayout.CENTER);
        frame.getContentPane().add(panel, BorderLayout.SOUTH);
        frame.setSize(500, 400);

        textField.setFont(appFont);
        textField.setEditable(false);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Add Listeners
        textField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textField.getText();
                if (text != null && !text.trim().isEmpty()) {
                    out.println(userName + ": " + text);
                }
                textField.setText("");
            }
        });
    }

    private void appendMessage(String message) {
        try {
            boolean isSelf = message.startsWith(userName + ":");
            // More distinct colors for message bubbles
            String alignment = isSelf ? "right" : "left";
            String bgColor = isSelf ? "#DDEEFF" : "#EAEAEA"; // Light blue for self, light gray for others
            String sanitizedMessage = message.replace("<", "&lt;").replace(">", "&gt;");

            String formattedMessage = String.format("<div align='%s'><p style='font-family:Segoe UI,sans-serif; font-size:11pt; background-color:%s; padding:8px; margin:3px; border-radius:10px; max-width:70%%;'>%s</p></div>", alignment, bgColor, sanitizedMessage.replace("\n", "<br>"));
            editorKit.insertHTML(document, document.getLength(), formattedMessage, 0, 0, null);
            messagePane.setCaretPosition(document.getLength()); // Auto-scroll
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getName() {
        return JOptionPane.showInputDialog(
            frame,
            "Choose a screen name:",
            "Screen name selection",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    private void run() throws IOException {
        try {
            // Make connection and initialize streams
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
    
            // Process all messages from server
            while (true) {
                String line = in.readLine();
                if (line != null) {
                    SwingUtilities.invokeLater(() -> appendMessage(line));
                } else {
                    break; // Server closed the connection
                }
            }
        } finally {
            // This block will be executed when the loop breaks or an exception occurs.
            if (socket != null) {
                socket.close();
            }
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        client.frame.setVisible(true);

        // Get user name
        client.userName = client.getName();
        if (client.userName == null || client.userName.trim().isEmpty()) {
            System.exit(0);
        }
        client.frame.setTitle("Chatter - " + client.userName);
        client.textField.setEditable(true);

        // Start a new thread to handle incoming messages from the server
        Thread readerThread = new Thread(() -> {
            try {
                client.run();
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(client.frame, "Connection to the server has been lost.", "Connection Error", JOptionPane.ERROR_MESSAGE));
                System.exit(1);
            }
        });
        readerThread.start();
    }
}
