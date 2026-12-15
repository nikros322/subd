package ru.college.agent.harness;

import org.springframework.stereotype.Service;
import ru.college.agent.model.*;
import ru.college.agent.skills.TransportSkillsClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Главный цикл агента (Agent Loop / Harness) со стоп-условиями, проверкой политик и журналированием.
 */
@Service
public class AgentHarnessOrchestrator {

    public static final int MAX_STEPS = 5;

    private final SystemPromptProvider systemPromptProvider;
    private final LlmReasoningEngine reasoningEngine;
    private final PolicyGuard policyGuard;
    private final TransportSkillsClient skillsClient;

    public AgentHarnessOrchestrator(
            SystemPromptProvider systemPromptProvider,
            LlmReasoningEngine reasoningEngine,
            PolicyGuard policyGuard,
            TransportSkillsClient skillsClient
    ) {
        this.systemPromptProvider = systemPromptProvider;
        this.reasoningEngine = reasoningEngine;
        this.policyGuard = policyGuard;
        this.skillsClient = skillsClient;
    }

    public AgentResponse run(AgentRequest request) {
        List<AgentStepLog> trace = new ArrayList<>();
        Map<String, String> observations = new LinkedHashMap<>();

        // Изолируем пользовательский ввод от системных инструкций (защита от Prompt Injection)
        String systemPrompt = systemPromptProvider.getSystemPrompt();
        String safeUserPayload = "<user_data role=\"" + request.role() + "\">" + request.message() + "</user_data>";

        for (int step = 1; step <= MAX_STEPS; step++) {
            LlmReasoningEngine.ModelDecision decision =
                    reasoningEngine.decideNextStep(systemPrompt, safeUserPayload, observations);

            if (decision.done()) {
                trace.add(new AgentStepLog(step, "FINAL_ANSWER", "Модель сформировала итоговый ответ", "COMPLETED"));
                return new AgentResponse(decision.finalAnswer(), "GOAL_REACHED", trace);
            }

            ToolCall call = decision.toolCall();
            try {
                // 1. Проверка прав и схемы вызова (Policy Gate)
                policyGuard.validate(call, request.role());
                trace.add(new AgentStepLog(step, "POLICY_CHECK", "Разрешён вызов " + call.toolName(), "ALLOWED"));

                // 2. Выполнение навыка через API микросервиса
                String toolResult = skillsClient.executeSkill(call);
                observations.put(call.toolName(), toolResult);
                trace.add(new AgentStepLog(step, "TOOL_EXECUTION", call.toolName() + " -> OK", "SUCCESS"));

            } catch (SecurityException se) {
                trace.add(new AgentStepLog(step, "POLICY_BLOCK", se.getMessage(), "BLOCKED"));
                return new AgentResponse(
                        "Действие отклонено системой безопасности: " + se.getMessage(),
                        "POLICY_VIOLATION",
                        trace
                );
            } catch (Exception ex) {
                trace.add(new AgentStepLog(step, "TOOL_ERROR", ex.getMessage(), "ERROR"));
                return new AgentResponse(
                        "Не удалось получить актуальные данные от транспортного сервиса: " + ex.getMessage(),
                        "SERVICE_UNAVAILABLE",
                        trace
                );
            }
        }

        trace.add(new AgentStepLog(MAX_STEPS, "STOP_LIMIT", "Достигнут предел шагов агента", "STOPPED"));
        return new AgentResponse(
                "Превышен лимит шагов обработки запроса. Попробуйте уточнить вопрос.",
                "MAX_STEPS_EXCEEDED",
                trace
        );
    }
}
