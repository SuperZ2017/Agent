package com.example.todoagent;

import com.example.todoagent.model.TodoPriority;
import com.example.todoagent.service.TodoService;
import com.example.todoagent.storage.JsonTodoRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TodoServiceTest {
    @Test
    void addAndCompleteAndDelete() throws Exception {
        Path tmp = Files.createTempFile("todo-test", ".json");
        Files.writeString(tmp, "[]");
        TodoService service = new TodoService(new JsonTodoRepository(tmp));

        var item = service.add("和产品开会", "2026-05-23T15:00:00", TodoPriority.HIGH, "讨论需求");
        assertEquals("TODO", item.getStatus().name());
        assertEquals(1, service.list("TODO", "ALL").size());

        var matches = service.findByKeywordOrId("产品开会");
        assertEquals(1, matches.size());
        service.complete(matches.getFirst());
        assertEquals(1, service.list("DONE", "ALL").size());

        service.delete(matches.getFirst());
        assertTrue(service.list("ALL", "ALL").isEmpty());
    }
}
