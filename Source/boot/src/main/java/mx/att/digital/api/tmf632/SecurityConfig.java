package mx.att.digital.api.tmf632;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration that disables authentication and authorization.
 * All endpoints are publicly accessible without authentication.
 * CSRF protection is disabled to allow direct API calls from tools like Postman.
 */
@Configuration
public class SecurityConfig {

    /**
     * Saca TODAS las rutas del filter chain de Spring Security.
     * Efecto: no hay autenticación ni autorización en ninguna URL.
     *
     * @return the web security customizer
     */
    @Bean
  WebSecurityCustomizer webSecurityCustomizer() {
    return web -> web.ignoring().requestMatchers("/**");
  }

    /**
     * Filter chain "permite todo" (por si algún matcher no fuera ignorado).
     * CSRF deshabilitado para poder invocar sin token desde Postman/curl.
     *
     * @param http the http
     * @return the security filter chain
     * @throws Exception the exception
     */
    @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
      .csrf(csrf -> csrf.disable())
      .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
    return http.build();
  }
}
