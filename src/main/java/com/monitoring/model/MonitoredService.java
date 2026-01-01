package com.monitoring.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "monitored_services")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonitoredService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "service_url", nullable = false)
    private String serviceUrl;
    
    @Column(name = "health_endpoint")
    private String healthEndpoint = "/actuator/health";
    
    @Column(name = "expected_status")
    private Integer expectedStatus = 200;
    
    @Column(name = "check_interval_seconds")
    private Integer checkIntervalSeconds = 60;
    
    @Column(name = "current_status")
    private String currentStatus = "UNKNOWN";
    
    @Column(name = "last_checked")
    private LocalDateTime lastChecked = LocalDateTime.now();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(name = "availability")
    private Double availability = 0.0;
    
    @Column(name = "enabled")
    private Boolean enabled = true;  // Добавили поле
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
