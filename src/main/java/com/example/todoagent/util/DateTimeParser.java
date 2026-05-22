package com.example.todoagent.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DateTimeParser {
    private static final Pattern CN_TIME = Pattern.compile("(上午|下午|晚上|中午)?\\s*(\\d{1,2})\\s*点");

    public static Optional<String> parse(String raw) {
        if (raw == null || raw.isBlank()) return Optional.empty();
        String s = raw.trim();

        for (DateTimeFormatter fmt : new DateTimeFormatter[]{DateTimeFormatter.ISO_LOCAL_DATE_TIME, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")}) {
            try { return Optional.of(LocalDateTime.parse(s, fmt).toString()); } catch (DateTimeParseException ignored) {}
        }

        LocalDate date = LocalDate.now();
        if (s.contains("明天")) date = date.plusDays(1);
        else if (s.contains("后天")) date = date.plusDays(2);
        else if (s.contains("今天")) date = date;
        Matcher m = CN_TIME.matcher(s);
        if (m.find()) {
            String period = m.group(1);
            int hour = Integer.parseInt(m.group(2));
            if (("下午".equals(period) || "晚上".equals(period)) && hour < 12) hour += 12;
            if ("中午".equals(period) && hour < 11) hour += 12;
            return Optional.of(LocalDateTime.of(date, LocalTime.of(hour, 0)).toString());
        }

        if (s.contains("今天") || s.contains("明天") || s.contains("后天")) {
            return Optional.of(LocalDateTime.of(date, LocalTime.of(9, 0)).toString());
        }
        return Optional.empty();
    }
}
