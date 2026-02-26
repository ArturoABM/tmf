package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

/**
 * Port interface for querying party information.
 * Defines the contract for retrieving individual and organization party data
 * as part of the hexagonal architecture input boundary.
 */
public interface PartyQueryPort {

    /**
     * Retrieves an individual party by ID and optional segment filter.
     *
     * @param id      the individual identifier
     * @param segment optional segment filter parameter
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividual(String id, String segment);

    /**
     * Retrieves an organization party by ID and optional segment filter.
     *
     * @param id      the organization identifier
     * @param segment optional segment filter parameter
     * @return the organization domain object, or null if not found
     */
    OrganizationDomain retrieveOrganization(String id, String segment);

    /**
     * Retrieves an individual party by phone number (MSISDN) and optional segment filter.
     *
     * @param msisdn  the mobile station international subscriber directory number (phone number)
     * @param segment optional segment filter parameter
     * @return the individual domain object, or null if not found
     */
    IndividualDomain retrieveIndividualByMsisdn(String msisdn, String segment);


    /**
     * Retrieve user from scim2 and userConnector
     *
     * @param id the id
     * @return the user cim 2
     */
     IndividualNewDomain retrieveUser(String id);

    /**
     * Delete user from scim2 and userConnector
     *
     * @param id the id
     * @return the user delete cim 2
     */
    IndividualNewDomain deleteUser(String id);

     /**
     * Create user in SCIAM2 and DB UserConnector
     *
     * @param id the id
     * @param individualRequest indivual data
     * @return the user connector delete
     */
    IndividualNewDomain createUser(String id, IndividualNewDomain individualRequest);

     /**
     * updateuser in SCIAM2 and DB UserConnector
     *
     * @param id the id
     * @param individualRequest indivual data
     * @return the user connector delete
     */
    IndividualNewDomain updateUser(String id, IndividualNewDomain individualRequest);

}
