package ru.college.agent.controller;

import org.springframework.web.bind.annotation.*;
import ru.college.agent.harness.AgentHarnessOrchestrator;
import ru.college.agent.model.AgentRequest;
import ru.college.agent.model.AgentResponse;
import ru.college.agent.model.UserRole;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentHarnessOrchestrator orchestrator;

    public AgentController(AgentHarnessOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/ask")
    public AgentResponse ask(@RequestBody AgentRequest request) {
        UserRole role = request.role() != null ? request.role() : UserRole.PASSENGER;
        return orchestrator.run(new AgentRequest(request.userId(), role, request.message()));
    }
}
