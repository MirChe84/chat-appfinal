package org.common;

import java.util.HashSet;
import java.util.Set;

public class User {
    private String username;
    private Set<String> joinedRooms;

    public User(String username) {
        this.username = username;
        this.joinedRooms = new HashSet<>();
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getJoinedRooms() {
        return joinedRooms;
    }

    public void joinRoom(String roomName) {
        joinedRooms.add(roomName);
    }

    public void leaveRoom(String roomName) {
        joinedRooms.remove(roomName);
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", joinedRooms=" + joinedRooms +
                '}';
    }
}
