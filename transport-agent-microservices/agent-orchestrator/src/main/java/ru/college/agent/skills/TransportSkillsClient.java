package ru.college.agent.skills;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.college.agent.model.ToolCall;

import java.util.Map;

/**
 * SKILLS: Типизированные контракты для обращения к микросервисам системы.
 */
@Component
public class TransportSkillsClient {

    private final RestTemplate restTemplate;
    private final String routesUrl;
    private final String delaysUrl;
    private final String ragUrl;

    public TransportSkillsClient(
            @Value("${services.routes-url}") String routesUrl,
            @Value("${services.delays-url}") String delaysUrl,
            @Value("${services.rag-url}") String ragUrl
    ) {
        this.restTemplate = new RestTemplate();
        this.routesUrl = routesUrl;
        this.delaysUrl = delaysUrl;
        this.ragUrl = ragUrl;
    }

    public String executeSkill(ToolCall call) {
        return switch (call.toolName()) {
            case "get_bus_status" -> {
                String route = call.arguments().getOrDefault("routeNumber", "42");
                yield restTemplate.getForObject(routesUrl + "/api/routes/" + route, String.class);
            }
            case "get_delay_reason" -> {
                String tripId = call.arguments().getOrDefault("tripId", "TRIP-42");
                yield restTemplate.getForObject(delaysUrl + "/api/delays/" + tripId, String.class);
            }
            case "search_transport_rules" -> {
                String query = call.arguments().getOrDefault("query", "");
                yield restTemplate.getForObject(ragUrl + "/api/rules/search?q=" + query, String.class);
            }
            case "create_delay_incident" -> {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Idempotency-Key", call.arguments().get("idempotencyKey"));

                Map<String, Object> body = Map.of(
                        "tripId", call.arguments().getOrDefault("tripId", "TRIP-42"),
                        "reason", call.arguments().getOrDefault("reason", "Не указана"),
                        "delayMinutes", 15
                );
                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(delaysUrl + "/api/delays", entity, String.class);
                yield response.getBody();
            }
            default -> throw new IllegalArgumentException("Неизвестный навык: " + call.toolName());
        };
    }
}
