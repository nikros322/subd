package ru.college.delays.service;

import org.springframework.stereotype.Service;
import ru.college.delays.model.DelayIncident;
import ru.college.delays.model.DelayStatus;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DelayManagementService {

    private final Map<String, DelayIncident> incidentsByTrip = new ConcurrentHashMap<>();
    private final Map<String, DelayIncident> idempotencyStore = new ConcurrentHashMap<>();

    public DelayManagementService() {
        // Предзаполненная подтверждённая задержка для рейса TRIP-42
        DelayIncident initial = new DelayIncident(
                "INC-1001",
                "TRIP-42",
                "Затор на проспекте Ленина из-за дорожных работ (сужение до 1 полосы)",
                15,
                DelayStatus.REPORTED,
                "seed-trip-42"
        );
        initial.transitionTo(DelayStatus.VERIFIED);
        initial.transitionTo(DelayStatus.NOTIFIED);
        incidentsByTrip.put("TRIP-42", initial);
        idempotencyStore.put("seed-trip-42", initial);
    }

    public Optional<DelayIncident> findByTripId(String tripId) {
        return Optional.ofNullable(incidentsByTrip.get(tripId));
    }

    public synchronized DelayIncident createOrGetIncident(String tripId, String reason, int delayMinutes, String idempotencyKey) {
        if (idempotencyKey != null && idempotencyStore.containsKey(idempotencyKey)) {
            return idempotencyStore.get(idempotencyKey);
        }

        DelayIncident incident = new DelayIncident(
                "INC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                tripId,
                reason,
                delayMinutes,
                DelayStatus.REPORTED,
                idempotencyKey
        );
        // Проводим по разрешённым переходам конечного автомата
        incident.transitionTo(DelayStatus.VERIFIED);
        incident.transitionTo(DelayStatus.NOTIFIED);

        incidentsByTrip.put(tripId, incident);
        if (idempotencyKey != null) {
            idempotencyStore.put(idempotencyKey, incident);
        }
        return incident;
    }
}
