package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

public interface Tmf632ConnectorPort {
    IndividualDomain retrieveIndividual(String id);
    OrganizationDomain retrieveOrganization(String id);
}