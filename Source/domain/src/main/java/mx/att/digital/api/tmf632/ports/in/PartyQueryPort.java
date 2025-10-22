package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

public interface PartyQueryPort {
  IndividualDomain retrieveIndividual(String id, String segment);
  OrganizationDomain retrieveOrganization(String id, String segment);
}
