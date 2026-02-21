package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyQueryUseCaseTest {

  @Mock PostpaidConnectorPort postpaid;
  @Mock PrepaidConnectorPort  prepaid;

  @InjectMocks PartyQueryUseCase useCase;

  @Test
  void retrieveIndividual_postpaid_only() {
    when(postpaid.retrieveIndividual("1")).thenReturn(new IndividualDomain("1", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("1", "postpaid");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("1");
    verify(prepaid, never()).retrieveIndividual(anyString());
  }

  @Test
  void retrieveIndividual_both_fallback_to_prepaid() {
    when(postpaid.retrieveIndividual("1")).thenReturn(null);
    when(prepaid.retrieveIndividual("1")).thenReturn(new IndividualDomain("1", null, null, null, null, null, null, null));
    var out = useCase.retrieveIndividual("1", "both");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("1");
    verify(prepaid).retrieveIndividual("1");
  }

  @Test
  void retrieveOrganization_prepaid_only() {
    when(prepaid.retrieveOrganization("AC")).thenReturn(new OrganizationDomain("AC", null, null, null, null, false));
    var out = useCase.retrieveOrganization("AC", "prepaid");
    assertNotNull(out);
    verify(prepaid).retrieveOrganization("AC");
    verify(postpaid, never()).retrieveOrganization(anyString());
  }

  @Test
  void retrieveIndividual_invalid_id_returns_null() {
    assertNull(useCase.retrieveIndividual(" ", "postpaid"));
    verifyNoInteractions(postpaid, prepaid);
  }

  // Tests for retrieveIndividualByMsisdn

  @Test
  void retrieveIndividualByMsisdn_postpaid_only() {
    when(postpaid.retrieveIndividualByCustomerdn("5510500794"))
        .thenReturn(new IndividualDomain("186180009", "Test User", null, null, null, null, null, null));
    var out = useCase.retrieveIndividualByMsisdn("5510500794", "postpaid");
    assertNotNull(out);
    verify(postpaid).retrieveIndividualByCustomerdn("5510500794");
    verify(prepaid, never()).retrieveIndividualByMdn(anyString());
  }

  @Test
  void retrieveIndividualByMsisdn_prepaid_only() {
    when(prepaid.retrieveIndividualByMdn("5624864455"))
        .thenReturn(new IndividualDomain("0-1-5-1203", "John Doe", null, null, null, null, null, null));
    var out = useCase.retrieveIndividualByMsisdn("5624864455", "prepaid");
    assertNotNull(out);
    verify(prepaid).retrieveIndividualByMdn("5624864455");
    verify(postpaid, never()).retrieveIndividualByCustomerdn(anyString());
  }

  @Test
  void retrieveIndividualByMsisdn_both_fallback_to_prepaid() {
    when(postpaid.retrieveIndividualByCustomerdn("5624864455")).thenReturn(null);
    when(prepaid.retrieveIndividualByMdn("5624864455"))
        .thenReturn(new IndividualDomain("0-1-5-1203", "John Doe", null, null, null, null, null, null));
    var out = useCase.retrieveIndividualByMsisdn("5624864455", "both");
    assertNotNull(out);
    verify(postpaid).retrieveIndividualByCustomerdn("5624864455");
    verify(prepaid).retrieveIndividualByMdn("5624864455");
  }

  @Test
  void retrieveIndividualByMsisdn_both_postpaid_found() {
    when(postpaid.retrieveIndividualByCustomerdn("5510500794"))
        .thenReturn(new IndividualDomain("186180009", "Test User", null, null, null, null, null, null));
    var out = useCase.retrieveIndividualByMsisdn("5510500794", null);
    assertNotNull(out);
    verify(postpaid).retrieveIndividualByCustomerdn("5510500794");
    verify(prepaid, never()).retrieveIndividualByMdn(anyString());
  }

  @Test
  void retrieveIndividualByMsisdn_invalid_msisdn_returns_null() {
    assertNull(useCase.retrieveIndividualByMsisdn(" ", "postpaid"));
    verifyNoInteractions(postpaid, prepaid);
  }

  @Test
  void retrieveIndividualByMsisdn_null_msisdn_returns_null() {
    assertNull(useCase.retrieveIndividualByMsisdn(null, "postpaid"));
    verifyNoInteractions(postpaid, prepaid);
  }

  @Test
  void retrieveIndividualByMsisdn_both_segments_not_found() {
    when(postpaid.retrieveIndividualByCustomerdn("5555555555")).thenReturn(null);
    when(prepaid.retrieveIndividualByMdn("5555555555")).thenReturn(null);
    var out = useCase.retrieveIndividualByMsisdn("5555555555", null);
    assertNull(out);
    verify(postpaid).retrieveIndividualByCustomerdn("5555555555");
    verify(prepaid).retrieveIndividualByMdn("5555555555");
  }
}
