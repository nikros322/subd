package ru.college.delays.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.college.delays.model.DelayIncident;
import ru.college.delays.service.DelayManagementService;

import java.util.Map;

@RestController
@RequestMapping("/api/delays")
public class DelaysController {

    private final DelayManagementService service;

    public DelaysController(DelayManagementService service) {
        this.service = service;
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<?> getDelayByTrip(@PathVariable String tripId) {
        return service.findByTripId(tripId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(Map.of(
                        "tripId", tripId,
                        "status", "NO_DELAY",
                        "reason", "Задержек по данному рейсу не зафиксировано",
                        "delayMinutes", 0
                )));
    }

    @PostMapping
    public ResponseEntity<DelayIncident> reportDelay(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateDelayRequest request
    ) {
        DelayIncident incident = service.createOrGetIncident(
                request.tripId(),
                request.reason(),
                request.delayMinutes() > 0 ? request.delayMinutes() : 10,
                idempotencyKey
        );
        return ResponseEntity.ok(incident);
    }

    public record CreateDelayRequest(String tripId, String reason, int delayMinutes) {}
}
