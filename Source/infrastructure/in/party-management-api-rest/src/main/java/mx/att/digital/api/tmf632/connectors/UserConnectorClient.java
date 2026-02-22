package mx.att.digital.api.tmf632.connectors;

import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;


import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.UserConnectorMock;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;


/**
 * The type User connector client.
 */
@Slf4j
@Component
public class UserConnectorClient implements UserConnectorPort{

    private final RestTemplate restTemplate632;

    @Value("${tmf632.user-connector.base-url}")
    private String baseUrl;

    @Value("${tmf632.user-connector.username}")
     private String username;

    @Value("${tmf632.user-connector.password}")
    private String password;

    private ObjectMapper mapper = new ObjectMapper();

    /**
     * Constructs the CustomSCIM2ConnectorClient  with the specified REST template.
     *
     * @param restTemplate632 the REST template configured for TMF632 communication
     */
    public UserConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate632) {
        this.restTemplate632 = restTemplate632;
    }

     @Override
    public UserConnectorGetResponse retrieveUserById(String id) {
        log.info("[UserConnector] Calling UserConnector service retrieveUserByName URL={} userName={}", baseUrl, id);

        try {

            /*HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlUserConnector= baseUrl+userName;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
            HttpMethod.GET, entity, String.class);
            
            log.error("$RESPUESTA GET:::: {}", respEntity.getBody());

            UserConnectorGetResponse response = mapper.readValue(respEntity.getBody(), UserConnectorGetResponse.class); 
            
            return response.user();
            */
           return UserConnectorMock.getUserById();

        } catch (Exception e) {
            log.error("[UserConnector] Error calling connector url={} userName={}", baseUrl, id, e);
            throw new ConnectorRequestException(
                "Failed to retrieveUserById from UserConnector",
                "url=" + baseUrl + ", userName=" + id, e );
        }
    }

    @Override
    public UserConnectorDeleteResponse deleteUserById(String id){
           return UserConnectorMock.deleteUser();
    }

    private String createBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encodedAuth);
    }

}
