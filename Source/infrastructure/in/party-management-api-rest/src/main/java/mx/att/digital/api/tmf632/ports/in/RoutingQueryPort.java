package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

public interface RoutingQueryPort {
    IndividualDomain retrieveIndividual(String id);
    OrganizationDomain retrieveOrganization(String id);
}