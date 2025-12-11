package org.example.rideshare.controller;

import org.example.rideshare.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analytics;

    public AnalyticsController(AnalyticsService a) {
        this.analytics = a;
    }

    @GetMapping("/driver/{driver}/earnings")
    public Double earnings(@PathVariable String driver) {
        return analytics.totalEarnings(driver);
    }

    // API 10
    @GetMapping("/rides-per-day")
    public List<Map> ridesPerDay() {
        return analytics.getRidesPerDay();
    }

    // API 11
    @GetMapping("/driver/{driverId}/summary")
    public Map<String, Object> driverSummary(@PathVariable String driverId) {
        return analytics.getDriverSummary(driverId);
    }

    // API 12
    @GetMapping("/user/{userId}/spending")
    public Map<String, Object> userSpending(@PathVariable String userId) {
        return analytics.getUserSpending(userId);
    }

    // API 13
    @GetMapping("/status-summary")
    public List<Map> statusSummary() {
        return analytics.getStatusSummary();
    }
}
