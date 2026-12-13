package com.sda.tithe.config;

import com.sda.tithe.model.TitheManager;
import com.sda.tithe.repository.TitheManagerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seeds the default tithe manager account on first start. */
@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedManager(TitheManagerRepository repo, PasswordEncoder encoder,
                                  @Value("${app.manager.name}") String name,
                                  @Value("${app.manager.default-password}") String password) {
        return args -> {
            if (repo.findByNameIgnoreCase(name).isEmpty()) {
                TitheManager m = new TitheManager();
                m.setName(name);
                m.setPasswordHash(encoder.encode(password));
                repo.save(m);
            }
        };
    }
}
