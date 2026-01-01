package com.monitoring.controller;

import com.monitoring.dto.ServiceRequest;
import com.monitoring.model.MonitoredService;
import com.monitoring.service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    @Autowired
    private MonitoringService monitoringService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<MonitoredService> getAllServices() {
        return monitoringService.getAllServices();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonitoredService> getService(@PathVariable Long id) {
        return monitoringService.getServiceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public MonitoredService createService(@Valid @RequestBody ServiceRequest request) {
        return monitoringService.createServiceFromRequest(
                request.getName(),
                request.getServiceUrl(),
                request.getHealthEndpoint(),
                request.getExpectedStatus(),
                request.getCheckIntervalSeconds()
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonitoredService> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceRequest request) {
        return monitoringService.getServiceById(id)
                .map(existingService -> {
                    existingService.setName(request.getName());
                    existingService.setServiceUrl(request.getServiceUrl());
                    existingService.setHealthEndpoint(request.getHealthEndpoint());
                    existingService.setExpectedStatus(request.getExpectedStatus());
                    existingService.setCheckIntervalSeconds(request.getCheckIntervalSeconds());
                    return ResponseEntity.ok(monitoringService.saveService(existingService));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        if (monitoringService.getServiceById(id).isPresent()) {
            monitoringService.deleteService(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
