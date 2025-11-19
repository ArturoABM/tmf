package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerPrepaidConnectorClient implements PrepaidConnectorPort {

  // 🔐 RestTemplate ya configurado con truststore (RestTemplateConfig632)
  @Qualifier("restTemplate632")
  private final RestTemplate restTemplate;

  // ✅ Default: pre-prod, override por property o env var
  @Value("${tmf632.customer-prepaid.base-url:${CUSTOMER_PREPAID_BASE_URL:https://coremgmtdev.pre-prod.mx.att.com/customer-prepaid-connector}}")
  private String baseUrl;

  @Value("${tmf632.customer-prepaid.path:/v1/customer}")
  private String path;

  @Value("${tmf632.customer-prepaid.username:${CUSTOMER_PREPAID_USERNAME:admin}}")
  private String username;

  @Value("${tmf632.customer-prepaid.password:${CUSTOMER_PREPAID_PASSWORD:admin123}}")
  private String password;

  @Override
  public IndividualDomain retrieveIndividual(String id) {
    JsonNode customer = fetchCustomerNode(id);
    if (customer == null) {
      log.info("[PREPAID] No customer found for id={}", id);
      return null;
    }
    IndividualDomain ind = new IndividualDomain();
    try {
      String objectId = customer.path("objectId").asText(id);
      String fullName = customer.path("fullName")
          .asText(customer.path("name").asText(objectId));
      setString(ind, "id", objectId);
      setString(ind, "name", fullName);
    } catch (Exception e) {
      log.debug("[PREPAID] Error mapping IndividualDomain", e);
    }
    return ind;
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id) {
    log.info("[PREPAID] retrieveOrganization called for id={}, but prepaid connector has no organization payload", id);
    return null;
  }

  /**
   * Llama al conector prepaid usando RestTemplate + BasicAuth.
   */
  private JsonNode fetchCustomerNode(String id) {
    String url = baseUrl + path + "?objectId=" + id;

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setBasicAuth(username, password);
      headers.setAccept(List.of(MediaType.APPLICATION_JSON));

      HttpEntity<Void> entity = new HttpEntity<>(headers);

      log.info("[PREPAID] Calling connector URL={} user={}", url, username);

      ResponseEntity<JsonNode> response = restTemplate.exchange(
          url,
          HttpMethod.GET,
          entity,
          JsonNode.class
      );

      JsonNode root = response.getBody();
      if (root == null) {
        return null;
      }
      // Si el JSON viene con wrapper "customer", lo usamos; si no, root completo
      return root.path("customer").isMissingNode() ? root : root.path("customer");

    } catch (Exception ex) {
      log.error("[PREPAID] Error calling connector for id={} url={}", id, url, ex);
      String requestInfo = "GET " + url;
      throw new ConnectorRequestException("Error calling prepaid connector", requestInfo, ex);
    }
  }

  private static void setString(Object target, String fieldName, String value) {
    if (value == null) return;
    try {
      target.getClass()
          .getMethod("set" + capitalize(fieldName), String.class)
          .invoke(target, value);
    } catch (NoSuchMethodException e) {
      try {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
      } catch (Exception ignored) {
      }
    } catch (Exception ignored) {
    }
  }

  private static String capitalize(String name) {
    if (name == null || name.isEmpty()) return name;
    return Character.toUpperCase(name.charAt(0)) + name.substring(1);
  }
}
