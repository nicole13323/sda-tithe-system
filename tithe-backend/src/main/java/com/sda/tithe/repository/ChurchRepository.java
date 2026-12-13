package com.sda.tithe.repository;

import com.sda.tithe.model.Church;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ChurchRepository extends JpaRepository<Church, Long> {
    Optional<Church> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
