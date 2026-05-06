package com.example.llmchatbot;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages WHERE username = :username ORDER BY dateTime ASC")
    List<Message> getAllByUsername(String username);

    @Insert
    void insert(Message message);

    @Delete
    void delete(Message message);

    @Update
    void update(Message message);
}
