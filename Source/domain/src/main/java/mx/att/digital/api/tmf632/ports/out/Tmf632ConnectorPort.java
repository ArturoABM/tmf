package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

/**
 * Port interface for TMF632-compliant connector operations.
 * Defines the output boundary for retrieving party data from TMF632-compatible
 * systems in the hexagonal architecture.
 */
public interface Tmf632ConnectorPort {
    /**
     * Retrieves an individual party from a TMF632-compliant system.
     *
     * @param id the individual identifier
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividual(String id);

    /**
     * Retrieves an organization party from a TMF632-compliant system.
     *
     * @param id the organization identifier
     * @return the organization domain object, or null if not found
     */
    OrganizationDomain retrieveOrganization(String id);
}