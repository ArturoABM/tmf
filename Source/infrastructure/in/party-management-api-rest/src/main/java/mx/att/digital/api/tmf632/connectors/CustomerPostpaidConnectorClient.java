package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Component
public class CustomerPostpaidConnectorClient implements PostpaidConnectorPort {

    private RestTemplate restTemplate632;

    @Value("${tmf632.customer-postpaid.base-url}")
    private String baseUrl;

    @Value("${tmf632.customer-postpaid.path}")
    private String path;

    @Value("${tmf632.customer-postpaid.username}")
    private String username;

    @Value("${tmf632.customer-postpaid.password}")
    private String password;

    private final ObjectMapper mapper = new ObjectMapper();

    public CustomerPostpaidConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate632) {
        this.restTemplate632 = restTemplate632;
        System.out.println("AWS_DEBUG - CustomerPostpaidConnectorClient initialized with RestTemplate: " + (restTemplate632 != null ? "OK" : "NULL"));
        
        // Log de credenciales para debug
        String authString = username + ":" + password;
        String base64Auth = Base64.getEncoder().encodeToString(authString.getBytes());
        System.out.println("AWS_DEBUG - POSTPAID Credentials configured:");
        System.out.println("AWS_DEBUG - POSTPAID Username: " + username);
        System.out.println("AWS_DEBUG - POSTPAID Password: " + (password != null ? "***" + password.substring(Math.max(0, password.length() - 2)) : "NULL"));
        System.out.println("AWS_DEBUG - POSTPAID Base64 Auth: " + base64Auth);
        System.out.println("AWS_DEBUG - POSTPAID Full URL: " + baseUrl + path);
    }

    @PostConstruct
    public void debugConfiguration() {
        System.out.println("=== AWS DEBUG - POSTPAID CONNECTOR CONFIGURATION ===");
        System.out.println("AWS_DEBUG - POSTPAID Base URL: " + baseUrl);
        System.out.println("AWS_DEBUG - POSTPAID Path: " + path);
        System.out.println("AWS_DEBUG - POSTPAID Username: " + username);
        System.out.println("AWS_DEBUG - POSTPAID Password configured: " + (password != null ? "YES" : "NO"));
        System.out.println("AWS_DEBUG - POSTPAID RestTemplate: " + (restTemplate632 != null ? "INJECTED" : "NULL"));
        
        // Verificar SSL
        try {
            System.out.println("AWS_DEBUG - POSTPAID TrustStore: " + System.getProperty("javax.net.ssl.trustStore"));
            System.out.println("AWS_DEBUG - POSTPAID Java Version: " + System.getProperty("java.version"));
        } catch (Exception e) {
            System.out.println("AWS_DEBUG - POSTPAID SSL Info Error: " + e.getMessage());
        }
        System.out.println("====================================================");
    }

    // Setters para tests
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public void setPath(String path) { this.path = path; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRestTemplate632(RestTemplate restTemplate632) { this.restTemplate632 = restTemplate632; }

    @Override
    public IndividualDomain retrieveIndividual(String customerId) {
        System.out.println("AWS_DEBUG - POSTPAID retrieveIndividual START - ID: " + customerId);
        String url = baseUrl + path + "?customerid=" + customerId;
        System.out.println("AWS_DEBUG - POSTPAID Calling URL: " + url);
        log.info("[POSTPAID] Calling real postpaid connector for individual URL={} customerId={}", url, customerId);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authHeader = createBasicAuthHeader();
            headers.set("Authorization", authHeader);
            
            System.out.println("AWS_DEBUG - POSTPAID Authorization Header: " + authHeader);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            System.out.println("AWS_DEBUG - POSTPAID Making HTTP call with Basic Auth");
            ResponseEntity<String> resp = restTemplate632.exchange(url, HttpMethod.GET, entity, String.class);
            System.out.println("AWS_DEBUG - POSTPAID HTTP Response Status: " + (resp != null && resp.getStatusCode() != null ? resp.getStatusCode() : "NULL"));
            
            if (resp == null || resp.getStatusCode() == null || !resp.getStatusCode().is2xxSuccessful()) {
                System.out.println("AWS_DEBUG - POSTPAID Non-2xx response for ID: " + customerId);
                log.warn("[POSTPAID] Non-2xx response url={} status={}", url, (resp != null ? resp.getStatusCode() : null));
                return null;
            }
            
            String body = resp.getBody();
            if (body == null || body.isBlank()) {
                System.out.println("AWS_DEBUG - POSTPAID Empty response body for ID: " + customerId);
                return null;
            }

            System.out.println("AWS_DEBUG - POSTPAID Response body length: " + body.length());
            JsonNode root = mapper.readTree(body);
            JsonNode customer = root.path("customer");
            
            if (customer.isMissingNode()) {
                System.out.println("AWS_DEBUG - POSTPAID No customer node found for ID: " + customerId);
                log.info("[POSTPAID] No customer node found in response");
                return null;
            }
            
            String customerType = customer.path("type").asText(null);
            System.out.println("AWS_DEBUG - POSTPAID Customer type: " + customerType);
            
            if (!"Individual".equals(customerType)) {
                System.out.println("AWS_DEBUG - POSTPAID Customer type is not Individual: " + customerType);
                log.info("[POSTPAID] Customer type is not Individual: {}", customerType);
                return null;
            }

            IndividualDomain out = new IndividualDomain();
            out.setId(customerId);
            String name = firstText(customer, "fullName", "name", "formattedName", "legalName");
            if (name != null) {
                out.setName(name);
                System.out.println("AWS_DEBUG - POSTPAID Found name: " + name + " for ID: " + customerId);
                log.info("[POSTPAID] Found name: {}", name);
            } else {
                System.out.println("AWS_DEBUG - POSTPAID No name found for ID: " + customerId);
                log.info("[POSTPAID] No name found in response");
            }
            
            System.out.println("AWS_DEBUG - POSTPAID retrieveIndividual SUCCESS - ID: " + customerId);
            return out;
            
        } catch (Exception e) {
            System.out.println("AWS_DEBUG - POSTPAID Error calling connector for ID: " + customerId + " - Error: " + e.getMessage());
            log.error("[POSTPAID] Error calling connector url={} id={}", url, customerId, e);
            return null;
        }
    }

    @Override
    public OrganizationDomain retrieveOrganization(String customerId) {
        System.out.println("AWS_DEBUG - POSTPAID retrieveOrganization START - ID: " + customerId);
        String url = baseUrl + path + "?customerid=" + customerId;
        System.out.println("AWS_DEBUG - POSTPAID Organization Calling URL: " + url);
        log.info("[POSTPAID] Calling real postpaid connector for organization URL={} customerId={}", url, customerId);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String authHeader = createBasicAuthHeader();
            headers.set("Authorization", authHeader);
            
            System.out.println("AWS_DEBUG - POSTPAID Organization Authorization Header: " + authHeader);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            System.out.println("AWS_DEBUG - POSTPAID Organization Making HTTP call with Basic Auth");
            ResponseEntity<String> resp = restTemplate632.exchange(url, HttpMethod.GET, entity, String.class);
            System.out.println("AWS_DEBUG - POSTPAID Organization HTTP Response Status: " + (resp != null && resp.getStatusCode() != null ? resp.getStatusCode() : "NULL"));
            
            if (resp == null || resp.getStatusCode() == null || !resp.getStatusCode().is2xxSuccessful()) {
                System.out.println("AWS_DEBUG - POSTPAID Organization Non-2xx response for ID: " + customerId);
                log.warn("[POSTPAID] Non-2xx response url={} status={}", url, (resp != null ? resp.getStatusCode() : null));
                return null;
            }
            
            String body = resp.getBody();
            if (body == null || body.isBlank()) {
                System.out.println("AWS_DEBUG - POSTPAID Organization Empty response body for ID: " + customerId);
                log.info("[POSTPAID] Empty response body");
                return null;
            }

            System.out.println("AWS_DEBUG - POSTPAID Organization Response body length: " + body.length());
            JsonNode root = mapper.readTree(body);
            JsonNode customer = root.path("customer");
            
            if (customer.isMissingNode()) {
                System.out.println("AWS_DEBUG - POSTPAID Organization No customer node found for ID: " + customerId);
                log.info("[POSTPAID] No customer node found in response");
                return null;
            }
            
            String customerType = customer.path("type").asText(null);
            System.out.println("AWS_DEBUG - POSTPAID Organization Customer type: " + customerType);
            
            if (!"Organization".equals(customerType)) {
                System.out.println("AWS_DEBUG - POSTPAID Organization Customer type is not Organization: " + customerType);
                log.info("[POSTPAID] Customer type is not Organization: {}", customerType);
                return null;
            }

            OrganizationDomain out = new OrganizationDomain();
            out.setId(customerId);
            String name = firstText(customer, "legalName", "name", "formattedName", "fullName");
            if (name != null) {
                out.setName(name);
                System.out.println("AWS_DEBUG - POSTPAID Organization Found name: " + name + " for ID: " + customerId);
                log.info("[POSTPAID] Found name: {}", name);
            } else {
                System.out.println("AWS_DEBUG - POSTPAID Organization No name found for ID: " + customerId);
                log.info("[POSTPAID] No name found in response");
            }
            
            System.out.println("AWS_DEBUG - POSTPAID retrieveOrganization SUCCESS - ID: " + customerId);
            return out;
            
        } catch (Exception e) {
            System.out.println("AWS_DEBUG - POSTPAID Organization Error calling connector for ID: " + customerId + " - Error: " + e.getMessage());
            log.error("[POSTPAID] Error calling connector for organization url={} id={}", url, customerId, e);
            return null;
        }
    }

    private String createBasicAuthHeader() {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.UTF_8));
        String base64Auth = new String(encodedAuth);
        return "Basic " + base64Auth;
    }

    private String firstText(JsonNode node, String... keys) {
        for (String k : keys) {
            JsonNode v = node.path(k);
            if (v != null && v.isTextual() && !v.asText().isBlank()) {
                return v.asText();
            }
        }
        return null;
    }
}