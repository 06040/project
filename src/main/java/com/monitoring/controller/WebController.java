package com.monitoring.controller;

import com.monitoring.model.MonitoredService;
import com.monitoring.service.MonitoringService;
import com.monitoring.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class WebController {

    @Autowired
    private MonitoringService monitoringService;

    @Autowired
    private StatsService statsService;

    // Главная страница - редирект на дашборд
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    // Страница логина
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Дашборд
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<MonitoredService> services = monitoringService.getAllServices();
        
        long upCount = services.stream().filter(s -> "UP".equals(s.getCurrentStatus())).count();
        long downCount = services.stream().filter(s -> "DOWN".equals(s.getCurrentStatus())).count();
        long unknownCount = services.stream().filter(s -> "UNKNOWN".equals(s.getCurrentStatus())).count();
        
        model.addAttribute("services", services);
        model.addAttribute("totalServices", services.size());
        model.addAttribute("upServices", upCount);
        model.addAttribute("downServices", downCount);
        model.addAttribute("unknownServices", unknownCount);
        model.addAttribute("recentServices", services.stream().limit(5).toList());
        
        return "dashboard";
    }

    // Список всех сервисов
    @GetMapping("/services")
    public String services(Model model) {
        List<MonitoredService> services = monitoringService.getAllServices();
        model.addAttribute("services", services);
        return "services/list";
    }

    // Детальная страница сервиса
    @GetMapping("/services/{id}")
    public String serviceDetails(@PathVariable Long id, Model model) {
        MonitoredService service = monitoringService.getServiceById(id)
                .orElseThrow(() -> new RuntimeException("Сервис не найден"));
        
        // Статистика за последние 24 часа
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusHours(24);
        
        Map<String, Object> stats = new HashMap<>();
        try {
            stats = statsService.getServiceStats(id, from, to);
        } catch (Exception e) {
            stats.put("error", "Не удалось загрузить статистику");
        }
        
        model.addAttribute("service", service);
        model.addAttribute("stats", stats);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        
        return "services/details";
    }

    // Админ панель (только для ADMIN)
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminPanel(Model model) {
        List<MonitoredService> services = monitoringService.getAllServices();
        model.addAttribute("services", services);
        return "admin/panel";
    }

    // Страница профиля
    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    // API для получения сводки (используется в JavaScript)
    @GetMapping("/api/services/summary")
    @ResponseBody
    public Map<String, Object> getServicesSummary() {
        List<MonitoredService> services = monitoringService.getAllServices();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", services.size());
        summary.put("upCount", services.stream().filter(s -> "UP".equals(s.getCurrentStatus())).count());
        summary.put("downCount", services.stream().filter(s -> "DOWN".equals(s.getCurrentStatus())).count());
        summary.put("unknownCount", services.stream().filter(s -> "UNKNOWN".equals(s.getCurrentStatus())).count());
        
        return summary;
    }
}
