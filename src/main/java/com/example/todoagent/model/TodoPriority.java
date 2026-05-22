package com.example.todoagent.model;

public enum TodoPriority {
    LOW, MEDIUM, HIGH;

    public static TodoPriority from(String input) {
        if (input == null || input.isBlank()) return MEDIUM;
        String v = input.trim().toUpperCase();
        if (v.contains("高") || "HIGH".equals(v)) return HIGH;
        if (v.contains("低") || "LOW".equals(v)) return LOW;
        return MEDIUM;
    }
}
