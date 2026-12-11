package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Province;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProvinceRepository extends JpaRepository<Province, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
}
