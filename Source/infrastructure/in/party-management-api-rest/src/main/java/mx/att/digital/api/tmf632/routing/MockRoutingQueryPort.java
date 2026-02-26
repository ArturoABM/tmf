package mx.att.digital.api.tmf632.routing;

import lombok.RequiredArgsConstructor;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Mock implementation of PartyQueryPort for testing purposes.
 * This service is only active when the "mock" profile is enabled.
 * Returns null values for all queries to simulate empty responses.
 */
@Service("mockRoutingQueryPort")
@Profile("mock")
@RequiredArgsConstructor
public class MockRoutingQueryPort implements PartyQueryPort {

    @Override
    public IndividualDomain retrieveIndividual(String id, String segment) {
        // mock simple: devolver null o un dummy si lo necesitas
        return null;
    }

    @Override
    public OrganizationDomain retrieveOrganization(String id, String fields) {
        return null;
    }

    @Override
    public IndividualDomain retrieveIndividualByMsisdn(String msisdn, String segment) {
        // mock simple: devolver null
        return null;
    }

    @Override
    public UserCIM2 retrieveUserFromSCIM2(String id) {
        return null;
    }

    @Override
    public UserDeleteCIM2 deleteUserFromSCIM2(String id){
        return null;
    }

    @Override
     public UserConnector retrieveUserByIdFromConnector(String id){
        return null;
     }

    @Override
    public UserConnectorDelete deleteUserByIdFromConnector(String id){
        return null;
    }
     
}
