package ru.college.agent.model;

public record AgentRequest(
        String userId,
        UserRole role,
        String message
) {}
