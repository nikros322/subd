package ru.college.agent.model;

import java.util.List;

public record AgentResponse(
        String answer,
        String stopReason,
        List<AgentStepLog> trace
) {}
