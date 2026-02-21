package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;

/**
 * Port interface for querying party information.
 * Defines the contract for retrieving individual and organization party data
 * as part of the hexagonal architecture input boundary.
 */
public interface PartyQueryPort {

  /**
   * Retrieves an individual party by ID and optional segment filter.
   *
   * @param id the individual identifier
   * @param segment optional segment filter parameter
   * @return the individual domain object, or null if not found
   */
  IndividualDomain retrieveIndividual(String id, String segment);

  /**
   * Retrieves an organization party by ID and optional segment filter.
   *
   * @param id the organization identifier
   * @param segment optional segment filter parameter
   * @return the organization domain object, or null if not found
   */
  OrganizationDomain retrieveOrganization(String id, String segment);

  /**
   * Retrieves an individual party by phone number (MSISDN) and optional segment filter.
   *
   * @param msisdn the mobile station international subscriber directory number (phone number)
   * @param segment optional segment filter parameter
   * @return the individual domain object, or null if not found
   */
  IndividualDomain retrieveIndividualByMsisdn(String msisdn, String segment);

  
    UserCIM2 retrieveUserFromSCIM2(String id);

    UserDeleteCIM2 deleteUserFromSCIM2(String id);

    UserConnector retrieveUserByIdFromConnector(String id);

    UserConnectorDelete deleteUserByIdFromConnector(String id);

}
