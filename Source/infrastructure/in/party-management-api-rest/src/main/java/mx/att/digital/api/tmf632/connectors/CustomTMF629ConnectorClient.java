package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.TokenRecord.Token;
import mx.att.digital.api.tmf632.models.TMF629CustomResponse;
import mx.att.digital.api.tmf632.models.TMF629CustomRequest;
import mx.att.digital.api.tmf632.ports.out.TMF629CustomerConnectorPort;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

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
public class CustomTMF629ConnectorClient implements TMF629CustomerConnectorPort {

    private final RestTemplate restTemplate632;

    private Token validToken;

    @Value("${tmf632.tmf629-connector.base-url}")
    private String baseUrl;

    @Value("${tmf632.wso2-token.base-url}")
    private String urlTokenApi;

    @Value("${tmf632.wso2-token.username}")
     private String username;

    @Value("${tmf632.wso2-token.password}")
    private String password;

    private ObjectMapper mapper = new ObjectMapper();

    private static final String TMF629_SOURCE = "SuperApp";


    /**
     * Constructs the CustomSCIM2ConnectorClient  with the specified REST template.
     *
     * @param restTemplate632 the REST template configured for TMF632 communication
     */
    public CustomTMF629ConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate632) {
        this.restTemplate632 = restTemplate632;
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
    public List<TMF629CustomResponse> addUser(List<TMF629CustomRequest> request,String msisdn) {
        log.info("[" + msisdn + "][TMF629] Calling TMF629 service create User URL={} id={}", baseUrl, msisdn);

        try {
             String url = baseUrl +
                "?msisdn=" +
                msisdn +
                "&source=" + TMF629_SOURCE
                ;

            TMF629CustomResponse[] response =
                    restTemplate632.getForObject(url,TMF629CustomResponse[].class);

            return Arrays.asList(response);
            
            //return resp;

        } catch (Exception e) {
            log.error("[" + msisdn + "][TMF629] Error calling putUserById url={} id={}", baseUrl, msisdn, e);
            throw new ConnectorRequestException(
                "Failed to create individual from TMF629 connector",
                "url=" + baseUrl + ", id=" + msisdn, e );
        }
    }

}
