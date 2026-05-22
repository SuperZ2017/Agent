package com.example.todoagent.storage;

import com.example.todoagent.model.TodoItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonTodoRepository implements TodoRepository {
    private final Path filePath;
    private final ObjectMapper mapper;

    public JsonTodoRepository(Path filePath) {
        this.filePath = filePath;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        ensureFile();
    }

    private void ensureFile() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            if (!Files.exists(filePath)) {
                Files.writeString(filePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("初始化存储文件失败: " + filePath, e);
        }
    }

    @Override
    public List<TodoItem> findAll() {
        try {
            String json = Files.readString(filePath);
            if (json == null || json.isBlank()) {
                return new ArrayList<>();
            }
            return mapper.readValue(json, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException("读取待办失败", e);
        }
    }

    @Override
    public void saveAll(List<TodoItem> items) {
        try {
            mapper.writeValue(filePath.toFile(), items);
        } catch (IOException e) {
            throw new RuntimeException("保存待办失败", e);
        }
    }
}
