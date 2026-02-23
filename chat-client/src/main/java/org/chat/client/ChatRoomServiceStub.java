package org.chat.client;

import org.common.ChatRoomService;
import org.common.Message;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ChatRoomServiceStub implements ChatRoomService {
    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    public ChatRoomServiceStub(Socket socket) throws Exception {
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void createRoom(String roomName) {
        sendRequest("createRoom", roomName);
    }

    @Override
    public List<String> listRooms() {
        return (List<String>) sendRequest("listRooms", null);
    }

    @Override
    public List<Message> joinRoom(String roomName, String username) {
        return (List<Message>) sendRequest("joinRoom", roomName + ";" + username);
    }

    @Override
    public List<Message> getHistory(String roomName, int offset, int limit) {
        return (List<Message>) sendRequest("getHistory", roomName + ";" + offset + ";" + limit);
    }

    private Object sendRequest(String method, Object payload) {
        try {
            out.writeObject(method);
            out.writeObject(payload);
            out.flush();
            return in.readObject(); // server vraća rezultat
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
