package mx.att.digital.api.tmf632;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The Class OpenApiConfig.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Agreement api.
     *
     * @return the grouped open api
     */
    @Bean
    public GroupedOpenApi partyApi() {
        return GroupedOpenApi.builder()
                .group("party-management")
                .packagesToScan("mx.att.digital.api.tmf632.adapters")
                .pathsToMatch("/partyManagement/**")
                .build();
    }
}
