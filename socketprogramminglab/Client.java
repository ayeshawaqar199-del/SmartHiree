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
        try (Socket socket = new Socket(System.getenv().getOrDefault("SMARTHIRE_SOCKET_HOST", "127.0.0.1"), port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
             Scanner scanner = new Scanner(System.in)) {
            System.out.println("1) Find jobs  2) Apply for a job  3) Upload CV  4) Match score");
            while (true) {
                System.out.print("Enter FAQ number (1-4), or 0 to exit: ");
                if (!scanner.hasNextLine()) break;
                String number = scanner.nextLine().trim();
                writer.write(number);
                writer.newLine();
                writer.flush();
                String answer = reader.readLine();
                if (answer == null) break;
                System.out.println("Server: " + answer);
                if (number.equals("0")) break;
            }
        } catch (IOException error) {
            System.err.println("Could not connect to the Java FAQ server on port " + port + ". Start run-server.bat first.");
        }
    }
}
