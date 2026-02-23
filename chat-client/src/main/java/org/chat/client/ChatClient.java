package org.chat.client;

import org.common.ChatRoomService;
import org.common.Message;

import java.io.*;
import java.net.*;
import java.util.List;

public class ChatClient {
    private String hostname;
    private int chatPort = 12345;   // port za običan chat
    private int rpcPort = 12346;    // port za RPC stub
    private Socket chatSocket;
    private BufferedReader in;
    private PrintWriter out;

    // RPC stub
    private ChatRoomService chatRoomService;
    private String username = "Miroslav"; // ili traži od korisnika da unese

    public ChatClient(String hostname) {
        this.hostname = hostname;
    }

    public void start() {
        try {
            // konekcija za običan chat
            chatSocket = new Socket(hostname, chatPort);
            System.out.println("Connected to chat server (port " + chatPort + ")");

            in = new BufferedReader(new InputStreamReader(chatSocket.getInputStream()));
            out = new PrintWriter(chatSocket.getOutputStream(), true);

            // konekcija za RPC stub
            Socket rpcSocket = new Socket(hostname, rpcPort);
            chatRoomService = new ChatRoomServiceStub(rpcSocket);
            System.out.println("Connected to RPC server (port " + rpcPort + ")");

            // Thread za čitanje poruka sa servera (chat deo)
            new Thread(new ReadHandler(in)).start();

            // Glavna petlja za unos poruka sa konzole
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
            String input;
            while ((input = console.readLine()) != null) {
                handleUserInput(input);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Parsiranje komandi
    private void handleUserInput(String input) {
        try {
            if (input.startsWith("/pm") || input.startsWith("/mc") ||
                input.startsWith("/reply") || input.startsWith("/edit")) {
                out.println(input); // ide preko običnog chat socketa
            } else if (input.startsWith("/create")) {
                String roomName = input.split(" ")[1];
                chatRoomService.createRoom(roomName);
                System.out.println("Soba kreirana: " + roomName);
            } else if (input.equals("/rooms")) {
                List<String> rooms = chatRoomService.listRooms();
                System.out.println("Postojeće sobe: " + rooms);
            } else if (input.startsWith("/join")) {
                String roomName = input.split(" ")[1];
                List<Message> history = chatRoomService.joinRoom(roomName, username);
                System.out.println("Priključio si se sobi: " + roomName);
                if (history != null && !history.isEmpty()) {
                    System.out.println("Poslednjih " + history.size() + " poruka u sobi:");
                    history.forEach(msg -> System.out.println(msg.toString()));
                } else {
                    System.out.println("Nema istorije za sobu: " + roomName);
                }
            } else if (input.startsWith("/history")) {
                String roomName = input.split(" ")[1];
                List<Message> history = chatRoomService.getHistory(roomName, 0, 10);
                System.out.println("Istorija sobe " + roomName + ":");
                if (history != null && !history.isEmpty()) {
                    history.forEach(msg -> System.out.println(msg.toString()));
                } else {
                    System.out.println("Nema poruka u istoriji sobe: " + roomName);
                }
            } else {
                out.println(input); // default broadcast
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Handler za čitanje poruka sa servera
    private static class ReadHandler implements Runnable {
        private BufferedReader in;

        public ReadHandler(BufferedReader in) {
            this.in = in;
        }

        @Override
        public void run() {
            try {
                String response;
                while ((response = in.readLine()) != null) {
                    System.out.println(response);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        ChatClient client = new ChatClient("localhost");
        client.start();
    }
}
