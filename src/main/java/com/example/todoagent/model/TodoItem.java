package com.example.todoagent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoItem {
    private String id;
    private String title;
    private String description;
    private String dueDateTime;
    private TodoPriority priority;
    private TodoStatus status;
    private String createdAt;
    private String updatedAt;
}
