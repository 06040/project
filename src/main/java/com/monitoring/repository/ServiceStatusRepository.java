package com.monitoring.repository;

import com.monitoring.model.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ServiceStatusRepository extends JpaRepository<ServiceStatus, Long> {
    
    Page<ServiceStatus> findByServiceId(Long serviceId, Pageable pageable);
    
    @Query("SELECT s FROM ServiceStatus s WHERE s.service.id = :serviceId " +
           "AND s.checkTime BETWEEN :from AND :to " +
           "ORDER BY s.checkTime DESC")
    List<ServiceStatus> findByServiceIdAndPeriod(
            @Param("serviceId") Long serviceId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
    
    // Новый метод для получения последних проверок
    @Query(value = "SELECT * FROM service_statuses ORDER BY check_time DESC LIMIT 10", nativeQuery = true)
    List<ServiceStatus> findRecentStatuses();
    
    // Метод для получения последних проверок конкретного сервиса
    List<ServiceStatus> findTop10ByServiceIdOrderByCheckTimeDesc(Long serviceId);
    
    // Метод для статистики
    @Query("SELECT s FROM ServiceStatus s WHERE s.service.id = :serviceId " +
           "AND s.checkTime BETWEEN :from AND :to")
    List<ServiceStatus> findByServiceIdAndCheckTimeBetween(
            @Param("serviceId") Long serviceId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);
}
