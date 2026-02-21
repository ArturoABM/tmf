package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

/**
 * Port interface for routing party queries to the appropriate segment.
 * Defines the input boundary for retrieving party data with automatic
 * routing logic in the hexagonal architecture.
 */
public interface RoutingQueryPort {
    /**
     * Retrieves an individual party with automatic segment routing.
     *
     * @param id the individual identifier
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividual(String id);

    /**
     * Retrieves an organization party with automatic segment routing.
     *
     * @param id the organization identifier
     * @return the organization domain object, or null if not found
     */
    OrganizationDomain retrieveOrganization(String id);
}