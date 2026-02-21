package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.services.ManagementPersistenceService;
import mx.att.digital.api.tmf632.services.ManagementValidationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * The type Party management adapter test.
 */
class PartyManagementAdapterTest {

    /**
     * Save individual delegates to persistence.
     */
    @Test
  void saveIndividual_delegates_to_persistence() {
    ManagementPersistenceService persistence = mock(ManagementPersistenceService.class);
    ManagementValidationService validation = mock(ManagementValidationService.class);

    // Constructor espera primero Validation y luego Persistence (por @RequiredArgsConstructor y orden de campos)
    PartyManagementAdapter adapter = new PartyManagementAdapter(validation, persistence);

    IndividualDomain toSave = new IndividualDomain();
    when(persistence.persistIndividual(any())).thenReturn(toSave);

    IndividualDomain out = adapter.saveIndividual(toSave);

    assertNotNull(out);
    verify(validation).validateIndividual(toSave);
    verify(persistence).persistIndividual(toSave);
  }

    /**
     * Gets individual by update delegates.
     */
    @Test
  void getIndividualByUpdate_delegates() {
    ManagementPersistenceService persistence = mock(ManagementPersistenceService.class);
    ManagementValidationService validation = mock(ManagementValidationService.class);
    PartyManagementAdapter adapter = new PartyManagementAdapter(validation, persistence);

    IndividualDomain req = new IndividualDomain();
    when(persistence.getindividualByUpdate("ID1", req)).thenReturn(req);

    IndividualDomain out = adapter.getIndividualByUpdate("ID1", req);
    assertNotNull(out);
    verify(persistence).getindividualByUpdate("ID1", req);
  }
}
