import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ChatServer
 * - Listens for incoming client connections
 * - Spawns a ClientHandler thread for each client
 * - Broadcasts messages to all connected clients
 *
 * Usage:
 *   java ChatServer [port]
 * Example:
 *   java ChatServer 12345
 */
public class ChatServer {

    // Thread-safe list to hold active client handlers
    private static CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        int port = 12345; // default port
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("ChatServer started on port " + port + ". Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                // Create and start a new handler thread
                ClientHandler handler = new ClientHandler(clientSocket);
                clients.add(handler);
                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Broadcast a message to all connected clients
    public static void broadcast(String message, ClientHandler excludeHandler) {
        for (ClientHandler client : clients) {
            // Optionally exclude the sender from receiving their own broadcast if desired
            if (client != excludeHandler) {
                client.sendMessage(message);
            }
        }
    }

    // Remove a client (on disconnect)
    public static void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("Removed client: " + handler.getClientName());
    }

    // Inner class: handles a single client's communication
    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader reader;
        private PrintWriter writer;
        private String clientName = "Unknown";

        ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new PrintWriter(socket.getOutputStream(), true);
            } catch (IOException e) {
                System.err.println("Error creating IO for client: " + e.getMessage());
            }
        }

        public String getClientName() {
            return clientName;
        }

        public void sendMessage(String message) {
            writer.println(message);
        }

        @Override
        public void run() {
            try {
                // Request and read the client's name
                writer.println("ENTER_NAME"); // protocol hint for client
                String name = reader.readLine();
                if (name == null || name.trim().isEmpty()) {
                    clientName = "Guest-" + socket.getPort();
                } else {
                    clientName = name.trim();
                }

                System.out.println(clientName + " connected from " + socket.getRemoteSocketAddress());
                broadcast("[Server] " + clientName + " has joined the chat.", this);
                writer.println("[Server] Welcome, " + clientName + "! Type /quit to exit.");

                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.equalsIgnoreCase("/quit")) {
                        break;
                    }

                    // Broadcast message to others
                    String messageToSend = clientName + ": " + line;
                    System.out.println(messageToSend); // server-side log
                    broadcast(messageToSend, this);

                    // Optionally send the message back to sender (echo)
                    writer.println("[you] " + line);
                }

            } catch (IOException e) {
                System.err.println("Connection error with " + clientName + ": " + e.getMessage());
            } finally {
                // Clean up
                try {
                    broadcast("[Server] " + clientName + " has left the chat.", this);
                    removeClient(this);
                    if (socket != null && !socket.isClosed()) socket.close();
                    System.out.println(clientName + " disconnected.");
                } catch (IOException e) {
                    // ignore
                }
            }
        }
    }
}
