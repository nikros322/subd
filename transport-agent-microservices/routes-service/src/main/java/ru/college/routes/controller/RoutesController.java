package ru.college.routes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.college.routes.model.BusRouteStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/routes")
public class RoutesController {

    private final Map<String, BusRouteStatus> routesDb = Map.of(
            "42", new BusRouteStatus(
                    "42",
                    "TRIP-42",
                    "Вокзал — ТРЦ Радуга (через Центр)",
                    "пл. Ленина",
                    "Университет",
                    List.of("Вокзал", "пл. Ленина", "Университет", "Парк Победы", "ТРЦ Радуга"),
                    "DELAYED",
                    15
            ),
            "15", new BusRouteStatus(
                    "15",
                    "TRIP-15",
                    "Микрорайон Северный — Автостанция Южная",
                    "ул. Мира",
                    "Центральный рынок",
                    List.of("Микрорайон Северный", "ул. Мира", "Центральный рынок", "Автостанция Южная"),
                    "ON_TIME",
                    0
            )
    );

    @GetMapping("/{routeNumber}")
    public ResponseEntity<?> getRouteStatus(@PathVariable String routeNumber) {
        BusRouteStatus status = routesDb.get(routeNumber);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(status);
    }

    @GetMapping
    public List<BusRouteStatus> getAllRoutes() {
        return List.copyOf(routesDb.values());
    }
}
