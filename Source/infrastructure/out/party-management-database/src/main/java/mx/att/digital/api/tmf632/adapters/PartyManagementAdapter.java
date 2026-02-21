package mx.att.digital.api.tmf632.adapters;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.ports.out.PartyRepositoryPort;
import mx.att.digital.api.tmf632.services.ManagementPersistenceService;
import mx.att.digital.api.tmf632.services.ManagementValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * The Class TopUpAdapter.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class PartyManagementAdapter implements PartyRepositoryPort {
    /**
     * The validation service.
     */
    private final ManagementValidationService validationService;
    /**
     * The persistence service.
     */
    private final ManagementPersistenceService persistenceService;


    /**
     * The entity manager.
     */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * The top up cancel time.
     */
    /*
     * Aqui las variables de entorno que se ocupen
     * agregarlas como atributos de la clase
     * configurarlas en application que dependen de secrets o config maps
     */
    @Value("${external.topUp.cancel.time}")
    private String topUpCancelTime;

    @Override
    public IndividualDomain saveIndividual(IndividualDomain individual) {
        validationService.validateIndividual(individual);
        return persistenceService.persistIndividual(individual);
    }

    /**
     * Gets the order by update.
     *
     * @param id              the id
     * @param purchaseRequest the purchase request
     * @return the order by update
     */
    @Override
    public IndividualDomain getIndividualByUpdate(String id, IndividualDomain agreementRequest) {
        return persistenceService.getindividualByUpdate(id, agreementRequest);
    }

}
