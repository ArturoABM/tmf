package mx.att.digital.api.tmf632.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Force NON_NULL serialization to omit empty values (conservative outputs). */
@Configuration
public class JacksonNonNullConfig {
  @Bean
  public ObjectMapper tmf632ObjectMapper() {
    ObjectMapper om = new ObjectMapper();
    om.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    return om;
  }
}
