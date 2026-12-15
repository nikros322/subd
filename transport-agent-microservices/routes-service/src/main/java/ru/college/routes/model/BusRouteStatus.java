package ru.college.routes.model;

import java.util.List;

public record BusRouteStatus(
        String routeNumber,
        String tripId,
        String direction,
        String currentStop,
        String nextStop,
        List<String> stops,
        String status,
        int delayMinutes
) {}
