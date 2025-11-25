package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service("partyQueryUseCase")
@Primary
@RequiredArgsConstructor
public class PartyQueryUseCase implements PartyQueryPort {

  private final PrepaidConnectorPort prepaid;
  private final PostpaidConnectorPort postpaid;

  @Override
  public IndividualDomain retrieveIndividual(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid individual id");
      return null;
    }

    if ("prepaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveIndividual(id));
    }
    if ("postpaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveIndividual(id));
    }

    IndividualDomain pre = safeGet(() -> prepaid.retrieveIndividual(id));
    IndividualDomain pos = safeGet(() -> postpaid.retrieveIndividual(id));

    if (pre != null && pos == null) return pre;
    if (pre == null && pos != null) return pos;
    if (pre != null && pos != null) return pre; // prepaid wins
    return null;
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid organization id");
      return null;
    }

    if ("prepaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveOrganization(id));
    }
    if ("postpaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveOrganization(id));
    }

    OrganizationDomain pre = safeGet(() -> prepaid.retrieveOrganization(id));
    OrganizationDomain pos = safeGet(() -> postpaid.retrieveOrganization(id));

    if (pre != null && pos == null) return pre;
    if (pre == null && pos != null) return pos;
    if (pre != null && pos != null) return pre; // prepaid wins
    return null;
  }

  private <T> T safeGet(SupplierWithException<T> supplier) {
    try {
      return supplier.get();
    } catch (Exception e) {
      log.warn("[USE CASE] Downstream error: {}", e.getMessage());
      return null;
    }
  }

  @FunctionalInterface
  private interface SupplierWithException<T> {
    T get() throws Exception;
  }
}