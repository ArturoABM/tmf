package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.springframework.stereotype.Service;

/**
 * The Class ManagementPersistenceService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ManagementPersistenceService {
    /**
     * Persist individual.
     *
     * @param individual the individual
     * @return the individual domain
     */
    public IndividualDomain persistIndividual(IndividualDomain individual) {
		return null;
	}

    /**
     * Gets the individual by update.
     *
     * @param id                the id
     * @param individualRequest the individual request
     * @return the individual by update
     */
    public IndividualDomain getindividualByUpdate(String id, IndividualDomain individualRequest) {
		return null;
	}

}