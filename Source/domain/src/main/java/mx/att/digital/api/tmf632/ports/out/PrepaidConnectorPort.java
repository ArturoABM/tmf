package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

/**
 * Port interface for prepaid connector operations.
 * Defines the output boundary for retrieving party data from the prepaid system
 * in the hexagonal architecture.
 */
public interface PrepaidConnectorPort {

    /**
     * Retrieves an individual party from the prepaid system.
     *
     * @param id the individual identifier
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividual(String id);

    /**
     * Retrieves an organization party from the prepaid system.
     *
     * @param id the organization identifier
     * @return the organization domain object, or null if not found
     */
    OrganizationDomain retrieveOrganization(String id);

    /**
     * Retrieves an individual party from the prepaid system by phone number (mdn).
     *
     * @param mdn the mobile directory number (phone number)
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividualByMdn(String mdn);
}
