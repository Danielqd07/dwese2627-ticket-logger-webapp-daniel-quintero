package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.springframework.data.domain.Pageable;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.RoleRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserDetailDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserUpdateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.User;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.mappers.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementación de la lógica de negocio (casos de uso) para el CRUD de {@link User}.
 * <p>
 * Esta capa se encarga de:
 * <ul>
 *     <li>Interactuar con los DAOs para acceder a base de datos.</li>
 *     <li>Aplicar reglas de negocio (email único, al menos un rol, caducidad de contraseña...).</li>
 *     <li>Transformar entidades a DTOs y viceversa mediante {@link UserMapper}.</li>
 *     <li>Lanzar excepciones semánticas ({@link ResourceNotFoundException},
 *     {@link DuplicateResourceException}) para que el controlador decida cómo mostrarlas.</li>
 * </ul>
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    /** Número de meses de validez de una contraseña desde su último cambio. */
    private static final int PASSWORD_VALIDITY_MONTHS = 3;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Devuelve una página de usuarios ordenada.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserMapper::toDTO);
    }

    /**
     * Obtiene los datos necesarios para cargar el formulario de edición.
     *
     * @throws ResourceNotFoundException si no existe el usuario con ese id.
     */
    @Override
    @Transactional(readOnly = true)
    public UserUpdateDTO getForEdit(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ResourceNotFoundException("user", "id", id);
        }
        return UserMapper.toUpdateDTO(user);
    }

    /**
     * Crea un nuevo usuario con sus roles.
     *
     * @throws DuplicateResourceException si ya existe un usuario con el mismo email.
     * @throws ResourceNotFoundException  si alguno de los roles seleccionados no existe.
     */
    @Override
    public void create(UserCreateDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        // >>> AUTOCÁLCULO de passwordExpiresAt (no viene de la vista)
        if (dto.getLastPasswordChange() == null) {
            dto.setLastPasswordChange(LocalDateTime.now());
        }
        dto.setPasswordExpiresAt(calculatePasswordExpiration(dto.getLastPasswordChange()));

        // Obtener de la base de datos los roles desde roleIds que es lo que llega de la vista
        Set<Role> roles = loadRoles(dto.getRoleIds());

        // Mapear DTO + entidad User incluyendo roles
        User user = UserMapper.toEntity(dto, roles);
        userRepository.save(user);
        logger.info("Usuario {} insertado con éxito. Expira el {}", user.getEmail(), user.getPasswordExpiresAt());
    }

    /**
     * Actualiza un usuario existente y reemplaza sus roles.
     *
     * @throws DuplicateResourceException si el email ya lo está usando otro usuario.
     * @throws ResourceNotFoundException  si no existe el usuario o alguno de los roles.
     */
    @Override
    public void update(UserUpdateDTO dto) {
        if (userRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
            throw new DuplicateResourceException("user", "email", dto.getEmail());
        }

        User user = userRepository.findById(dto.getId()).orElse(null);
        if (user == null) {
            throw new ResourceNotFoundException("user", "id", dto.getId());
        }

        if (dto.getLastPasswordChange() == null) {
            dto.setLastPasswordChange(LocalDateTime.now());
        }
        dto.setPasswordExpiresAt(calculatePasswordExpiration(dto.getLastPasswordChange()));

        Set<Role> roles = loadRoles(dto.getRoleIds());
        UserMapper.copyToExistingEntity(dto, user, roles);
        userRepository.save(user);
        logger.info("Usuario con id {} actualizado con éxito.", user.getId());
    }

    /**
     * Elimina un usuario (sus roles y su perfil se eliminan en cascada).
     * Si tenía imagen de perfil, también se borra del disco.
     *
     * @throws ResourceNotFoundException si no existe el usuario.
     */
    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ResourceNotFoundException("user", "id", id);
        }
        String imagePath = user.getProfile() != null ? user.getProfile().getProfileImage() : null;

        userRepository.deleteById(id);

        if (imagePath != null && !imagePath.isBlank()) {
            fileStorageService.deleteFile(imagePath);
        }
        logger.info("Usuario con id {} eliminado con éxito.", id);
    }

    /**
     * Devuelve el detalle de un usuario (con sus roles y su perfil).
     *
     * @throws ResourceNotFoundException si no existe el usuario.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetailDTO getDetail(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new ResourceNotFoundException("user", "id", id);
        }
        return UserMapper.toDetailDTO(user);
    }

    /**
     * Carga los roles a partir de sus ids y comprueba que existen todos.
     */
    private Set<Role> loadRoles(Set<Long> roleIds) {
        Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
        if (roleIds != null && roles.size() != roleIds.size()) {
            throw new ResourceNotFoundException("role", "id", roleIds);
        }
        return roles;
    }

    /**
     * Calcula la fecha de caducidad de la contraseña: tres meses posterior al último cambio.
     */
    private LocalDateTime calculatePasswordExpiration(LocalDateTime lastPasswordChange) {
        return lastPasswordChange.plusMonths(PASSWORD_VALIDITY_MONTHS);
    }
}
