package mx.att.digital.api.tmf632.adapters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.mappers.PartyMapper;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Adapter component for Party Management controller responses.
 * Transforms domain models into API response entities with appropriate HTTP status codes
 * based on business rules and entity states.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PartyManagementControllerAdapter {

    private final PartyMapper partyMapper;

    /**
     * Creates a ResponseEntity for an Individual based on domain data and status.
     * Returns 200 OK if status is "initialized" or "validated", otherwise returns 404 Not Found.
     *
     * @param individualDomain the individual domain object to transform
     * @return response entity with the individual API model or 404 status
     */
    public ResponseEntity<Individual> createResponseIndividual(IndividualDomain individualDomain) {
        log.info("Completed createResponseIndividual with data: {}", individualDomain);

        String status = (individualDomain != null && individualDomain.getStatus() != null)
                ? individualDomain.getStatus().getValue()
                : null;

        if ("initialized".equals(status) || "validated".equals(status)) {
            Individual api = partyMapper.toApi(individualDomain);
            return ResponseEntity.ok(api);
        }
        return ResponseEntity.notFound().build();
    }
}
