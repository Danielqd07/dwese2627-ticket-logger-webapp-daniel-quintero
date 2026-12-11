package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.springframework.data.domain.Pageable;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserDetailDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserUpdateDTO;
import org.springframework.data.domain.Page;

/**
 * Casos de uso del CRUD de usuarios.
 */
public interface UserService {

    Page<UserDTO> list(Pageable pageable);

    UserUpdateDTO getForEdit(Long id);

    void create(UserCreateDTO dto);

    void update(UserUpdateDTO dto);

    void delete(Long id);

    UserDetailDTO getDetail(Long id);
}
