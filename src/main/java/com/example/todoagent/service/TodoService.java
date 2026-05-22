package com.example.todoagent.service;

import com.example.todoagent.model.TodoItem;
import com.example.todoagent.model.TodoPriority;
import com.example.todoagent.model.TodoStatus;
import com.example.todoagent.storage.TodoRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TodoService {
    private final TodoRepository repository;

    public TodoItem add(String title, String dueDateTime, TodoPriority priority, String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        List<TodoItem> items = new ArrayList<>(repository.findAll());
        String now = LocalDateTime.now().toString();
        TodoItem item = TodoItem.builder()
                .id(UUID.randomUUID().toString())
                .title(title.trim())
                .description(description == null ? "" : description.trim())
                .dueDateTime((dueDateTime == null || dueDateTime.isBlank()) ? null : dueDateTime)
                .priority(priority == null ? TodoPriority.MEDIUM : priority)
                .status(TodoStatus.TODO)
                .createdAt(now)
                .updatedAt(now)
                .build();
        items.add(item);
        repository.saveAll(items);
        return item;
    }

    public List<TodoItem> list(String status, String dateFilter) {
        TodoStatus filterStatus = TodoStatus.from(status);
        LocalDate today = LocalDate.now();
        return repository.findAll().stream()
                .filter(t -> filterStatus == null || t.getStatus() == filterStatus)
                .filter(t -> filterByDate(t.getDueDateTime(), dateFilter, today))
                .sorted(Comparator.comparing(TodoItem::getDueDateTime, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    private boolean filterByDate(String dueDateTime, String dateFilter, LocalDate today) {
        if (dateFilter == null || dateFilter.isBlank() || "ALL".equalsIgnoreCase(dateFilter)) return true;
        if (dueDateTime == null || dueDateTime.isBlank()) return false;
        LocalDate dueDate = LocalDateTime.parse(dueDateTime).toLocalDate();
        if ("TODAY".equalsIgnoreCase(dateFilter)) return dueDate.equals(today);
        if ("TOMORROW".equalsIgnoreCase(dateFilter)) return dueDate.equals(today.plusDays(1));
        return true;
    }

    public List<TodoItem> findByKeywordOrId(String keywordOrId) {
        List<TodoItem> all = repository.findAll();
        if (keywordOrId == null || keywordOrId.isBlank()) return List.of();
        String k = keywordOrId.trim();
        List<TodoItem> exact = all.stream().filter(t -> t.getId().equals(k)).toList();
        if (!exact.isEmpty()) return exact;
        return all.stream().filter(t -> t.getTitle() != null && t.getTitle().contains(k)).toList();
    }

    public void complete(TodoItem item) {
        List<TodoItem> all = repository.findAll();
        for (TodoItem t : all) {
            if (t.getId().equals(item.getId())) {
                t.setStatus(TodoStatus.DONE);
                t.setUpdatedAt(LocalDateTime.now().toString());
            }
        }
        repository.saveAll(all);
    }

    public void delete(TodoItem item) {
        List<TodoItem> all = new ArrayList<>(repository.findAll());
        all.removeIf(t -> t.getId().equals(item.getId()));
        repository.saveAll(all);
    }
}
