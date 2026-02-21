package mx.att.digital.api.tmf632;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * AppConfig sin validación de credenciales.
 * Si algún día quieres volver a habilitar seguridad, puedes usar
 * la bandera app.security.enabled=true para condicionar validaciones.
 */
@Configuration
public class AppConfig {

  // Bandera opcional por si en el futuro reactivas seguridad.
  @Value("${app.security.enabled:false}")
  private boolean securityEnabled;

  // Se eliminó el @PostConstruct que lanzaba IllegalStateException
  // cuando no había usuario/contraseña configurados.
}
