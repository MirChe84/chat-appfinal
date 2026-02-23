package org.chat.server;

import org.common.ChatRoomService;
import org.common.Message;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class RpcHandler implements Runnable {
    private final Socket socket;
    private final ChatRoomService chatRoomService;

    public RpcHandler(Socket socket, ChatRoomService chatRoomService) {
        this.socket = socket;
        this.chatRoomService = chatRoomService;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());

            while (true) {
                // čitanje RPC zahteva
                String method = (String) in.readObject();
                Object payload = in.readObject();

                Object result = null;

                switch (method) {
                    case "createRoom":
                        chatRoomService.createRoom((String) payload);
                        result = "Room created";
                        break;
                    case "listRooms":
                        result = chatRoomService.listRooms();
                        break;
                    case "joinRoom":
                        String[] parts = ((String) payload).split(";");
                        result = chatRoomService.joinRoom(parts[0], parts[1]);
                        break;
                    case "getHistory":
                        String[] args = ((String) payload).split(";");
                        String roomName = args[0];
                        int offset = Integer.parseInt(args[1]);
                        int limit = Integer.parseInt(args[2]);
                        result = chatRoomService.getHistory(roomName, offset, limit);
                        break;
                }

                // vraćanje rezultata klijentu
                out.writeObject(result);
                out.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
