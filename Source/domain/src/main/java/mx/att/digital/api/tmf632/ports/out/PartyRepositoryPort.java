package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;

/**
 * Port interface for party repository operations.
 * Defines the output boundary for persisting and retrieving party data
 * in the hexagonal architecture.
 */
public interface PartyRepositoryPort {

    /**
     * Saves an individual party to the repository.
     *
     * @param agreement the individual domain object to save
     * @return the saved individual domain object
     */
    IndividualDomain saveIndividual(IndividualDomain agreement);

    /**
     * Retrieves and updates an individual party by ID.
     *
     * @param id               the individual identifier
     * @param agreementRequest the updated individual data
     * @return the updated individual domain object
     */
    IndividualDomain getIndividualByUpdate(String id, IndividualDomain agreementRequest);
}
