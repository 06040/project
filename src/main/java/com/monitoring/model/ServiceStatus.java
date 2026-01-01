package com.monitoring.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_statuses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private MonitoredService service;
    
    @Column(name = "check_time")  // Убрали nullable = false
    private LocalDateTime checkTime;
    
    @Column(nullable = false)
    private String status; // UP, DOWN, UNKNOWN
    
    @Column(name = "response_time")
    private Long responseTime;
    
    @Column(name = "status_code")
    private Integer statusCode;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @PrePersist
    protected void onCreate() {
        if (checkTime == null) {
            checkTime = LocalDateTime.now();
        }
    }
}
