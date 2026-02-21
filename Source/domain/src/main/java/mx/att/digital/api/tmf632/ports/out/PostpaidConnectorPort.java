package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

/**
 * Port interface for postpaid connector operations.
 * Defines the output boundary for retrieving party data from the postpaid system
 * in the hexagonal architecture.
 */
public interface PostpaidConnectorPort {

    /**
     * Retrieves an individual party from the postpaid system.
     *
     * @param id the individual identifier
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividual(String id);

    /**
     * Retrieves an organization party from the postpaid system.
     *
     * @param id the organization identifier
     * @return the organization domain object, or null if not found
     */
    OrganizationDomain retrieveOrganization(String id);

    /**
     * Retrieves an individual party from the postpaid system by phone number (customerdn).
     *
     * @param customerdn the customer directory number (phone number)
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividualByCustomerdn(String customerdn);
}
