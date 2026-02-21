package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;

/**
 * Port interface for party service operations.
 * Defines the contract for creating and managing party entities
 * as part of the hexagonal architecture input boundary.
 */
public interface PartyServicePort {

    /**
     * Creates a new individual party.
     *
     * @param individualDomain the individual domain object to create
     * @return the created individual domain object
     */
    IndividualDomain createIndividual(IndividualDomain individualDomain);

}
