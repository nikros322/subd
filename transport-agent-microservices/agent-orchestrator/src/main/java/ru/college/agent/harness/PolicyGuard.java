package ru.college.agent.harness;

import org.springframework.stereotype.Component;
import ru.college.agent.model.ToolCall;
import ru.college.agent.model.UserRole;

import java.util.Set;

/**
 * Проверка политик безопасности и прав доступа (Policy Gate) перед выполнением каждого ToolCall.
 */
@Component
public class PolicyGuard {

    private static final Set<String> ALLOWED_TOOLS = Set.of(
            "get_bus_status",
            "get_delay_reason",
            "search_transport_rules",
            "create_delay_incident"
    );

    public void validate(ToolCall call, UserRole role) {
        if (!ALLOWED_TOOLS.contains(call.toolName())) {
            throw new SecurityException("Неизвестный или запрещённый инструмент: " + call.toolName());
        }

        // Разграничение прав: изменять состояние задержек может только диспетчер
        if ("create_delay_incident".equals(call.toolName()) && role != UserRole.DISPATCHER) {
            throw new SecurityException("Отказ политики доступа: роль " + role + " не имеет прав на регистрацию инцидентов.");
        }
    }
}
