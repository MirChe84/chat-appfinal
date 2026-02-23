package org.common;

import java.util.ArrayList;
import java.util.List;

public class ChatRoom {
    private String name;
    private List<User> users;
    private List<Message> messages;

    public ChatRoom(String name) {
        this.name = name;
        this.users = new ArrayList<>();
        this.messages = new ArrayList<>();
    }

    public String getName() { return name; }

    public List<User> getUsers() { return users; }

    public List<Message> getMessages() { return messages; }

    public void addUser(User user) {
        users.add(user);
    }

    public void removeUser(User user) {
        users.remove(user);
    }

    public void addMessage(Message message) {
        messages.add(message);
    }

    public List<Message> getLastMessages(int count) {
        int size = messages.size();
        if (size <= count) {
            return new ArrayList<>(messages);
        }
        return messages.subList(size - count, size);
    }

    @Override
    public String toString() {
        return "ChatRoom{" +
                "name='" + name + '\'' +
                ", users=" + users.size() +
                ", messages=" + messages.size() +
                '}';
    }
}
