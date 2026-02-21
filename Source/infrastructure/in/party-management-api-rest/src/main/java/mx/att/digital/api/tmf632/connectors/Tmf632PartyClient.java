package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.Tmf632ConnectorPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Client for connecting to TMF632-compliant Party Management endpoints.
 * Implements the Tmf632ConnectorPort interface to retrieve individual party data
 * from external TMF632 REST APIs.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Tmf632PartyClient implements Tmf632ConnectorPort {

    @Qualifier("restTemplate632")
    private final RestTemplate restTemplate;

    @Value("${tmf632.party.base-url}")
    private String baseUrl;

    @Override
    public IndividualDomain retrieveIndividual(String id) {
        log.info("[TMF632] CALLING retrieveIndividual for id={}", id);
        log.info("[TMF632] INITIALIZED - Base URL: {}", baseUrl);
        
        JsonNode individual = fetchIndividualNode(id);
        if (individual == null) {
            log.info("[TMF632] No individual found for id={}", id);
            return null;
        }

        log.info("[TMF632] Individual found for id={}", id);
        IndividualDomain ind = new IndividualDomain();
        try {
            String individualId = individual.path("id").asText(id);
            String givenName = individual.path("givenName").asText("");
            String familyName = individual.path("familyName").asText("");
            String fullName = givenName + " " + familyName;

            setString(ind, "id", individualId);
            setString(ind, "name", fullName.trim());
            setString(ind, "givenName", givenName);
            setString(ind, "familyName", familyName);

            log.info("[TMF632] Mapped IndividualDomain - id: {}, name: {}", individualId, fullName);

        } catch (Exception e) {
            log.error("[TMF632] Error mapping IndividualDomain for id={}", id, e);
        }
        return ind;
    }

    @Override
    public OrganizationDomain retrieveOrganization(String id) {
        log.info("[TMF632] retrieveOrganization called for id={}, but TMF632 endpoint is for individuals only", id);
        return null;
    }

    private JsonNode fetchIndividualNode(String id) {
        String url = baseUrl + "/v5/individual/{id}?fields=basic";
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            log.info("[TMF632] Calling connector URL={} id={}", url, id);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                JsonNode.class,
                id
            );

            log.info("[TMF632] Response received for id={}, status: {}", id, response.getStatusCode());
            return response.getBody();

        } catch (Exception ex) {
            log.error("[TMF632] Error calling connector for id={} url={}", id, url, ex);
            String requestInfo = "GET " + url;
            throw new ConnectorRequestException("Error calling TMF632 connector", requestInfo, ex);
        }
    }

    private static void setString(Object target, String fieldName, String value) {
        if (value == null) {
            return;
        }
        try {
            target.getClass()
                .getMethod("set" + capitalize(fieldName), String.class)
                .invoke(target, value);
        } catch (NoSuchMethodException e) {
            log.debug("[TMF632] Setter method not found for {}, trying direct field access", fieldName, e);
            try {
                java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                log.debug("[TMF632] Could not set field {} on {}", fieldName, target.getClass().getSimpleName(), ex);
            }
        } catch (Exception ex) {
            log.debug("[TMF632] Error setting field {} on {}", fieldName, target.getClass().getSimpleName(), ex);
        }
    }

    private static String capitalize(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}