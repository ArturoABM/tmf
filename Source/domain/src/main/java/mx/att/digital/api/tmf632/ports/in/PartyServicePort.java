package mx.att.digital.api.tmf632.ports.in;

import mx.att.digital.api.tmf632.models.IndividualDomain;

public interface PartyServicePort {
	
	IndividualDomain createIndividual (IndividualDomain individualDomain);

}
