package com.example.todoagent.storage;

import com.example.todoagent.model.TodoItem;
import java.util.List;

public interface TodoRepository {
    List<TodoItem> findAll();
    void saveAll(List<TodoItem> items);
}
