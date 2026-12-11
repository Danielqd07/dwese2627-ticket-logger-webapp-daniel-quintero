package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.RoleRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleCreateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.RoleUpdateDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.mappers.RoleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de la lógica de negocio (casos de uso) para el CRUD de {@link Role}.
 * <p>
 * Reglas de negocio:
 * <ul>
 *     <li>El nombre técnico del rol es único.</li>
 * </ul>
 */
@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private static final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.UserRepository userRepository;

    /** Devuelve una página de roles ordenada. */
    @Override
    @Transactional(readOnly = true)
    public Page<RoleDTO> list(Pageable pageable) {
        return roleRepository.findAll(pageable).map(RoleMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleDTO> listAll() {
        return RoleMapper.toDTOList(roleRepository.findAll(Sort.by("name")));
    }

    /**
     * @throws ResourceNotFoundException si no existe el rol.
     */
    @Override
    @Transactional(readOnly = true)
    public RoleUpdateDTO getForEdit(Long id) {
        Role role = roleRepository.findById(id).orElse(null);
        if (role == null) {
            throw new ResourceNotFoundException("role", "id", id);
        }
        return RoleMapper.toUpdateDTO(role);
    }

    /**
     * @throws DuplicateResourceException si ya existe un rol con el mismo nombre.
     */
    @Override
    public void create(RoleCreateDTO dto) {
        if (roleRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("role", "name", dto.getName());
        }
        Role role = RoleMapper.toEntity(dto);
        roleRepository.save(role);
        logger.info("Rol {} insertado con éxito.", role.getName());
    }

    /**
     * @throws DuplicateResourceException si otro rol ya usa ese nombre.
     * @throws ResourceNotFoundException  si no existe el rol a actualizar.
     */
    @Override
    public void update(RoleUpdateDTO dto) {
        if (roleRepository.existsByNameAndIdNot(dto.getName(), dto.getId())) {
            throw new DuplicateResourceException("role", "name", dto.getName());
        }
        Role role = roleRepository.findById(dto.getId()).orElse(null);
        if (role == null) {
            throw new ResourceNotFoundException("role", "id", dto.getId());
        }
        RoleMapper.copyToExistingEntity(dto, role);
        roleRepository.save(role);
        logger.info("Rol con id {} actualizado con éxito.", role.getId());
    }

    /**
     * @throws ResourceNotFoundException si no existe el rol.
     */
    @Override
    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("role", "id", id);
        }
        roleRepository.deleteById(id);
        logger.info("Rol con id {} eliminado con éxito.", id);
    }

    /** Cuenta cuántos usuarios tienen asignado el rol. */
    @Override
    @Transactional(readOnly = true)
    public long countUsers(Long id) {
        return userRepository.countByRoles_Id(id);
    }

    /**
     * @throws ResourceNotFoundException si no existe el rol.
     */
    @Override
    @Transactional(readOnly = true)
    public RoleDTO getDetail(Long id) {
        Role role = roleRepository.findById(id).orElse(null);
        if (role == null) {
            throw new ResourceNotFoundException("role", "id", id);
        }
        return RoleMapper.toDTO(role);
    }
}
