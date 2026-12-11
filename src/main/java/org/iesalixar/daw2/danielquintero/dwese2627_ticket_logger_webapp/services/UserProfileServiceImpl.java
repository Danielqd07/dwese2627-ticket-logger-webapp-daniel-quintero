package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.repositories.UserProfileRepository;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.User;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.entities.UserProfile;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.InvalidFileException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.mappers.UserProfileMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lógica de negocio del perfil de usuario (relación 1:1) y de la imagen de perfil.
 * Desde un servicio se puede llamar a otros servicios: aquí se usa {@link FileStorageService}.
 */
@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

    /** Límite de tamaño máximo permitido para la imagen (2MB). */
    private static final long MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Construye el DTO del formulario de perfil para un usuario identificado por email.
     * <ul>
     *     <li>busca el {@code User} por email,</li>
     *     <li>busca su {@code UserProfile} (puede no existir),</li>
     *     <li>mapea {@code User + UserProfile -> UserProfileFormDTO}.</li>
     * </ul>
     *
     * @throws ResourceNotFoundException si no existe el usuario con ese email.
     */
    @Override
    @Transactional(readOnly = true)
    public UserProfileFormDTO getFormByEmail(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            throw new ResourceNotFoundException("user", "email", email);
        }
        UserProfile profile = userProfileRepository.findById(user.getId()).orElse(null);
        return UserProfileMapper.toFormDto(user, profile);
    }

    /**
     * Actualiza o crea el perfil de usuario a partir del DTO del formulario.
     * <ol>
     *     <li>comprueba que el User existe,</li>
     *     <li>carga el UserProfile si existe,</li>
     *     <li>si se adjunta imagen: valida tipo/tamaño, guarda la nueva y borra la anterior,</li>
     *     <li>crea o actualiza la entidad perfil y la persiste.</li>
     * </ol>
     *
     * @throws ResourceNotFoundException si no existe el usuario asociado.
     * @throws InvalidFileException si la imagen no cumple las validaciones o no se puede guardar.
     */
    @Override
    public void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile) {

        logger.info("Actualizando perfil para email={}", email);

        // 1) Buscar User por email (fuente de verdad)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));

        Long userId = user.getId();

        // 2) Cargar perfil (puede no existir)
        UserProfile profile = userProfileRepository.findById(userId).orElse(null);
        boolean isNew = (profile == null);
        profileDto.setProfileImage(isNew ? null : profile.getProfileImage());

        // 3) Si hay imagen nueva, validar + guardar + borrar anterior
        if (profileImageFile != null && !profileImageFile.isEmpty()) {

            // Validaciones semánticas (lanzan InvalidFileException)
            validateProfileImage(profileImageFile);

            String oldImagePath = profileDto.getProfileImage(); // ruta actual (puede ser null/blank)

            String newImageWebPath = fileStorageService.saveFile(profileImageFile);

            if (newImageWebPath == null || newImageWebPath.isBlank()) {
                throw new InvalidFileException(
                        "userProfile",
                        "profileImageFile",
                        profileImageFile.getOriginalFilename(),
                        "No se pudo guardar la imagen de perfil."
                );
            }

            profileDto.setProfileImage(newImageWebPath);

            // Borrar anterior si existía
            if (oldImagePath != null && !oldImagePath.isBlank()) {
                fileStorageService.deleteFile(oldImagePath);
            }
        }

        // 4) Crear o actualizar entidad de perfil
        if (isNew) {
            profile = UserProfileMapper.toNewEntity(profileDto, user);
            user.setProfile(profile); // mantenemos la relación bidireccional coherente
        } else {
            UserProfileMapper.copyToExistingEntity(profileDto, profile);
        }

        // 5) Persistir
        userProfileRepository.save(profile);
    }

    /**
     * Valida la imagen del perfil:
     * <ul>
     *     <li>tipo MIME debe empezar por {@code image/}</li>
     *     <li>tamaño máximo 2MB</li>
     * </ul>
     *
     * @throws InvalidFileException si no cumple validaciones.
     */
    private void validateProfileImage(MultipartFile file) {

        String contentType = file.getContentType();

        // MIME inválido
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFileException(
                    "userProfile",
                    "profileImageFile",
                    contentType,
                    "Tipo de archivo no permitido"
            );
        }

        // Tamaño excedido
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidFileException(
                    "userProfile",
                    "profileImageFile",
                    file.getSize(),
                    "Archivo demasiado grande (máximo " + MAX_IMAGE_SIZE_BYTES + " bytes)"
            );
        }
    }
}