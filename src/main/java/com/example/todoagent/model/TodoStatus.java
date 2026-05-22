package com.example.todoagent.model;

public enum TodoStatus {
    TODO, DONE;

    public static TodoStatus from(String input) {
        if (input == null || input.isBlank()) return TODO;
        String v = input.trim().toUpperCase();
        if ("ALL".equals(v)) return null;
        return "DONE".equals(v) ? DONE : TODO;
    }
}
