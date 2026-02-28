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
import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorAddress.UserConnectorAddressObj;
import mx.att.digital.api.tmf632.models.UserConnectorConsents.UserConnectorConsentsObj;
import mx.att.digital.api.tmf632.models.UserConnectorContacts.UserConnectorContactsObj;
import mx.att.digital.api.tmf632.models.UserConnectorRequest;
import mx.att.digital.api.tmf632.models.UserConnectorResponse;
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
    public UserConnector retrieveUserById(String id) {
        log.info("[{}] [UserConnector] Calling UserConnector service retrieveUserById URL={}", id, baseUrl);

        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlUserConnector= baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
            HttpMethod.GET, entity, String.class);
            
            log.error("$RESPUESTA GET:::: {}", respEntity.getBody());

            UserConnectorRequest response = mapper.readValue(respEntity.getBody(), UserConnectorRequest.class); 
            
            return response.getUser();


        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", id, baseUrl, e);
            return null;
            /*throw new ConnectorRequestException(
                "Failed to retrieveUserById from UserConnector ",
                "url=" + baseUrl, e );*/
        }
    }

    @Override
    public UserConnectorResponse updateUser(String id, UserConnectorRequest request){
          log.info("[{}] [UserConnector] Calling UserConnector service updateUser URL={}", id, baseUrl);

        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
             HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            String urlUserConnector= baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
                                                HttpMethod.PATCH, entity, String.class);
            
            log.error("RESPUESTA PATCH:::: {}", respEntity.getBody());

            UserConnectorResponse response = mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 
            
            return response;


        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", id, baseUrl, e);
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

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            StringBuffer urlUserConnector = new StringBuffer(baseUrl).append("/").append(id)
                                            .append("/").append(typeResource).append("/").append(idResource);
            
            log.error("URL ::: " + urlUserConnector.toString());

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector.toString(),
                                                HttpMethod.PATCH, entity, String.class);
            
            log.error("RESPUESTA PATCH:::: {}", respEntity.getBody());

            UserConnectorResponse response = mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 
            
            return response;


        } catch (Exception e) {
            log.error("[{}] [UserConnector] Calling UserConnector service updateResource "+
                  "idResource={}, typeResource={}, URL={}", id, idResource, typeResource, baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to updateResource from UserConnector update ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public  UserConnectorResponse createUser(UserConnectorRequest request){
        log.info("[{}] [UserConnector] Calling UserConnector service createUser URL={}", 
                request.getUser().getUserId(), baseUrl);
        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
             HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            ResponseEntity<String> respEntity = restTemplate632.exchange(baseUrl,
                                                HttpMethod.POST, entity, String.class);
            
            log.error("RESPUESTA POST:::: {}", respEntity.getBody());

            UserConnectorResponse response = mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 
            
            return response;


        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", 
                      request.getUser().getUserId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public UserConnectorResponse deleteUser(String id){
        log.info("[{}] [UserConnector] Calling UserConnector service deleteUserById URL={}", id, baseUrl);

        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
              
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlUserConnector= baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector,
                                                HttpMethod.DELETE, entity, String.class);
            
            log.error("$RESPUESTA DELETE:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", id, baseUrl, e);
            throw new ConnectorRequestException(
                 "Failed to deleteUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public UserConnectorResponse deleteResource(String id, String idResource, String typeResource){
        log.info("[{}] [UserConnector] Calling UserConnector service deleteUserById URL={}", id, baseUrl);
        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
             
            HttpEntity<String> entity = new HttpEntity<>(headers);

            StringBuffer urlUserConnector = new StringBuffer(baseUrl).append("/").append(id)
                                                .append("/").append(typeResource).append("/").append(idResource);
        
            log.error("URL ::: " + urlUserConnector.toString());            

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlUserConnector.toString(),
                                                HttpMethod.DELETE, entity, String.class);
            
            log.error("$RESPUESTA DELETE-{}:::: {}", typeResource, respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", id, baseUrl, e);
            throw new ConnectorRequestException(
                 "Failed to deleteResource from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    private String createBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encodedAuth);
    }

    @Override
    public  UserConnectorResponse addContactsUser(UserConnectorContactsObj request){
        log.info("[{}] [UserConnector] Calling UserConnector service createContacts URL={}", 
                request.user().userId(), baseUrl);
        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);
            String contactsURL = baseUrl + "/" + request.user().userId() + "/contacts";
            ResponseEntity<String> respEntity = restTemplate632.exchange(contactsURL,
                                                HttpMethod.POST, entity, String.class);
            
            log.error("RESPUESTA POST:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", 
                      request.user().userId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public  UserConnectorResponse addConsentsUser(UserConnectorConsentsObj request){
        log.info("[{}] [UserConnector] Calling UserConnector service createConsents URL={}", 
                request.user().userId(), baseUrl);
        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
              
            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);
            String consentsURL = baseUrl + "/" + request.user().userId() + "/consents";
            ResponseEntity<String> respEntity = restTemplate632.exchange(consentsURL,
                                                HttpMethod.POST, entity, String.class);
            
            log.error("RESPUESTA POST:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", 
                      request.user().userId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

    @Override
    public  UserConnectorResponse addAddressUser(UserConnectorAddressObj request){
        log.info("[{}] [UserConnector] Calling UserConnector service createAddress URL={}", 
                request.user().userId(), baseUrl);
        try {

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", createBasicAuthHeader());
            
            String addressURL = baseUrl + "/" + request.user().userId() + "/addresses";
            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            ResponseEntity<String> respEntity = restTemplate632.exchange(addressURL,
                                                HttpMethod.POST, entity, String.class);
            
            log.error("RESPUESTA POST:::: {}", respEntity.getBody());

            return mapper.readValue(respEntity.getBody(), UserConnectorResponse.class); 

        } catch (Exception e) {
            log.error("[{}] [UserConnector]  Error calling user connector url={}", 
                      request.user().userId(), baseUrl, e);
            throw new ConnectorRequestException(
                "Failed to createUser from UserConnector ",
                "url=" + baseUrl, e );
        }
    }

}
