package org.chat.server;

import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ChatServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String username; // identifikacija klijenta

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // prvi unos od klijenta neka bude username
            out.println("Enter your username:");
            username = in.readLine();
            server.registerClient(username, this);

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Received from " + username + ": " + message);

                // parsiranje komandi
                if (message.startsWith("/pm")) {
                    // privatna poruka: /pm korisnik tekst
                    String[] parts = message.split(" ", 3);
                    if (parts.length >= 3) {
                        String targetUser = parts[1];
                        String text = parts[2];
                        server.sendPrivateMessage(username, targetUser, text);
                    }
                } else if (message.startsWith("/mc")) {
                    // multicast: /mc user1,user2,... tekst
                    String[] parts = message.split(" ", 3);
                    if (parts.length >= 3) {
                        String[] targets = parts[1].split(",");
                        String text = parts[2];
                        server.sendMulticastMessage(username, Arrays.asList(targets), text);
                    }
                } else if (message.startsWith("/reply")) {
                    // reply: /reply msgId tekst
                    String[] parts = message.split(" ", 3);
                    if (parts.length >= 3) {
                        String msgId = parts[1];
                        String text = parts[2];
                        server.sendReplyMessage(username, msgId, text);
                    }
                } else if (message.startsWith("/edit")) {
                    // edit: /edit msgId newText
                    String[] parts = message.split(" ", 3);
                    if (parts.length >= 3) {
                        String msgId = parts[1];
                        String newText = parts[2];
                        server.editMessage(username, msgId, newText);
                    }
                } else {
                    // default broadcast
                    server.broadcast(username + ": " + message, this);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    public String getUsername() {
        return username;
    }
}
