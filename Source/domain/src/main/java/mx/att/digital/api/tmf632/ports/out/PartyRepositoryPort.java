package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.IndividualDomain;

public interface PartyRepositoryPort {
	IndividualDomain saveIndividual(IndividualDomain agreement);
	IndividualDomain getIndividualByUpdate(String id, IndividualDomain agreementRequest);
}
