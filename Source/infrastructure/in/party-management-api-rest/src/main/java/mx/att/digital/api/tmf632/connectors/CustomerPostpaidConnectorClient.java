package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerPostpaidConnectorClient implements PostpaidConnectorPort {

  // 🔐 Usamos el RestTemplate configurado con truststore (RestTemplateConfig632)
  @Qualifier("restTemplate632")
  private final RestTemplate restTemplate;

  // ✅ Defaults: pre-prod, sobrescribibles por properties o variables de entorno
  @Value("${tmf632.customer-postpaid.base-url:${CUSTOMER_POSTPAID_BASE_URL:https://coremgmtdev.pre-prod.mx.att.com/customer-pospaid-connector}}")
  private String baseUrl;

  @Value("${tmf632.customer-postpaid.path:/v1/customer}")
  private String path;

  @Value("${tmf632.customer-postpaid.username:${CUSTOMER_POSTPAID_USERNAME:ds}}")
  private String username;

  @Value("${tmf632.customer-postpaid.password:${CUSTOMER_POSTPAID_PASSWORD:Pa55w0rd123}}")
  private String password;

  @Override
  public IndividualDomain retrieveIndividual(String id) {
    JsonNode customer = fetchCustomerNode(id);
    if (customer == null) {
      log.info("[POSTPAID] No customer found for id={}", id);
      return null;
    }
    IndividualDomain ind = new IndividualDomain();
    try {
      String customerId = customer.path("customerId").asText(id);
      String fullName = customer.path("fullName")
          .asText(customer.path("name").asText(customerId));
      setString(ind, "id", customerId);
      setString(ind, "name", fullName);
    } catch (Exception e) {
      log.debug("[POSTPAID] Error mapping IndividualDomain", e);
    }
    return ind;
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id) {
    JsonNode customer = fetchCustomerNode(id);
    if (customer == null) {
      log.info("[POSTPAID] No organization customer for id={}", id);
      return null;
    }
    JsonNode orgNode = customer.path("organization");
    if (orgNode.isMissingNode() || orgNode.isNull()) {
      log.info("[POSTPAID] Customer {} has no organization block", id);
      return null;
    }
    OrganizationDomain org = new OrganizationDomain();
    try {
      String orgId = orgNode.path("organizationId").asText(id);
      String name = orgNode.path("name").asText("N/A");
      setString(org, "id", orgId);
      setString(org, "name", name);
      setString(org, "status", "active");
      setBoolean(org, "isLegalEntity", true);
    } catch (Exception e) {
      log.debug("[POSTPAID] Error mapping OrganizationDomain", e);
    }
    return org;
  }

  private JsonNode fetchCustomerNode(String id) {
    String url = baseUrl + path + "?customerid=" + id;
    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setBasicAuth(username, password);
      headers.setAccept(List.of(MediaType.APPLICATION_JSON));

      HttpEntity<Void> entity = new HttpEntity<>(headers);

      log.info("[POSTPAID] Calling connector URL={} user={}", url, username);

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
      return root.path("customer").isMissingNode() ? root : root.path("customer");

    } catch (Exception ex) {
      log.error("[POSTPAID] Error calling connector for id={} url={}", id, url, ex);
      String requestInfo = "GET " + url;
      throw new ConnectorRequestException("Error calling postpaid connector", requestInfo, ex);
    }
  }

  private static void setString(Object target, String fieldName, String value) {
    if (value == null) return;
    try {
      target.getClass().getMethod("set" + capitalize(fieldName), String.class).invoke(target, value);
    } catch (NoSuchMethodException e) {
      try {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
      } catch (Exception ignored) {}
    } catch (Exception ignored) {}
  }

  private static void setBoolean(Object target, String fieldName, boolean value) {
    try {
      target.getClass().getMethod("set" + capitalize(fieldName), boolean.class).invoke(target, value);
    } catch (NoSuchMethodException e) {
      try {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(target, value);
      } catch (Exception ignored) {}
    } catch (Exception ignored) {}
  }

  private static String capitalize(String name) {
    if (name == null || name.isEmpty()) return name;
    return Character.toUpperCase(name.charAt(0)) + name.substring(1);
  }
}
