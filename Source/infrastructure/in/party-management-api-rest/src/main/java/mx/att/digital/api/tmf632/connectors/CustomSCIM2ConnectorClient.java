package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.error.exception.NotFoundException;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.TokenRecord.Token;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;

import mx.att.digital.api.tmf632.models.DeleteSCIM2Response;
import mx.att.digital.api.tmf632.models.Reference;
import mx.att.digital.api.tmf632.models.SCIM2Response;
import mx.att.digital.api.tmf632.models.UpdateSCIM2Request;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


/**
 * The type Custom scim 2 connector client.
 */
@Slf4j
@Component
public class CustomSCIM2ConnectorClient implements CustomSCIM2ConnectorPort{

    private final RestTemplate restTemplate632;

    private Token validToken;

    @Value("${tmf632.ciam2.base-url}")
    private String baseUrl;

    @Value("${tmf632.wso2-token.base-url}")
    private String urlTokenApi;

    @Value("${tmf632.wso2-token.username}")
     private String username;

    @Value("${tmf632.wso2-token.password}")
    private String password;

    private ObjectMapper mapper = new ObjectMapper();

    private static final String IDAD_BILBAO = "ADBILBAO";


    /**
     * Constructs the CustomSCIM2ConnectorClient  with the specified REST template.
     *
     * @param restTemplate632 the REST template configured for TMF632 communication
     */
    public CustomSCIM2ConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate632) {
        this.restTemplate632 = restTemplate632;
    }

    
    @Override
    public UserSCIM2 retrieveUserInfoByName(String userName) {
        log.info("[" + userName + "][CustomSCIM2] Calling CustomSCIM2 service retrieveUserInfoByName URL={}"+ 
                  "userName={}", baseUrl, userName);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"?userName="+userName;
            log.error("retrieveUserInfoByName:::" + urlCustomSCIM2);

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.GET, 
                                                entity, String.class);
            
            log.info("[" + userName + "][CustomSCIM2] Calling CustomSCIM2 service " +
                                                       "retrieveUserInfoByName " +respEntity.getBody());

            SCIM2Response resp = mapper.readValue(respEntity.getBody(), SCIM2Response.class); 
            
            return resp.getUser();
            
        } catch (HttpClientErrorException notFoundEx) {
        if (notFoundEx.getStatusCode() == HttpStatus.NOT_FOUND) {
            log.error("[{}][CustomSCIM2] User not found at {}: {}", 
                     userName, baseUrl, notFoundEx.getMessage());                     
            throw new NotFoundException("User " + userName + " does not exist.", notFoundEx);
        } else{
            throw new ConnectorRequestException(
            "Failed to retrieve user by name", "url=" + baseUrl + ", userName=" + 
                      userName,notFoundEx);
        }
        } catch (Exception e) {
        log.error("[{}][CustomSCIM2] Error calling {}: {}", 
                  userName, baseUrl, e.getMessage(), e);
        throw new ConnectorRequestException(
            "Failed to retrieve user by name", "url=" + baseUrl + ", userName=" + 
                      userName,e);
       }
    }

    @Override
    public UserSCIM2 retrieveUserInfoById(String id) {
        log.info("[" + id + "][CustomSCIM2 Calling CustomSCIM2 service retrieveUserInfoById URL={}",
                  baseUrl);
        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.GET, 
                                                entity, String.class);
            
            log.info("[" + id + "][CustomSCIM2] Calling CustomSCIM2 service " +
                                                       "retrieveUserInfoById " + respEntity.getBody());

                                                       
            SCIM2Response resp = mapper.readValue(respEntity.getBody(), SCIM2Response.class); 
            
            return resp.getUser();
            
        } 
        catch (HttpClientErrorException notFoundEx) {
        if (notFoundEx.getStatusCode() == HttpStatus.NOT_FOUND) {
            log.error("[{}][CustomSCIM2] User not found at {}: {}", 
                     id, baseUrl, notFoundEx.getMessage());
            throw new NotFoundException("User " + id + " does not exist.", notFoundEx);
        }
        } catch (Exception e) {
        log.error("[{}][CustomSCIM2] Error calling {}: {}", id, baseUrl, e.getMessage(), e);
        throw new ConnectorRequestException(
            "Failed to retrieve user by id", "url=" + baseUrl + ", userName=" + id, e);
       }
       return null;
    }

    @Override
    public UserSCIM2Delete deleteUserById(String id) {
        log.info("[" + id + "][CustomSCIM2] Calling CustomSCIM2 service deleteUserById URL={} id={}", baseUrl, id);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.DELETE, 
                                                entity, String.class);
            
            log.info("[" + id + "][CustomSCIM2] Calling CustomSCIM2 service " +
                                                       "deleteUserById " + respEntity.getBody());

            DeleteSCIM2Response resp = mapper.readValue(respEntity.getBody(), DeleteSCIM2Response.class); 

            return resp.getUser();
        } catch (Exception e) {
            log.error("[" + id + "][CustomSCIM2] Error calling connector url={} id={}", baseUrl, id, e);
            throw new ConnectorRequestException(
                "Failed to delete user from CustomSCIM2 connector",
                "url=" + baseUrl + ", id=" + id, e );
        }
    }

    @Override
    public UserSCIM2 updateUserById(String id, UserSCIM2 user) {
        log.info("[" + id + "][CustomSCIM2] Calling CustomSCIM2 service putUserById URL={} id={}", baseUrl, id);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());

            Reference reference = new Reference();  
                      reference.setIdad(IDAD_BILBAO);  
            UpdateSCIM2Request request = new UpdateSCIM2Request();
                      request.setReference(reference);
                      request.setUser(user);
                           
            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            String urlCustomSCIM2 = baseUrl+"/"+id;
            
            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.PUT, 
                                                entity, String.class);
            
            log.info("[" + id + "][CustomSCIM2] Calling CustomSCIM2 service " +
                                                            "updateUserById " + respEntity.getBody());

            SCIM2Response resp = mapper.readValue(respEntity.getBody(), SCIM2Response.class); 
            
            return resp.getUser();

        } catch (Exception e) {
            log.error("[" + id + "][CustomSCIM2] Error calling putUserById url={} id={}", baseUrl, id, e);
            throw new ConnectorRequestException(
                "Failed to update individual from CustomSCIM2 connector",
                "url=" + baseUrl + ", id=" + id, e );
        }
    }

    public void getValidToken() throws JsonProcessingException {
           try{

           HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                headers.set("Authorization", createBasicAuthHeader());
            
            MultiValueMap<String, String> bodyParamMap = new LinkedMultiValueMap<>();
                bodyParamMap.add("grant_type", "client_credentials");

            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(bodyParamMap, headers);
                        
            ResponseEntity<String> respEntity = restTemplate632.exchange(urlTokenApi, HttpMethod.POST, 
                                   requestEntity, String.class);
            
            validToken = mapper.readValue(respEntity.getBody(), Token.class);    

           }catch(Exception e){
              log.error("[SecurityTokenConnectorClient] Error calling connector url={}", urlTokenApi, e);
           }
    }

    private String createBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + new String(encodedAuth);
    }

    @Override
    public SCIM2Response addUser(UpdateSCIM2Request request) {
        log.info("[" + request.getUser().getUserName() + "][CustomSCIM2] Calling CustomSCIM2 service create User" +
                      "URL={} id={}", baseUrl, request.getUser());

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            String urlCustomSCIM2 = baseUrl;
            
            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.POST, 
                                                entity, String.class);
            
            log.info("[" + request.getUser().getUserName()+ "][CustomSCIM2] Calling CustomSCIM2 service " +
                                                            "createUser " + respEntity.getBody());

            SCIM2Response resp = mapper.readValue(respEntity.getBody(), SCIM2Response.class); 
            
            return resp;

        } catch (Exception e) {
            log.error("[" + request.getUser().getUserName() + "][CustomSCIM2] Error calling createUser url={} id={}", 
            baseUrl, request.getUser().getUserName(), e);
            throw new ConnectorRequestException(
                "Failed to create individual from CustomSCIM2 connector",
                "url=" + baseUrl + ", id=" + request.getUser().getUserName(), e );
        }
    }

}
