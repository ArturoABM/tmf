package mx.att.digital.api.tmf632.services;

import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Resolution policy per Reporte 632:
 * - Individual: query both; if prepaid valid -> use prepaid; else if pospaid valid -> use pospaid; else -> empty.
 * - Organization: query only pospaid; if valid organization -> use it; else -> empty.
 * This class is intentionally generic to avoid coupling with concrete domain classes.
 */
@Component
public class ConnectorOrchestrationPolicy {

  /** Individual: prepaid wins, else pospaid, else empty. */
  public <T> Optional<T> resolveIndividual(Optional<T> prepaid, Optional<T> pospaid) {
    if (prepaid != null && prepaid.isPresent()) return prepaid;
    if (pospaid != null && pospaid.isPresent()) return pospaid;
    return Optional.empty();
  }

  /** Organization: only pospaid considered. */
  public <T> Optional<T> resolveOrganization(Optional<T> pospaid) {
    if (pospaid != null && pospaid.isPresent()) return pospaid;
    return Optional.empty();
  }
}
