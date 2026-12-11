package org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.config;

import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.services.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.handlers.CustomOAuth2SuccessHandler;
import org.iesalixar.daw2.danielquintero.dwese2627_ticket_logger_webapp.handlers.CustomOAuth2FailureHandler;
/**
 * Configura la seguridad de la aplicación, definiendo autenticación y
 * autorización para diferentes roles de usuario, y gestionando la política de sesiones.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // Activa la seguridad basada en métodos
public class SecurityConfig {

    private static final Logger logger =
            LoggerFactory.getLogger(SecurityConfig.class);
    @Autowired
    private CustomUserDetailsService customUserDetailsService;
    @Autowired
    private CustomOAuth2SuccessHandler customOAuth2SuccessHandler;

    @Autowired
    private CustomOAuth2FailureHandler customOAuth2FailureHandler;
    /**
     * Configura el filtro de seguridad para las solicitudes HTTP, especificando las
     * rutas permitidas y los roles necesarios para acceder a diferentes endpoints.
     *
     * @param http instancia de {@link HttpSecurity} para configurar la seguridad.
     * @return una instancia de {@link SecurityFilterChain} que contiene la configuración de seguridad.
     * @throws Exception si ocurre un error en la configuración de seguridad.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        logger.info("Entrando en el método securityFilterChain");

        // Configuración de seguridad
        // Configuración de seguridad
        http
                .authorizeHttpRequests(auth -> {

                    logger.debug("Configurando autorización de solicitudes HTTP");

                    auth
                            .requestMatchers(
                                    "/", "/js/**", "/css/**", "/images/**",
                                    "/login", "/register", "/auth/**",
                                    "/error", "/error/**").permitAll() // Acceso anónimo

                            .requestMatchers("/users**").hasRole("ADMIN") // Solo ADMIN

                            // REGIONS: ADMIN o MANAGER (para algunas pruebas de permisos)
                            .requestMatchers("/regions**").hasAnyRole("ADMIN", "MANAGER")

                            .requestMatchers("/provinces**").hasRole("MANAGER") // Solo MANAGER

                            .requestMatchers("/profile**").hasRole("USER") // Solo USER

                            .anyRequest().authenticated(); // Cualquier otra solicitud requiere autenticación
                })

                .formLogin(form -> {

                    logger.debug("Configurando formulario de inicio de sesión");

                    form
                            .loginPage("/login")
                            .defaultSuccessUrl("/", true)
                            .permitAll();
                })
                .oauth2Login(oauth2 -> {

                    logger.debug("Configurando login con OAuth2");

                    oauth2
                            .loginPage("/login")
                            .successHandler(customOAuth2SuccessHandler) // Usa el Success Handler personalizado
                            .failureHandler(customOAuth2FailureHandler); // Handler para fallo en autenticación

                })
                .sessionManagement(session -> {

                    logger.debug("Configurando política de gestión de sesiones");

                    // Usa sesiones cuando sea necesario
                    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED);
                });

        logger.info("Saliendo del método securityFilterChain");

        return http.build();
    }

    /**
     * Provider de autenticación basado en DAO.
     *
     * <p>Usa el {@link CustomUserDetailsService} para localizar usuarios en BD y el
     * {@link PasswordEncoder} para verificar la contraseña (BCrypt).</p>
     *
     * @return {@link DaoAuthenticationProvider} configurado.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        logger.info("Entrando en el método authenticationProvider");

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        logger.info("Saliendo del método authenticationProvider");

        return provider;
    }

    /**
     * Configura el codificador de contraseñas para cifrar las contraseñas de
     * los usuarios utilizando BCrypt.
     *
     * @return una instancia de {@link PasswordEncoder} que utiliza BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {

        logger.info("Entrando en el método passwordEncoder");

        PasswordEncoder encoder = new BCryptPasswordEncoder();

        logger.info("Saliendo del método passwordEncoder");

        return encoder;
    }
}