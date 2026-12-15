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
            System.out.println("Server started on port " + port + "...");

            while (true) {
                try (Socket socket = serverSocket.accept();
                     BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                     BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

                    System.out.println("\nClient connected: " + socket.getInetAddress());
                    boolean running = true;

                    while (running) {
                        String request = br.readLine();
                        if (request == null) {
                            break;
                        }

                        System.out.println("Raw request from client: " + request);
                        int choice;
                        try {
                            choice = Integer.parseInt(request.trim());
                            System.out.println("Parsed FAQ number: " + choice);
                        } catch (NumberFormatException error) {
                            String bad = "Invalid FAQ number. Enter a number from 1 to 4.";
                            System.out.println("Error: " + bad);
                            bw.write(bad);
                            bw.newLine();
                            bw.flush();
                            continue;
                        }

                        String response;
                        switch (choice) {
                            case 0:
                                response = "Goodbye! Connection closing.";
                                running = false;
                                break;
                            case 1:
                                response = "To find jobs, open Browse jobs and search by title, skill, location, employment type, or salary.";
                                break;
                            case 2:
                                response = "To apply, open a job listing, select Apply, complete the application form, and submit it. Sign in as a candidate first.";
                                break;
                            case 3:
                                response = "Upload a PDF or DOCX CV in your candidate profile or while applying. SmartHire can extract skills and experience for you to review.";
                                break;
                            case 4:
                                response = "The match score compares your skills, experience, education, and CV details with a job. It is guidance to help you review fit, not an automated hiring decision.";
                                break;
                            default:
                                response = "Invalid FAQ number. Choose 1-4.";
                        }

                        System.out.println("Response sent to client: " + response);
                        bw.write(response);
                        bw.newLine();
                        bw.flush();
                    }

                    System.out.println("Session ended for this client.");
                } catch (IOException error) {
                    System.err.println("Client session failed: " + error.getMessage());
                }
            }
        }
    }
}
