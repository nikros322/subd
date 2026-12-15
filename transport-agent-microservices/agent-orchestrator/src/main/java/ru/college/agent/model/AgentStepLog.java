package ru.college.agent.model;

public record AgentStepLog(
        int step,
        String action,
        String detail,
        String status
) {}
