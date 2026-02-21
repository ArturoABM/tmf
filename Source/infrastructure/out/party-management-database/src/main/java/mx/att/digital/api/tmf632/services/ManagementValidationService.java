package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.springframework.stereotype.Service;

/**
 * The Class ManagementValidationService.
 */
@Service
@RequiredArgsConstructor
public class ManagementValidationService {
    /**
     * Validate agreement.
     *
     * @param individual the agreement
     */
    public void validateIndividual(IndividualDomain individual) {
		// Implement validation logic here
		if (individual == null) {
			throw new IllegalArgumentException("Individual cannot be null");
		}
		if (individual.getGender() == null || individual.getGender().isEmpty()) {
			throw new IllegalArgumentException("Individual gender cannot be null or empty");
		}
		// Add more validation rules as needed ...
	}

}
