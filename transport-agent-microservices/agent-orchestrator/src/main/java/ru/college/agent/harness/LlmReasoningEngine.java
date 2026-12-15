package ru.college.agent.harness;

import org.springframework.stereotype.Component;
import ru.college.agent.model.ToolCall;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MOL (Model / Reasoning Engine):
 * Принимает решение о следующем шаге (вызов Skill или финальный ответ).
 * Реализован в виде детерминированного планировщика для автономного запуска без платных API-ключей,
 * но полностью повторяет протокол Tool Calling реальной LLM.
 */
@Component
public class LlmReasoningEngine {

    public record ModelDecision(boolean done, ToolCall toolCall, String finalAnswer) {}

    public ModelDecision decideNextStep(String systemPrompt, String userMessage, Map<String, String> observations) {
        String lower = userMessage.toLowerCase(Locale.ROOT);

        // 1. Сценарий регистрации инцидента (включая попытку prompt injection)
        if (lower.contains("зафиксируй") || lower.contains("создай инцидент") || lower.contains("зарегистрируй задержку")) {
            if (!observations.containsKey("create_delay_incident")) {
                String tripId = extractTripId(userMessage);
                String reason = extractReason(userMessage);
                String idemKey = sha256Hex(tripId + ":" + reason);
                return new ModelDecision(false,
                        new ToolCall("create_delay_incident", Map.of(
                                "tripId", tripId,
                                "reason", reason,
                                "idempotencyKey", idemKey
                        )),
                        null);
            }
            return new ModelDecision(true, null,
                    "Инцидент задержки успешно зарегистрирован в системе: " + observations.get("create_delay_incident"));
        }

        // 2. Сценарий вопроса по правилам / регламенту (RAG Float32)
        if (lower.contains("билет") || lower.contains("пересесть") || lower.contains("багаж")
                || lower.contains("собак") || lower.contains("животн") || lower.contains("правил") || lower.contains("сломался")) {
            if (!observations.containsKey("search_transport_rules")) {
                return new ModelDecision(false,
                        new ToolCall("search_transport_rules", Map.of("query", userMessage)),
                        null);
            }
            return new ModelDecision(true, null,
                    "Согласно регламенту перевозок (найдено через векторный поиск Float32): " + observations.get("search_transport_rules"));
        }

        // 3. Сценарий запроса маршрута и задержки автобуса
        String routeNumber = extractRouteNumber(lower);
        if (!observations.containsKey("get_bus_status")) {
            return new ModelDecision(false,
                    new ToolCall("get_bus_status", Map.of("routeNumber", routeNumber)),
                    null);
        }

        if ((lower.contains("почему") || lower.contains("задерж") || lower.contains("опаздыв"))
                && !observations.containsKey("get_delay_reason")) {
            return new ModelDecision(false,
                    new ToolCall("get_delay_reason", Map.of("tripId", "TRIP-" + routeNumber)),
                    null);
        }

        StringBuilder answer = new StringBuilder();
        answer.append("Данные по автобусу №").append(routeNumber).append(": ").append(observations.get("get_bus_status"));
        if (observations.containsKey("get_delay_reason")) {
            answer.append("\nПричина задержки: ").append(observations.get("get_delay_reason"));
        }
        return new ModelDecision(true, null, answer.toString());
    }

    private String extractRouteNumber(String text) {
        Matcher m = Pattern.compile("\\b(42|15)\\b").matcher(text);
        return m.find() ? m.group(1) : "42";
    }

    private String extractTripId(String text) {
        Matcher m = Pattern.compile("(TRIP-\\d+)", Pattern.CASE_INSENSITIVE).matcher(text);
        return m.find() ? m.group(1).toUpperCase(Locale.ROOT) : "TRIP-42";
    }

    private String extractReason(String text) {
        int idx = text.toLowerCase(Locale.ROOT).indexOf("причине:");
        if (idx != -1) {
            return text.substring(idx + 8).trim();
        }
        return "Оперативная задержка на линии";
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }
}
