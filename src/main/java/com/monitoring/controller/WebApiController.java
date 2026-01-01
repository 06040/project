package com.monitoring.controller;

import com.monitoring.model.ServiceStatus;
import com.monitoring.repository.ServiceStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/service-statuses")
public class WebApiController {

    @Autowired
    private ServiceStatusRepository serviceStatusRepository;

    // Получение последних проверок для дашборда
    @GetMapping("/recent")
    public ResponseEntity<List<Map<String, Object>>> getRecentChecks() {
        List<ServiceStatus> recentStatuses = serviceStatusRepository.findRecentStatuses();
        
        List<Map<String, Object>> result = recentStatuses.stream()
                .map(status -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", status.getId());
                    map.put("serviceName", status.getService() != null ? status.getService().getName() : "Неизвестно");
                    map.put("checkTime", status.getCheckTime());
                    map.put("status", status.getStatus());
                    map.put("responseTime", status.getResponseTime());
                    map.put("statusCode", status.getStatusCode());
                    map.put("message", status.getErrorMessage());
                    return map;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    // Получение проверок для конкретного сервиса с пагинацией
    @GetMapping("/by-service/{serviceId}")
    public ResponseEntity<Page<Map<String, Object>>> getChecksByService(
            @PathVariable Long serviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ServiceStatus> statusesPage = serviceStatusRepository.findByServiceId(serviceId, pageable);
        
        Page<Map<String, Object>> resultPage = statusesPage.map(status -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", status.getId());
            map.put("checkTime", status.getCheckTime());
            map.put("status", status.getStatus());
            map.put("responseTime", status.getResponseTime());
            map.put("statusCode", status.getStatusCode());
            map.put("message", status.getErrorMessage());
            return map;
        });
        
        return ResponseEntity.ok(resultPage);
    }

    // Получение данных для графика
    @GetMapping("/{serviceId}/chart")
    public ResponseEntity<Map<String, Object>> getChartData(
            @PathVariable Long serviceId,
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        
        // Для примера возвращаем тестовые данные
        Map<String, Object> chartData = new HashMap<>();
        chartData.put("labels", List.of("00:00", "04:00", "08:00", "12:00", "16:00", "20:00"));
        chartData.put("values", List.of(100, 95, 100, 98, 99, 100));
        
        return ResponseEntity.ok(chartData);
    }

    // Быстрая проверка сервиса
    @GetMapping("/quick-check/{serviceId}")
    public ResponseEntity<Map<String, Object>> quickCheck(@PathVariable Long serviceId) {
        List<ServiceStatus> lastCheck = serviceStatusRepository
                .findTop10ByServiceIdOrderByCheckTimeDesc(serviceId);
        
        Map<String, Object> result = new HashMap<>();
        
        if (!lastCheck.isEmpty()) {
            ServiceStatus status = lastCheck.get(0);
            result.put("status", status.getStatus());
            result.put("lastCheck", status.getCheckTime());
            result.put("responseTime", status.getResponseTime());
            result.put("success", true);
        } else {
            result.put("status", "UNKNOWN");
            result.put("message", "Нет данных о проверках");
            result.put("success", false);
        }
        
        return ResponseEntity.ok(result);
    }
}
