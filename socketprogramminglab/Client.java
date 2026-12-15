package socketprogramminglab;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class Client {
    private static final int DEFAULT_PORT = 5000;

    private Client() { }

    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("SMARTHIRE_SOCKET_PORT", String.valueOf(DEFAULT_PORT)));
        try (Socket socket = new Socket("127.0.0.1", port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
             Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter a test number: ");
            while (!scanner.hasNextDouble()) {
                System.out.print("Please enter a valid number: ");
                scanner.next();
            }
            double number = scanner.nextDouble();
            int choice;

            do {
                System.out.println("\n=== MENU ===");
                System.out.println("1) Square");
                System.out.println("2) Cube");
                System.out.println("3) Square Root");
                System.out.println("4) Exit");
                System.out.print("Select option (1-4): ");
                while (!scanner.hasNextInt()) {
                    System.out.print("Please enter a valid option (1-4): ");
                    scanner.next();
                }
                choice = scanner.nextInt();

                String request = choice == 4 ? "4:" : choice + ":" + number;
                writer.write(request);
                writer.newLine();
                writer.flush();

                String response = reader.readLine();
                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }
                System.out.println("Server: " + response);
            } while (choice != 4);
        } catch (IOException error) {
            System.err.println("Could not connect to the Java server on port " + port + ". Start Server first.");
            error.printStackTrace();
        }
    }
}
