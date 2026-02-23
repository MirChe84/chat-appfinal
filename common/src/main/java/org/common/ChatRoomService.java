package org.common;

import java.util.List;

public interface ChatRoomService {
    void createRoom(String roomName);
    List<String> listRooms();
    List<Message> joinRoom(String roomName, String username);
    List<Message> getHistory(String roomName, int offset, int limit);
}
