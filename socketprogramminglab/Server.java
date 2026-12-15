package socketprogramminglab;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class Server {
    private static final int DEFAULT_PORT = 5000;

    private Server() { }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("SMARTHIRE_SOCKET_PORT", String.valueOf(DEFAULT_PORT)));
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SmartHire Java socket server listening on port " + port + "...");
            while (true) {
                try (Socket socket = serverSocket.accept()) {
                    System.out.println("Client connected: " + socket.getInetAddress());
                    serveClient(socket);
                    System.out.println("Session ended.");
                } catch (IOException error) {
                    System.err.println("Client session failed: " + error.getMessage());
                }
            }
        }
    }

    private static void serveClient(Socket socket) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
            String request;
            while ((request = reader.readLine()) != null) {
                System.out.println("Raw request: " + request);
                String response = calculate(request);
                writer.write(response);
                writer.newLine();
                writer.flush();
                System.out.println("Response: " + response);
                if (request.startsWith("4:")) {
                    break;
                }
            }
        }
    }

    private static String calculate(String request) {
        String[] parts = request.split(":", -1);
        if (parts.length != 2) {
            return "Invalid format received. Expected: choice:number";
        }

        final int choice;
        try {
            choice = Integer.parseInt(parts[0]);
        } catch (NumberFormatException error) {
            return "Invalid format received. Expected: choice:number";
        }

        if (choice == 4 && parts[1].isEmpty()) {
            return "Goodbye! Connection closing.";
        }

        final double number;
        try {
            number = Double.parseDouble(parts[1]);
        } catch (NumberFormatException error) {
            return "Invalid number received.";
        }
        if (!Double.isFinite(number)) {
            return "Please send a finite number.";
        }

        switch (choice) {
            case 1:
                return "Square of " + number + " = " + (number * number);
            case 2:
                return "Cube of " + number + " = " + (number * number * number);
            case 3:
                return number < 0
                        ? "Square root is not defined for negative numbers (real)."
                        : "Square root of " + number + " = " + Math.sqrt(number);
            case 4:
                return "Goodbye! Connection closing.";
            default:
                return "Invalid option. Choose 1-4.";
        }
    }
}
