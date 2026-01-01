package com.monitoring.controller;

import com.monitoring.dto.TimeRangeRequest;
import com.monitoring.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getServiceStats(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        
        try {
            // Если не указаны даты, берем последние 24 часа
            if (from == null || to == null) {
                to = LocalDateTime.now();
                from = to.minusHours(24);
            }
            
            Map<String, Object> stats = statsService.getServiceStats(id, from, to);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Не удалось получить статистику",
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/{id}/range")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getServiceStatsWithRange(
            @PathVariable Long id,
            @RequestBody TimeRangeRequest timeRange) {
        
        try {
            LocalDateTime from = timeRange.getFrom();
            LocalDateTime to = timeRange.getTo();
            
            if (from == null || to == null) {
                to = LocalDateTime.now();
                from = to.minusHours(24);
            }
            
            Map<String, Object> stats = statsService.getServiceStats(id, from, to);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Не удалось получить статистику",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{id}/quick")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getQuickStats(@PathVariable Long id) {
        try {
            LocalDateTime to = LocalDateTime.now();
            LocalDateTime from = to.minusHours(24);
            
            Map<String, Object> stats = statsService.getServiceStats(id, from, to);
            
            // Возвращаем только процент доступности для быстрого доступа
            return ResponseEntity.ok(Map.of(
                "availabilityPercentage", stats.get("availabilityPercentage"),
                "serviceId", id
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Не удалось получить статистику",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{id}/test")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<String> testEndpoint(@PathVariable Long id) {
        return ResponseEntity.ok("Тестовый endpoint для сервиса " + id);
    }
}
