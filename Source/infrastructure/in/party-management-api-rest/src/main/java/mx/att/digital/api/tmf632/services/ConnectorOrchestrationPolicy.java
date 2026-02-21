package mx.att.digital.api.tmf632.services;

import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolution policy per Reporte 632:
 * - Individual: query both; if prepaid valid -> use prepaid; else if pospaid valid -> use pospaid; else -> empty.
 * - Organization: query only pospaid; if valid organization -> use it; else -> empty.
 * This class is intentionally generic to avoid coupling with concrete domain classes.
 */
@Component
public class ConnectorOrchestrationPolicy {

    /**
     * Resolves the correct data source for individual queries.
     * Priority: prepaid wins, else pospaid, else empty.
     *
     * @param <T>     the type of the entity being resolved
     * @param prepaid the result from the prepaid connector
     * @param pospaid the result from the pospaid connector
     * @return the resolved optional entity, prioritizing prepaid over pospaid
     */
    public <T> Optional<T> resolveIndividual(Optional<T> prepaid, Optional<T> pospaid) {
    if (prepaid != null && prepaid.isPresent()) return prepaid;
    if (pospaid != null && pospaid.isPresent()) return pospaid;
    return Optional.empty();
  }

    /**
     * Resolves the correct data source for organization queries.
     * Only pospaid connector is considered for organizations.
     *
     * @param <T>     the type of the entity being resolved
     * @param pospaid the result from the pospaid connector
     * @return the resolved optional entity from pospaid, or empty if not present
     */
    public <T> Optional<T> resolveOrganization(Optional<T> pospaid) {
    if (pospaid != null && pospaid.isPresent()) return pospaid;
    return Optional.empty();
  }
}
