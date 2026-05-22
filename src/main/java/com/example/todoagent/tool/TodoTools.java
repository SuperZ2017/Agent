package com.example.todoagent.tool;

import com.example.todoagent.model.TodoItem;
import com.example.todoagent.model.TodoPriority;
import com.example.todoagent.service.TodoService;
import com.example.todoagent.util.DateTimeParser;
import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class TodoTools {
    private final TodoService service;

    @Tool(name = "addTodo", description = "新增待办任务")
    public String addTodo(
            @ToolParam(name = "title", description = "任务标题", required = true) String title,
            @ToolParam(name = "dueDateTime", description = "截止时间，可以是自然语言或 ISO", required = false) String dueDateTime,
            @ToolParam(name = "priority", description = "优先级：LOW/MEDIUM/HIGH", required = false) String priority,
            @ToolParam(name = "description", description = "任务描述", required = false) String description) {
        boolean parseFailed = false;
        String parsed = dueDateTime;
        if (dueDateTime != null && !dueDateTime.isBlank()) {
            var op = DateTimeParser.parse(dueDateTime);
            if (op.isPresent()) {
                parsed = op.get();
            } else {
                parsed = null;
                parseFailed = true;
            }
        }
        TodoItem item = service.add(title, parsed, TodoPriority.from(priority), description);
        return "已添加任务：\nID: " + item.getId() + "\n标题: " + item.getTitle()
                + "\n截止时间: " + (item.getDueDateTime() == null ? "无" : item.getDueDateTime())
                + "\n优先级: " + item.getPriority()
                + (parseFailed ? "\n提示：未能识别截止时间，已按无截止时间保存" : "");
    }

    @Tool(name = "listTodos", description = "按状态/日期查询任务")
    public String listTodos(
            @ToolParam(name = "status", description = "TODO/DONE/ALL", required = false) String status,
            @ToolParam(name = "dateFilter", description = "TODAY/TOMORROW/ALL", required = false) String dateFilter) {
        List<TodoItem> items = service.list(status, dateFilter == null ? "ALL" : dateFilter);
        if (items.isEmpty()) return "没有找到符合条件的任务";
        StringBuilder sb = new StringBuilder("共 ").append(items.size()).append(" 个任务：\n");
        for (TodoItem t : items) {
            sb.append("- [").append(t.getStatus()).append("] ").append(t.getTitle())
                    .append(" (ID: ").append(t.getId()).append(", 截止: ")
                    .append(t.getDueDateTime() == null ? "无" : t.getDueDateTime()).append(")\n");
        }
        return sb.toString();
    }

    @Tool(name = "completeTodo", description = "完成任务")
    public String completeTodo(@ToolParam(name = "keywordOrId", description = "任务 ID 或标题关键词", required = true) String keywordOrId) {
        return handleMatch(keywordOrId, true);
    }

    @Tool(name = "deleteTodo", description = "删除任务")
    public String deleteTodo(@ToolParam(name = "keywordOrId", description = "任务 ID 或标题关键词", required = true) String keywordOrId) {
        return handleMatch(keywordOrId, false);
    }

    private String handleMatch(String keywordOrId, boolean complete) {
        List<TodoItem> matches = service.findByKeywordOrId(keywordOrId);
        if (matches.isEmpty()) return "未找到匹配的任务";
        if (matches.size() > 1) {
            StringBuilder sb = new StringBuilder("匹配到多个任务，请指定更精确的 ID：\n");
            for (TodoItem t : matches) {
                sb.append("- ").append(t.getTitle()).append(" (ID: ").append(t.getId()).append(")\n");
            }
            return sb.toString();
        }
        TodoItem item = matches.getFirst();
        if (complete) {
            service.complete(item);
            return "已标记完成：" + item.getTitle() + " (ID: " + item.getId() + ")";
        }
        service.delete(item);
        return "已删除任务：" + item.getTitle() + " (ID: " + item.getId() + ")";
    }
}
