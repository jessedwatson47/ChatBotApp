package com.example.llmchatbot;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class Message {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "username")
    public String username;
    @ColumnInfo(name = "message")
    public String message;
    @ColumnInfo(name = "sender")
    public String sender;
    @ColumnInfo(name = "dateTime")
    public long dateTime;

    public Message(String username, String message, String sender, long dateTime)
    {
        this.username = username;
        this.message = message;
        this.sender = sender;
        this.dateTime = dateTime;
    }
}
