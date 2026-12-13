package com.sda.tithe.repository;

import com.sda.tithe.model.Tithe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TitheRepository extends JpaRepository<Tithe, Long> {
    List<Tithe> findByMemberIdOrderByPaymentDateDesc(Long memberId);
    List<Tithe> findByChurchIdAndPaymentDateGreaterThanEqualOrderByPaymentDateDesc(Long churchId, LocalDateTime from);
    List<Tithe> findByPaymentDateGreaterThanEqualOrderByPaymentDateDesc(LocalDateTime from);
    List<Tithe> findByChurchId(Long churchId);
}
