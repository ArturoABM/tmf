package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

/**
 * Use case implementation for party service operations.
 * Orchestrates party retrieval across prepaid and postpaid connectors
 * with segment-based routing and fallback logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PartyServiceUseCase {

  private final PostpaidConnectorPort postpaid;
  private final PrepaidConnectorPort prepaid;

  private enum Segment {
      /**
       * Postpaid segment.
       */
      POSTPAID,
      /**
       * Prepaid segment.
       */
      PREPAID,
      /**
       * Both segment.
       */
      BOTH }

  private Segment normalize(String segment) {
    if (segment == null || segment.isBlank()) return Segment.BOTH;
    switch (segment.trim().toLowerCase()) {
      case "postpaid": return Segment.POSTPAID;
      case "prepaid":  return Segment.PREPAID;
      default:         return Segment.BOTH;
    }
  }

  private static <T> T safeGet(Supplier<T> s) {
    try {
      return s.get();
    } catch (RuntimeException ex) {
      log.error("[PARTY SERVICE] Error retrieving from connector", ex);
      return null;
    }
  }
  private static <T> T firstNonNull(Supplier<T> primary, Supplier<T> fallback) {
    T v = safeGet(primary);
    return v != null ? v : safeGet(fallback);
  }

    /**
     * Retrieves an individual party by ID and optional segment filter.
     *
     * @param id      the individual identifier
     * @param segment the segment filter (prepaid/postpaid/both)
     * @return the individual domain object, or null if not found
     */
    public IndividualDomain retrieveIndividual(String id, String segment) {
    if (id == null || id.isBlank()) return null;
    switch (normalize(segment)) {
      case POSTPAID: return postpaid.retrieveIndividual(id);
      case PREPAID:  return prepaid.retrieveIndividual(id);
      case BOTH:
      default:       return firstNonNull(() -> postpaid.retrieveIndividual(id),
                                        () -> prepaid.retrieveIndividual(id));
    }
  }

    /**
     * Retrieves an organization party by ID and optional segment filter.
     *
     * @param id      the organization identifier
     * @param segment the segment filter (prepaid/postpaid/both)
     * @return the organization domain object, or null if not found
     */
    public OrganizationDomain retrieveOrganization(String id, String segment) {
    if (id == null || id.isBlank()) return null;
    switch (normalize(segment)) {
      case POSTPAID: return postpaid.retrieveOrganization(id);
      case PREPAID:  return prepaid.retrieveOrganization(id);
      case BOTH:
      default:       return firstNonNull(() -> postpaid.retrieveOrganization(id),
                                        () -> prepaid.retrieveOrganization(id));
    }
  }
}
