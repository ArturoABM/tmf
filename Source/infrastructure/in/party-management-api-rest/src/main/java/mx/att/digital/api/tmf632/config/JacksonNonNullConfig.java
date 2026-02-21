package mx.att.digital.api.tmf632.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson configuration that enforces NON_NULL serialization.
 * Configures ObjectMapper to omit null values from JSON output for conservative responses.
 */
@Configuration
public class JacksonNonNullConfig {

    /**
     * Creates an ObjectMapper configured to exclude null values from serialization.
     *
     * @return the configured ObjectMapper instance
     */
    @Bean
  public ObjectMapper tmf632ObjectMapper() {
    ObjectMapper om = new ObjectMapper();
    om.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    return om;
  }
}
