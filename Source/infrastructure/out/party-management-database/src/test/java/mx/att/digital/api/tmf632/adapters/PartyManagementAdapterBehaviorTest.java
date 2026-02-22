package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.services.ManagementPersistenceService;
import mx.att.digital.api.tmf632.services.ManagementValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * The type Party management adapter behavior test.
 */
@ExtendWith(MockitoExtension.class)
class PartyManagementAdapterBehaviorTest {

    /**
     * The Validation.
     */
    @Mock ManagementValidationService validation;
    /**
     * The Persistence.
     */
    @Mock ManagementPersistenceService persistence;

    /**
     * The Adapter.
     */
    @InjectMocks PartyManagementAdapter adapter;

    /**
     * Save individual calls validation then persistence.
     */
    @Test
  void saveIndividual_calls_validation_then_persistence() {
    IndividualDomain req = new IndividualDomain();
    // call
    adapter.saveIndividual(req);
    // verify: validate first, then persist (adapter delegates to persistIndividual)
    verify(validation).validateIndividual(req);
    verify(persistence).persistIndividual(req);
  }

    /**
     * Save individual when validation throws does not call persistence.
     */
    @Test
  void saveIndividual_when_validation_throws_does_not_call_persistence() {
    IndividualDomain bad = new IndividualDomain();
    doThrow(new IllegalArgumentException("invalid")).when(validation).validateIndividual(bad);

    assertThrows(IllegalArgumentException.class, () -> adapter.saveIndividual(bad));
    verify(validation).validateIndividual(bad);
    verify(persistence, never()).persistIndividual(any());
  }

    /**
     * Gets individual by update delegates.
     */
    @Test
  void getIndividualByUpdate_delegates() {
    IndividualDomain req = new IndividualDomain();
    when(persistence.getindividualByUpdate("ID1", req)).thenReturn(req);

    IndividualDomain out = adapter.getIndividualByUpdate("ID1", req);
    assertSame(req, out);
    verify(persistence).getindividualByUpdate("ID1", req);
    verifyNoInteractions(validation);
  }
}
