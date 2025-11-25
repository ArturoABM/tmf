package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Iterator;
import java.util.Map;

@Slf4j
@Component
public class CustomerPrepaidConnectorClient implements PrepaidConnectorPort {

  private final RestTemplate restTemplate;
  
  @Value("${tmf632.customer-prepaid.base-url}")
  private String baseUrl;

  @Value("${tmf632.customer-prepaid.path}")
  private String path;

  @Value("${tmf632.customer-prepaid.username}")
  private String username;

  @Value("${tmf632.customer-prepaid.password}")
  private String password;

  public CustomerPrepaidConnectorClient(@Qualifier("restTemplate632") RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
    System.out.println("AWS_DEBUG - CustomerPrepaidConnectorClient initialized with RestTemplate: " + (restTemplate != null ? "OK" : "NULL"));
    
    // Log de credenciales para debug
    String authString = username + ":" + password;
    String base64Auth = Base64.getEncoder().encodeToString(authString.getBytes());
    System.out.println("AWS_DEBUG - PREPAID Credentials configured:");
    System.out.println("AWS_DEBUG - PREPAID Username: " + username);
    System.out.println("AWS_DEBUG - PREPAID Password: " + (password != null ? "***" + password.substring(Math.max(0, password.length() - 2)) : "NULL"));
    System.out.println("AWS_DEBUG - PREPAID Base64 Auth: " + base64Auth);
    System.out.println("AWS_DEBUG - PREPAID Full URL: " + baseUrl + path);
  }

  @PostConstruct
  public void debugConfiguration() {
      System.out.println("=== AWS DEBUG - PREPAID CONNECTOR CONFIGURATION ===");
      System.out.println("AWS_DEBUG - PREPAID Base URL: " + baseUrl);
      System.out.println("AWS_DEBUG - PREPAID Path: " + path);
      System.out.println("AWS_DEBUG - PREPAID Username: " + username);
      System.out.println("AWS_DEBUG - PREPAID Password configured: " + (password != null ? "YES" : "NO"));
      System.out.println("AWS_DEBUG - PREPAID RestTemplate: " + (restTemplate != null ? "INJECTED" : "NULL"));
      
      // Verificar SSL
      try {
          System.out.println("AWS_DEBUG - PREPAID TrustStore: " + System.getProperty("javax.net.ssl.trustStore"));
          System.out.println("AWS_DEBUG - PREPAID Java Version: " + System.getProperty("java.version"));
      } catch (Exception e) {
          System.out.println("AWS_DEBUG - PREPAID SSL Info Error: " + e.getMessage());
      }
      System.out.println("===================================================");
  }

  // Setters para tests
  public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
  public void setPath(String path) { this.path = path; }
  public void setUsername(String username) { this.username = username; }
  public void setPassword(String password) { this.password = password; }
  public void setRestTemplate(RestTemplate restTemplate) { 
    // Para tests
  }

