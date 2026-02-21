package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyQueryUseCaseSegmentTest {

  @Mock PostpaidConnectorPort postpaid;
  @Mock PrepaidConnectorPort  prepaid;

  @InjectMocks PartyQueryUseCase useCase;

  // --- Variantes POSTPAID ---
  @Test
  void segment_postpaid_lowercase() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", "postpaid");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }

  @Test
  void segment_postpaid_uppercase() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", "POSTPAID");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }

  @Test
  void segment_postpaid_with_spaces() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", " PostPaid ");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }

  // --- Default BOTH (invalid/blank/null) ---

  @Test
  void segment_default_both_invalid_value() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", "unknown");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }

  @Test
  void segment_default_both_blank() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", " ");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }

  @Test
  void segment_default_both_null() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(new IndividualDomain("ID", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("ID", null);
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("ID");
    verifyNoInteractions(prepaid);
  }
}
