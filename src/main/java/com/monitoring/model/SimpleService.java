package com.monitoring.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "services")
@Data
public class SimpleService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String url;
    private String status = "UNKNOWN";
    private LocalDateTime lastChecked = LocalDateTime.now();
}
