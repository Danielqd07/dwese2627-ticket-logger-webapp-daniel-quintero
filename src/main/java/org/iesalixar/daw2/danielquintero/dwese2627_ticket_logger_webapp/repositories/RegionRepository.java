package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegionRepository extends JpaRepository<Region, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    @Query("SELECT DISTINCT r FROM Region r LEFT JOIN FETCH r.provinces WHERE r.id = :id")
    Optional<Region> findByIdWithProvinces(@Param("id") Long id);
}
