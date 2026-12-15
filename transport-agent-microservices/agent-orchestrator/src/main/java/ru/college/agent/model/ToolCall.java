package ru.college.agent.model;

import java.util.Map;

public record ToolCall(
        String toolName,
        Map<String, String> arguments
) {}
