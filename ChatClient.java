import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * ChatClient
 * - Connects to ChatServer
 * - Sends user-typed messages
 * - Prints messages received from the server
 *
 * Usage:
 *   java ChatClient [host] [port]
 * Example:
 *   java ChatClient localhost 12345
 */
public class ChatClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 12345;

        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try { port = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
        }

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connected to chat server " + host + ":" + port);

            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
            Scanner console = new Scanner(System.in);

            // Reader thread to print messages from server
            Thread readerThread = new Thread(() -> {
                try {
                    String serverMsg;
                    while ((serverMsg = serverIn.readLine()) != null) {
                        // Protocol: server may send ENTER_NAME prompt
                        if (serverMsg.equals("ENTER_NAME")) {
                            System.out.print("Enter your name: ");
                            String name = console.nextLine();
                            serverOut.println(name);
                            continue;
                        }
                        System.out.println(serverMsg);
                    }
                } catch (IOException e) {
                    System.err.println("Connection closed.");
                }
            });
            readerThread.start();

            // Main thread: read from console and send to server
            while (true) {
                String input = console.nextLine();
                if (input == null) break;
                input = input.trim();
                serverOut.println(input);
                if (input.equalsIgnoreCase("/quit")) {
                    break;
                }
            }

            // Cleanup
            System.out.println("Disconnecting...");
            readerThread.interrupt();
        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        }
    }
}
