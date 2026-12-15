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
    private static final String[] ANSWERS = {
        "",
        "To find jobs, open Browse jobs and search by title, skill, location, employment type, or salary.",
        "To apply, open a job listing, select Apply, complete the application form, and submit it. Sign in as a candidate first.",
        "Upload a PDF or DOCX CV in your candidate profile or while applying. SmartHire can extract skills and experience for you to review.",
        "The match score compares your skills, experience, education, and CV details with a job. It is guidance to help you review fit, not an automated hiring decision."
    };

    private Server() { }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("SMARTHIRE_SOCKET_PORT", String.valueOf(DEFAULT_PORT)));
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SmartHire FAQ socket server listening on port " + port + "...");
            while (true) {
                try (Socket socket = serverSocket.accept()) {
                    serveClient(socket);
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
                System.out.println("FAQ number received: " + request);
                String answer;
                try {
                    int number = Integer.parseInt(request.trim());
                    answer = number >= 1 && number < ANSWERS.length ? ANSWERS[number] : "Invalid FAQ number. Choose 1-4.";
                } catch (NumberFormatException error) {
                    answer = "Invalid FAQ number. Choose 1-4.";
                }
                writer.write(answer);
                writer.newLine();
                writer.flush();
                System.out.println("Answer sent: " + answer);
            }
        }
    }
}
