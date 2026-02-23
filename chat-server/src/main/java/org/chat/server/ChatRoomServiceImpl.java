package org.chat.server;

import org.common.ChatRoomService;
import org.common.Message;

import java.util.*;

public class ChatRoomServiceImpl implements ChatRoomService {
    // mapa: ime sobe -> lista poruka
    private final Map<String, List<Message>> rooms = new HashMap<>();

    @Override
    public void createRoom(String roomName) {
        rooms.putIfAbsent(roomName, new ArrayList<>());
    }

    @Override
    public List<String> listRooms() {
        return new ArrayList<>(rooms.keySet());
    }

    @Override
    public List<Message> joinRoom(String roomName, String username) {
        // ako soba ne postoji, kreiraj je
        rooms.putIfAbsent(roomName, new ArrayList<>());
        List<Message> history = rooms.get(roomName);

        if (history == null || history.isEmpty()) {
            return new ArrayList<>();
        }

        // poslednjih 10 poruka
        int start = Math.max(history.size() - 10, 0);
        // vraćamo novu ArrayList da izbegnemo NotSerializableException
        return new ArrayList<>(history.subList(start, history.size()));
    }

    @Override
    public List<Message> getHistory(String roomName, int offset, int limit) {
        List<Message> history = rooms.getOrDefault(roomName, new ArrayList<>());

        if (history.isEmpty()) {
            return new ArrayList<>();
        }

        // paginacija: offset = koliko poruka preskačemo od kraja
        int end = Math.max(history.size() - offset, 0);
        int start = Math.max(end - limit, 0);

        // vraćamo novu ArrayList da izbegnemo NotSerializableException
        return new ArrayList<>(history.subList(start, end));
    }

    // helper metoda za dodavanje poruke u sobu
    public void addMessage(String roomName, Message msg) {
        rooms.putIfAbsent(roomName, new ArrayList<>());
        rooms.get(roomName).add(msg);
    }
}
