package com.noteapp;

public class Note {
    public int id;
    public String title;
    public String content;
    public String highlightRanges; // JSON: [[start,end,color], ...]
    public int cardColor;          // ARGB background color for the card
    public long createdAt;
    public long updatedAt;

    public Note() {}

    public Note(int id, String title, String content, String highlightRanges, int cardColor, long createdAt, long updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.highlightRanges = highlightRanges;
        this.cardColor = cardColor;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
