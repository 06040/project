package com.monitoring.repository;

import com.monitoring.model.MonitoredService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, Long> {
    List<MonitoredService> findAll();
    
    // Если нужно, добавьте метод позже
    // List<MonitoredService> findByEnabledTrue();
}
