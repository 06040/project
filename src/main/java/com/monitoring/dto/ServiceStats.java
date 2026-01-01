package com.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceStats {
    
    private TimePeriod period;
    private List<DowntimePeriod> downtimePeriods;
    private AvailabilityStats availability;
    private Long serviceId;
    private ServiceStatusDTO lastStatus;
    
    // Конструкторы
    public ServiceStats() {}
    
    public ServiceStats(TimePeriod period, List<DowntimePeriod> downtimePeriods, 
                       AvailabilityStats availability, Long serviceId, ServiceStatusDTO lastStatus) {
        this.period = period;
        this.downtimePeriods = downtimePeriods;
        this.availability = availability;
        this.serviceId = serviceId;
        this.lastStatus = lastStatus;
    }
    
    // Геттеры и сеттеры
    public TimePeriod getPeriod() { return period; }
    public void setPeriod(TimePeriod period) { this.period = period; }
    
    public List<DowntimePeriod> getDowntimePeriods() { return downtimePeriods; }
    public void setDowntimePeriods(List<DowntimePeriod> downtimePeriods) { this.downtimePeriods = downtimePeriods; }
    
    public AvailabilityStats getAvailability() { return availability; }
    public void setAvailability(AvailabilityStats availability) { this.availability = availability; }
    
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    
    public ServiceStatusDTO getLastStatus() { return lastStatus; }
    public void setLastStatus(ServiceStatusDTO lastStatus) { this.lastStatus = lastStatus; }
    
    // Вложенные классы
    public static class TimePeriod {
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime from;
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime to;
        
        public TimePeriod() {}
        
        public TimePeriod(LocalDateTime from, LocalDateTime to) {
            this.from = from;
            this.to = to;
        }
        
        public LocalDateTime getFrom() { return from; }
        public void setFrom(LocalDateTime from) { this.from = from; }
        
        public LocalDateTime getTo() { return to; }
        public void setTo(LocalDateTime to) { this.to = to; }
    }
    
    public static class DowntimePeriod {
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime start;
        
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime end;
        
        private String duration;
        
        public DowntimePeriod() {}
        
        public DowntimePeriod(LocalDateTime start, LocalDateTime end, String duration) {
            this.start = start;
            this.end = end;
            this.duration = duration;
        }
        
        public LocalDateTime getStart() { return start; }
        public void setStart(LocalDateTime start) { this.start = start; }
        
        public LocalDateTime getEnd() { return end; }
        public void setEnd(LocalDateTime end) { this.end = end; }
        
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
    }
    
    public static class AvailabilityStats {
        private int totalChecks;
        private int downCount;
        private int upCount;
        private double percentage;
        
        public AvailabilityStats() {}
        
        public AvailabilityStats(int totalChecks, int downCount, int upCount, double percentage) {
            this.totalChecks = totalChecks;
            this.downCount = downCount;
            this.upCount = upCount;
            this.percentage = percentage;
        }
        
        public int getTotalChecks() { return totalChecks; }
        public void setTotalChecks(int totalChecks) { this.totalChecks = totalChecks; }
        
        public int getDownCount() { return downCount; }
        public void setDownCount(int downCount) { this.downCount = downCount; }
        
        public int getUpCount() { return upCount; }
        public void setUpCount(int upCount) { this.upCount = upCount; }
        
        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }
}
