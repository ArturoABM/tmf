package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.TokenRecord.Token;


import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2DelResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2GetResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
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
    public UserCIM2 retrieveUserInfoByName(String userName) {
        log.info("[CustomSCIM2] Calling CustomSCIM2 service retrieveUserInfoByName URL={}"+ 
                  "userName={}", baseUrl, userName);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
            
            log.error("WSO2_temp {} \n", validToken.access_token());
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"?userName="+userName;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.GET, 
                                                entity, String.class);
            
            log.error("$RESPUESTA GET:::: {}", respEntity.getBody());

            CustomSCIM2GetResponse response = mapper.readValue(respEntity.getBody(), 
                                                               CustomSCIM2GetResponse.class); 
            
            return response.user();

        } catch (Exception e) {
            log.error("[CustomSCIM2] Error calling connector url={} userName={}", baseUrl, userName, e);
            throw new ConnectorRequestException(
                "Failed to retrieve individual from CustomSCIM2 connector",
                "url=" + baseUrl + ", userName=" + userName, e );
        }
    }

    @Override
    public UserCIM2 retrieveUserInfoById(String id) {
        log.info("[CustomSCIM2] Calling CustomSCIM2 service retrieveUserInfoById URL={} id={}",
                          baseUrl, id);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
            
            log.error("WSO2 {} \n", validToken.access_token());
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.GET, 
                                                entity, String.class);
            
            log.error("$RESPUESTA GET:::: {}", respEntity.getBody());

            CustomSCIM2GetResponse response = mapper.readValue(respEntity.getBody(), CustomSCIM2GetResponse.class); 
            
            return response.user();

        } catch (Exception e) {
            log.error("[CustomSCIM2] Error calling connector url={} id={}", baseUrl, id, e);
            throw new ConnectorRequestException(
                "Failed to retrieve individual from CustomSCIM2 connector",
                "url=" + baseUrl + ", id=" + id, e );
        }
    }

    @Override
    public UserDeleteCIM2 deleteUserById(String id) {
        log.info("[CustomSCIM2] Calling CustomSCIM2 service deleteUserById URL={} id={}", baseUrl, id);

        try {
             getValidToken();

            HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(validToken.access_token());
                headers.add("IDAD" , IDAD_BILBAO);
            
            log.error("WSO2 {} \n", validToken.access_token());
                
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String urlCustomSCIM2 = baseUrl+"/"+id;

            ResponseEntity<String> respEntity = restTemplate632.exchange(urlCustomSCIM2, HttpMethod.DELETE, 
                                                entity, String.class);
            
            log.error("$RESPUESTA DELETE:::: {}", respEntity.getBody());

            CustomSCIM2DelResponse response = mapper.readValue(respEntity.getBody(), CustomSCIM2DelResponse.class); 
            
            return response.user();

        } catch (Exception e) {
            log.error("[CustomSCIM2] Error calling connector url={} id={}", baseUrl, id, e);
            throw new ConnectorRequestException(
                "Failed to retrieve individual from CustomSCIM2 connector",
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

}
