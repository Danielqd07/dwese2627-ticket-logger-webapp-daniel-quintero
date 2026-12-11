package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * Casos de uso de "Mi perfil".
 */
public interface UserProfileService {

    UserProfileFormDTO getFormByEmail(String email);

    void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile);
}