package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.springframework.data.domain.Pageable;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleUpdateDTO;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Casos de uso del CRUD de roles.
 */
public interface RoleService {

    Page<RoleDTO> list(Pageable pageable);

    /** Todos los roles (para el select múltiple del formulario de usuario). */
    List<RoleDTO> listAll();

    RoleUpdateDTO getForEdit(Long id);

    void create(RoleCreateDTO dto);

    void update(RoleUpdateDTO dto);

    void delete(Long id);

    /** Número de usuarios que tienen asignado el rol (para no borrar roles en uso). */
    long countUsers(Long id);

    RoleDTO getDetail(Long id);
}
