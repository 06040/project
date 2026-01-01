package com.monitoring.config;

import com.monitoring.model.Role;
import com.monitoring.model.User;
import com.monitoring.repository.RoleRepository;
import com.monitoring.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
public class DataInitializer {
    
    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            // Создаем роли если их нет
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> {
                    Role role = new Role("ROLE_ADMIN");
                    return roleRepository.save(role);
                });
            
            Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role role = new Role("ROLE_USER");
                    return roleRepository.save(role);
                });
            
            // Создаем администратора если его нет
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEnabled(true);
                admin.setRoles(new HashSet<>());
                admin.getRoles().add(adminRole);
                admin.getRoles().add(userRole);  // Админ также имеет права пользователя
                userRepository.save(admin);
                System.out.println("Создан пользователь admin с ролью ADMIN");
            }
            
            // Создаем обычного пользователя если его нет
            if (userRepository.findByUsername("user").isEmpty()) {
                User user = new User();
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setEnabled(true);
                user.setRoles(new HashSet<>());
                user.getRoles().add(userRole);
                userRepository.save(user);
                System.out.println("Создан пользователь user с ролью USER");
            }
            
            // Создаем дополнительного пользователя для тестов
            if (userRepository.findByUsername("monitor").isEmpty()) {
                User monitor = new User();
                monitor.setUsername("monitor");
                monitor.setPassword(passwordEncoder.encode("monitor123"));
                monitor.setEnabled(true);
                monitor.setRoles(new HashSet<>());
                monitor.getRoles().add(userRole);
                userRepository.save(monitor);
                System.out.println("Создан пользователь monitor с ролью USER");
            }
        };
    }
}
