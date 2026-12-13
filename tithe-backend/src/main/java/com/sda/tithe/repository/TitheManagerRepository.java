package com.sda.tithe.repository;

import com.sda.tithe.model.TitheManager;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TitheManagerRepository extends JpaRepository<TitheManager, Long> {
    Optional<TitheManager> findByNameIgnoreCase(String name);
}
