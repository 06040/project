package com.monitoring.service;

import com.monitoring.model.ServiceStatus;
import com.monitoring.repository.ServiceStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    @Autowired
    private ServiceStatusRepository statusRepository;

    public Map<String, Object> getServiceStats(Long serviceId, LocalDateTime from, LocalDateTime to) {
        List<ServiceStatus> statuses = statusRepository.findByServiceIdAndCheckTimeBetween(serviceId, from, to);
        
        long totalChecks = statuses.size();
        long successfulChecks = statuses.stream().filter(s -> "UP".equals(s.getStatus())).count();
        long failedChecks = totalChecks - successfulChecks;
        
        double availabilityPercentage = totalChecks > 0 ? 
            (double) successfulChecks / totalChecks * 100 : 0.0;
        
        double avgResponseTime = statuses.stream()
                .filter(s -> s.getResponseTime() != null && s.getResponseTime() > 0)
                .mapToLong(ServiceStatus::getResponseTime)
                .average()
                .orElse(0.0);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalChecks", totalChecks);
        stats.put("successfulChecks", successfulChecks);
        stats.put("failedChecks", failedChecks);
        stats.put("availabilityPercentage", availabilityPercentage);
        stats.put("avgResponseTime", avgResponseTime);
        
        return stats;
    }
}
