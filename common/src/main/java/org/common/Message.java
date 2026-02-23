package org.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Message {
    private UUID id;              // jedinstveni identifikator poruke
    private String author;        // korisnik koji je poslao poruku
    private String text;          // sadržaj poruke
    private LocalDateTime timestamp; // vreme slanja
    private boolean edited;       // da li je poruka izmenjena
    private UUID replyTo;         // id poruke na koju se odgovara (ako postoji)

    public Message(String author, String text) {
        this.id = UUID.randomUUID();
        this.author = author;
        this.text = text;
        this.timestamp = LocalDateTime.now();
        this.edited = false;
        this.replyTo = null;
    }

    // Konstruktor za reply
    public Message(String author, String text, UUID replyTo) {
        this(author, text);
        this.replyTo = replyTo;
    }

    // Getteri i setteri
    public UUID getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean isEdited() {
        return edited;
    }

    public UUID getReplyTo() {
        return replyTo;
    }

    public void setText(String newText) {
        this.text = newText;
        this.edited = true;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();

        sb.append("[").append(id).append("] "); // prikaz ID poruke
        sb.append(author).append(": ").append(text);

        if (replyTo != null) {
            sb.append(" (reply to: ").append(replyTo).append(")");
        }
        if (edited) {
            sb.append(" [Edited]");
        }

        sb.append(" @").append(timestamp.format(formatter));
        return sb.toString();
    }
}
