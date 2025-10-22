package mx.att.digital.api.tmf632.adapters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.mappers.PartyMapper;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PartyManagementControllerAdapter {

    private final PartyMapper partyMapper;

    /**
     * Construye la ResponseEntity para un Individual (modelo API) a partir del dominio.
     * - Si el status es "initialized" o "validated": 200 OK con el Individual API.
     * - En otro caso: 404 Not Found.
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
