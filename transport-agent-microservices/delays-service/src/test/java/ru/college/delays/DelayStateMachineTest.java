package ru.college.delays;

import org.junit.jupiter.api.Test;
import ru.college.delays.model.DelayIncident;
import ru.college.delays.model.DelayStatus;
import ru.college.delays.service.DelayManagementService;

import static org.junit.jupiter.api.Assertions.*;

class DelayStateMachineTest {

    @Test
    void shouldForbidTeleportFromReportedToNotified() {
        DelayIncident incident = new DelayIncident("INC-1", "TRIP-99", "Тест", 10, DelayStatus.REPORTED, "key-1");
        assertThrows(IllegalStateException.class, () -> incident.transitionTo(DelayStatus.NOTIFIED));
    }

    @Test
    void shouldPreventDuplicateIncidentsWithSameIdempotencyKey() {
        DelayManagementService service = new DelayManagementService();
        DelayIncident first = service.createOrGetIncident("TRIP-15", "ДТП на перекрёстке", 20, "idem-key-123");
        DelayIncident second = service.createOrGetIncident("TRIP-15", "ДТП на перекрёстке", 20, "idem-key-123");

        assertEquals(first.getIncidentId(), second.getIncidentId());
    }
}
