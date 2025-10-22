package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartyQueryUseCase implements PartyQueryPort {

  private final PostpaidConnectorPort postpaid;
  private final PrepaidConnectorPort prepaid;

  // --- Improvements: normalization + fallback helpers ---
  private enum Segment { POSTPAID, PREPAID, BOTH }

  private Segment normalize(String segment) {
    if (segment == null || segment.isBlank()) return Segment.BOTH;
    switch (segment.trim().toLowerCase()) {
      case "postpaid": return Segment.POSTPAID;
      case "prepaid":  return Segment.PREPAID;
      default:         return Segment.BOTH;
    }
  }

  private static <T> T safeGet(Supplier<T> s) {
    try { return s.get(); } catch (RuntimeException ex) { return null; }
  }

  private static <T> T firstNonNull(Supplier<T> primary, Supplier<T> fallback) {
    T v = safeGet(primary);
    return v != null ? v : safeGet(fallback);
  }
  // ------------------------------------------------------

  @Override
  public IndividualDomain retrieveIndividual(String id, String segment) {
    if (id == null || id.isBlank()) return null; // guard clause
    switch (normalize(segment)) {
      case POSTPAID:
        return postpaid.retrieveIndividual(id);
      case PREPAID:
        return prepaid.retrieveIndividual(id);
      case BOTH:
      default:
        return firstNonNull(() -> postpaid.retrieveIndividual(id),
                            () -> prepaid.retrieveIndividual(id));
    }
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id, String segment) {
    if (id == null || id.isBlank()) return null; // guard clause
    switch (normalize(segment)) {
      case POSTPAID:
        return postpaid.retrieveOrganization(id);
      case PREPAID:
        return prepaid.retrieveOrganization(id);
      case BOTH:
      default:
        return firstNonNull(() -> postpaid.retrieveOrganization(id),
                            () -> prepaid.retrieveOrganization(id));
    }
  }
}
