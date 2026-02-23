package org.chat.server;

import org.common.ChatRoomService;
import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private Set<ClientHandler> clients = new HashSet<>();
    private Map<String, ClientHandler> userMap = new HashMap<>(); // username -> handler
    private Map<String, String> messages = new HashMap<>(); // msgId -> text (za edit/reply)

    // instanca ChatRoomServiceImpl za RPC
    private ChatRoomService chatRoomService = new ChatRoomServiceImpl();

    public void start() {
        try {
            // Socket za obične chat klijente
            ServerSocket chatSocket = new ServerSocket(12345);
            System.out.println("Chat server started on port 12345");

            // Socket za RPC klijente
            ServerSocket rpcSocket = new ServerSocket(12346);
            System.out.println("RPC server started on port 12346");

            // Thread za RPC klijente
            new Thread(() -> {
                while (true) {
                    try {
                        Socket socket = rpcSocket.accept();
                        System.out.println("RPC client connected: " + socket.getInetAddress());
                        new Thread(new RpcHandler(socket, chatRoomService)).start();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();

            // Glavna petlja za chat klijente
            while (true) {
                Socket socket = chatSocket.accept();
                System.out.println("Chat client connected: " + socket.getInetAddress());
                ClientHandler clientHandler = new ClientHandler(socket, this);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Registracija korisnika
    public synchronized void registerClient(String username, ClientHandler handler) {
        userMap.put(username, handler);
        System.out.println("User registered: " + username);
    }

    // Broadcast poruka svim klijentima
    public synchronized void broadcast(String message, ClientHandler sender) {
        String msgId = UUID.randomUUID().toString();
        messages.put(msgId, message);

        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage("[" + msgId + "] " + message);
            }
        }
    }

    // Privatna poruka
    public synchronized void sendPrivateMessage(String fromUser, String toUser, String text) {
        ClientHandler target = userMap.get(toUser);
        if (target != null) {
            String msgId = UUID.randomUUID().toString();
            messages.put(msgId, text);
            target.sendMessage("[PM from " + fromUser + "][" + msgId + "] " + text);
        }
    }

    // Multicast poruka
    public synchronized void sendMulticastMessage(String fromUser, List<String> targets, String text) {
        String msgId = UUID.randomUUID().toString();
        messages.put(msgId, text);
        for (String user : targets) {
            ClientHandler target = userMap.get(user);
            if (target != null) {
                target.sendMessage("[MC from " + fromUser + "][" + msgId + "] " + text);
            }
        }
    }

    // Reply poruka
    public synchronized void sendReplyMessage(String fromUser, String replyToId, String text) {
        String original = messages.get(replyToId);
        String msgId = UUID.randomUUID().toString();
        messages.put(msgId, text);

        String replyText = "[Reply from " + fromUser + "][" + msgId + "] " + text +
                           " (to: " + replyToId + " -> " + original + ")";
        for (ClientHandler client : clients) {
            client.sendMessage(replyText);
        }
    }

    // Edit poruka
    public synchronized void editMessage(String fromUser, String msgId, String newText) {
        if (messages.containsKey(msgId)) {
            messages.put(msgId, newText);
            String editText = "[Edited by " + fromUser + "][" + msgId + "] " + newText;
            for (ClientHandler client : clients) {
                client.sendMessage(editText);
            }
        }
    }

    // Uklanjanje klijenta kad se diskonektuje
    public synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
        if (client.getUsername() != null) {
            userMap.remove(client.getUsername());
        }
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.start();
    }
}
