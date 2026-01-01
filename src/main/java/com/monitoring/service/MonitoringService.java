package com.monitoring.service;

import com.monitoring.model.MonitoredService;
import com.monitoring.repository.MonitoredServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MonitoringService {

    @Autowired
    private MonitoredServiceRepository serviceRepository;

    public List<MonitoredService> getAllServices() {
        return serviceRepository.findAll();
    }

    public Optional<MonitoredService> getServiceById(Long id) {
        return serviceRepository.findById(id);
    }

    public MonitoredService saveService(MonitoredService service) {
        return serviceRepository.save(service);
    }

    public void deleteService(Long id) {
        serviceRepository.deleteById(id);
    }
    
    public MonitoredService createServiceFromRequest(String name, String serviceUrl, 
                                                    String healthEndpoint, Integer expectedStatus,
                                                    Integer checkIntervalSeconds) {
        MonitoredService service = new MonitoredService();
        service.setName(name);
        service.setServiceUrl(serviceUrl);
        service.setHealthEndpoint(healthEndpoint != null ? healthEndpoint : "/actuator/health");
        service.setExpectedStatus(expectedStatus != null ? expectedStatus : 200);
        service.setCheckIntervalSeconds(checkIntervalSeconds != null ? checkIntervalSeconds : 60);
        service.setCurrentStatus("UNKNOWN");
        
        return serviceRepository.save(service);
    }
}
