package mx.att.digital.api.tmf632.infrastructure.out.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;


import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.application.port.out.UserConnectorPort;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnector;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorRequest;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorResponse;
import mx.att.digital.api.tmf632.infrastructure.exception.ConnectorRequestException;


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

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String ERROR_MESSAGE = "[{}] [UserConnector]  Error calling user connector url={}";

    /**
     * Instantiates a new User connector client.
     *
     * @param restTemplate632 the rest template 632
     */
    public UserConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate632) {
        this.restTemplate632 = restTemplate632;
    }

    @Override
    public UserConnector retrieveUserById(String id) {
        log.info("[{}] [UserConnector] Calling UserConnector service retrieveUserById URL={}", id, baseUrl);

        try {
            String urlUserConnector= baseUrl+"/"+id;
            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
            HttpMethod.GET, this.buildEntity(), String.class);

            log.info("RESP retrieveUserById::: {}", respEntity.getBody());

            UserConnectorRequest response = mapper.readValue(respEntity.getBody(), UserConnectorRequest.class); 
            
            return response.getUser();


        } catch (Exception e) {
            log.error(ERROR_MESSAGE, id, baseUrl, e);
            return null;
        }
    }

    @Override
    public UserConnectorResponse updateUser(String id, UserConnectorRequest request){
          log.info("[{}] [UserConnector] Calling UserConnector service updateUser URL={}", id, baseUrl);

        try {

            String urlUserConnector= baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
                                                HttpMethod.PATCH, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP updateUser:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class);

        } catch (Exception e) {
            log.error(ERROR_MESSAGE, id, baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to updateUser from UserConnector",
                "url=" + baseUrl + ", userName=" + id, e );
        }
    }

    @Override
    public UserConnectorResponse updateResource(String id, String idResource, String typeResource, 
                                                UserConnectorRequest request){

          log.info("[{}] [UserConnector] Calling UserConnector service updateResource "+
                  "idResource={}, typeResource={}, URL={}", id, idResource, typeResource, baseUrl);

        try {

            StringBuilder urlUserConnector = new StringBuilder(baseUrl).append("/").append(id)
                                            .append("/").append(typeResource).append("/")
                                            .append(idResource);


            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector.toString(),
                                                HttpMethod.PATCH, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP updateResource:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class);

        } catch (Exception e) {
            log.error("[{}] [UserConnector] Calling UserConnector service updateResource "+
                  "idResource={}, typeResource={}, URL={}", id, idResource, typeResource, baseUrl, e);
            return new UserConnectorResponse("02", e.getMessage(), id);
        }
    }

    @Override
    public  UserConnectorResponse createUser(UserConnectorRequest request){
        log.info("[{}] [UserConnector] Calling UserConnector service createUser URL={}", 
                request.getUser().getUserId(), baseUrl);
        try {

            ResponseEntity<String> respEntity = restTemplate632.exchange(baseUrl,
                                                HttpMethod.POST, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP createUser::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class);
            
        } catch (Exception e) {
            log.error(ERROR_MESSAGE, request.getUser().getUserId(), baseUrl, e);
        }
        return null;
    }

    @Override
    public UserConnectorResponse deleteUser(String id){
        log.info("[{}] [UserConnector] Calling UserConnector service deleteUserById URL={}", id, baseUrl);

        try {

            String urlUserConnector= baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
                                                HttpMethod.DELETE, this.buildEntity(), String.class);
            
            log.info("$RESP deleteUser::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error(ERROR_MESSAGE, id, baseUrl, e);
        }
        return null;
    }

    @Override
    public UserConnectorResponse deleteResource(String id, String idResource, String typeResource){
        log.info("[{}] [UserConnector] Calling UserConnector service deleteUserById URL={}", id, baseUrl);
        try {

            StringBuilder urlUserConnector = new StringBuilder(baseUrl).append("/").append(id)
                                                .append("/").append(typeResource).append("/")
                                                .append(idResource);

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector.toString(),
                                                HttpMethod.DELETE, this.buildEntity(), String.class);
            
            log.info("$RESP deleteResource {}:::: {}", typeResource, respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error(ERROR_MESSAGE, id, baseUrl, e);
            return new UserConnectorResponse("02", e.getMessage(), id);
        }
    }

    private String createBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encodedAuth);
    }

    private HttpHeaders getHeaders(){
            HttpHeaders headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.set(HEADER_AUTHORIZATION, createBasicAuthHeader());
            return headers;
    }

    private HttpEntity<String> buildEntity(){
            return new HttpEntity<>(getHeaders());
    }

    private HttpEntity<String> buildEntityWithRequest(UserConnectorRequest request) throws JsonProcessingException {
        return new HttpEntity<>(mapper.writeValueAsString(request), getHeaders());
    }

    @Override
    public  UserConnectorResponse addContactsUser(UserConnectorRequest request){
        log.info("[{}] [UserConnector] Calling UserConnector service createContacts URL={}", 
                request.getUser().getUserId(), baseUrl);
        try {

            String contactsURL = baseUrl + "/" + request.getUser().getUserId() + "/contacts";
            ResponseEntity<String> respEntity = restTemplate632.exchange(contactsURL,
                                                HttpMethod.POST, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP addContactsUser ::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error(ERROR_MESSAGE, request.getUser().getUserId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public  UserConnectorResponse addConsentsUser(UserConnectorRequest request){
        log.info("[{}] [UserConnector] Calling UserConnector service createConsents URL={}", 
                request.getUser().getUserId(), baseUrl);
        try {

            String consentsURL = baseUrl + "/" + request.getUser().getUserId() + "/consents";
            ResponseEntity<String> respEntity = restTemplate632.exchange(consentsURL,
                                                HttpMethod.POST, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP addConsentsUser::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error(ERROR_MESSAGE,
                      request.getUser().getUserId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public  UserConnectorResponse addAddressUser(UserConnectorRequest request){
        log.info("[{}] [UserConnector] Calling UserConnector service createAddress URL={}", 
                request.getUser().getUserId(), baseUrl);
        try {

            String addressURL = baseUrl + "/" + request.getUser().getUserId() + "/addresses";

            ResponseEntity<String> respEntity = restTemplate632.exchange(addressURL,
                                                HttpMethod.POST, this.buildEntityWithRequest(request), String.class);
            
            log.info("RESP addAddressUser::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.info(ERROR_MESSAGE,
                      request.getUser().getUserId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }
}