  @Override
  public IndividualDomain retrieveIndividual(String id) {
    System.out.println("AWS_DEBUG - PREPAID retrieveIndividual START - ID: " + id);
    log.info("[PREPAID] Calling real prepaid connector for individual: {}", id);
    
    IndividualDomain out = new IndividualDomain();
    trySet(out, "setId", String.class, id);

    if (isBlank(baseUrl) || isBlank(path)) {
      System.out.println("AWS_DEBUG - PREPAID Missing configuration - baseUrl: " + baseUrl + ", path: " + path);
      log.warn("[PREPAID] Missing configuration - baseUrl: {}, path: {}", baseUrl, path);
      return out;
    }

    String objectId = buildObjectId(id);
    String url = baseUrl + path + "?objectId=" + objectId;
    System.out.println("AWS_DEBUG - PREPAID Calling URL: " + url);
    log.info("[PREPAID] Calling URL: {}", url);

    ResponseEntity<String> resp;
    try {
      System.out.println("AWS_DEBUG - PREPAID Making HTTP call to: " + url);
      resp = restTemplate.getForEntity(url, String.class);
      System.out.println("AWS_DEBUG - PREPAID HTTP Response Status: " + (resp != null ? resp.getStatusCode() : "NULL"));
    } catch (Exception e) {
      System.out.println("AWS_DEBUG - PREPAID HTTP Call FAILED - ID: " + id + " - Error: " + e.getMessage());
      throw new ConnectorRequestException("CONNECTOR_ERROR", "Prepaid connector call failed", e);
    }

    if (resp == null || !resp.getStatusCode().is2xxSuccessful()) {
      System.out.println("AWS_DEBUG - PREPAID Non-2xx Response - Status: " + (resp != null ? resp.getStatusCode() : "NULL"));
      throw new ConnectorRequestException("CONNECTOR_ERROR", "Non-2xx from prepaid connector", null);
    }

    String body = resp.getBody();
    if (body == null || body.isBlank()) {
      System.out.println("AWS_DEBUG - PREPAID Empty response body for ID: " + id);
      log.info("[PREPAID] Empty response body");
      return out;
    }

    System.out.println("AWS_DEBUG - PREPAID Response body length: " + (body != null ? body.length() : 0));
    
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonNode root = mapper.readTree(body);
      JsonNode node = root.path("customer").isMissingNode() ? root : root.path("customer");
      
      String name = pickNameByOrder(node);
      if (!isBlank(name)) {
        trySet(out, "setName", String.class, name);
        System.out.println("AWS_DEBUG - PREPAID Found name: " + name + " for ID: " + id);
        log.info("[PREPAID] Found name: {}", name);
      } else {
        System.out.println("AWS_DEBUG - PREPAID No name found in response for ID: " + id);
      }
      
      System.out.println("AWS_DEBUG - PREPAID retrieveIndividual SUCCESS - ID: " + id);
      return out;

    } catch (Exception ex) {
      System.out.println("AWS_DEBUG - PREPAID JSON parsing error for ID: " + id + " - Error: " + ex.getMessage());
      log.info("[PREPAID] JSON parsing error, returning empty object");
      return out;
    }
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id) {
    System.out.println("AWS_DEBUG - PREPAID retrieveOrganization START - ID: " + id);
    log.info("[PREPAID] Calling real prepaid connector for organization: {}", id);
    
    OrganizationDomain out = new OrganizationDomain();
    trySet(out, "setId", String.class, id);

    if (isBlank(baseUrl) || isBlank(path)) {
      System.out.println("AWS_DEBUG - PREPAID Organization Missing configuration - baseUrl: " + baseUrl + ", path: " + path);
      log.warn("[PREPAID] Missing configuration - baseUrl: {}, path: {}", baseUrl, path);
      return out;
    }

    String objectId = buildObjectId(id);
    String url = baseUrl + path + "?objectId=" + objectId;
    System.out.println("AWS_DEBUG - PREPAID Organization Calling URL: " + url);
    log.info("[PREPAID] Calling URL for organization: {}", url);

    ResponseEntity<String> resp;
    try {
      System.out.println("AWS_DEBUG - PREPAID Organization Making HTTP call to: " + url);
      resp = restTemplate.getForEntity(url, String.class);
      System.out.println("AWS_DEBUG - PREPAID Organization HTTP Response Status: " + (resp != null ? resp.getStatusCode() : "NULL"));
    } catch (Exception e) {
      System.out.println("AWS_DEBUG - PREPAID Organization HTTP Call FAILED - ID: " + id + " - Error: " + e.getMessage());
      log.error("[PREPAID] Error calling prepaid connector for organization id: {}", id, e);
      return out;
    }

    if (resp == null || !resp.getStatusCode().is2xxSuccessful()) {
      System.out.println("AWS_DEBUG - PREPAID Organization Non-2xx Response - Status: " + (resp != null ? resp.getStatusCode() : "NULL"));
      log.warn("[PREPAID] Non-2xx response for organization: {}", resp != null ? resp.getStatusCode() : "null");
      return out;
    }

    String body = resp.getBody();
    if (body == null || body.isBlank()) {
      System.out.println("AWS_DEBUG - PREPAID Organization Empty response body for ID: " + id);
      log.info("[PREPAID] Empty response body for organization");
      return out;
    }

    System.out.println("AWS_DEBUG - PREPAID Organization Response body length: " + (body != null ? body.length() : 0));
    
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonNode root = mapper.readTree(body);
      JsonNode node = root.path("customer").isMissingNode() ? root : root.path("customer");
      
      // Para organizations, buscar campos específicos
      String name = pickOrganizationName(node);
      if (!isBlank(name)) {
        trySet(out, "setName", String.class, name);
        System.out.println("AWS_DEBUG - PREPAID Organization Found name: " + name + " for ID: " + id);
        log.info("[PREPAID] Found organization name: {}", name);
      } else {
        System.out.println("AWS_DEBUG - PREPAID Organization No name found in response for ID: " + id);
      }
      
      // Intentar establecer otros campos de organization si están disponibles
      String status = pickFieldValue(node, "status", "estatus", "state");
      if (!isBlank(status)) {
        trySet(out, "setStatus", String.class, status);
        System.out.println("AWS_DEBUG - PREPAID Organization Found status: " + status + " for ID: " + id);
      }
      
      System.out.println("AWS_DEBUG - PREPAID retrieveOrganization SUCCESS - ID: " + id);
      return out;

    } catch (Exception ex) {
      System.out.println("AWS_DEBUG - PREPAID Organization JSON parsing error for ID: " + id + " - Error: " + ex.getMessage());
      log.info("[PREPAID] JSON parsing error for organization, returning empty object");
      return out;
    }
  }

  private String pickNameByOrder(JsonNode node) {
    if (node == null || !node.isObject()) return null;
    JsonNode exact = node.get("name");
    if (exact != null && exact.isTextual() && !exact.asText().isBlank()) {
      return exact.asText();
    }
    Iterator<Map.Entry<String, JsonNode>> it = node.fields();
    while (it.hasNext()) {
      Map.Entry<String, JsonNode> e = it.next();
      String key = e.getKey();
      JsonNode val = e.getValue();
      if (key != null && key.toLowerCase().contains("name") && val != null && val.isTextual() && !val.asText().isBlank()) {
        return val.asText();
      }
    }
    return null;
  }

  private String pickOrganizationName(JsonNode node) {
    if (node == null || !node.isObject()) return null;
    
    // Prioridad de campos para organizations
    String[] nameFields = {"legalName", "businessName", "companyName", "name", "organizationName", "enterpriseName"};
    
    for (String field : nameFields) {
      JsonNode value = node.get(field);
      if (value != null && value.isTextual() && !value.asText().isBlank()) {
        return value.asText();
      }
    }
    
    // Fallback: buscar cualquier campo que contenga "name"
    return pickNameByOrder(node);
  }

  private String pickFieldValue(JsonNode node, String... fieldNames) {
    if (node == null || !node.isObject()) return null;
    
    for (String field : fieldNames) {
      JsonNode value = node.get(field);
      if (value != null && value.isTextual() && !value.asText().isBlank()) {
        return value.asText();
      }
    }
    return null;
  }

  public String buildObjectId(String id) {
    if (id == null) return null;
    if (id.indexOf('-') >= 0 || id.indexOf(':') >= 0) return id;

    boolean digits = true;
    for (int i = 0; i < id.length(); i++) {
      if (!Character.isDigit(id.charAt(i))) { digits = false; break; }
    }
    if (!digits) return id;

    char d1 = id.length() >= 1 ? id.charAt(0) : '0';
    char d2 = id.length() >= 2 ? id.charAt(1) : '0';
    char d3 = id.length() >= 3 ? id.charAt(2) : '0';
    String rest = id.length() > 3 ? id.substring(3) : "0";
    return d1 + "-" + d2 + "-" + d3 + "-" + rest;
  }

  public String normalizeId(String id) {
    if (id == null) return null;
    return id.replace(':', '-');
  }

  private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

  private static void trySet(Object target, String method, Class<?> type, Object value) {
    try {
      var m = target.getClass().getMethod(method, type);
      m.invoke(target, value);
    } catch (Throwable ignore) { }
  }
}