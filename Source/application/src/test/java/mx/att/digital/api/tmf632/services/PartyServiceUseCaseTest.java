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
class PartyServiceUseCaseTest {

  @Mock PostpaidConnectorPort postpaid;
  @Mock PrepaidConnectorPort  prepaid;

  @InjectMocks PartyServiceUseCase service;

  @Test
  void retrieveIndividual_postpaid_only() {
    when(postpaid.retrieveIndividual("1")).thenReturn(new IndividualDomain("1", null, null, null, null, null, null, null));
    var out = service.retrieveIndividual("1", "postpaid");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("1");
    verify(prepaid, never()).retrieveIndividual(anyString());
  }

  @Test
  void retrieveIndividual_both_fallback_to_prepaid() {
    when(postpaid.retrieveIndividual("1")).thenReturn(null);
    when(prepaid.retrieveIndividual("1")).thenReturn(new IndividualDomain("1", null, null, null, null, null, null, null));
    var out = service.retrieveIndividual("1", "both");
    assertNotNull(out);
    verify(postpaid).retrieveIndividual("1");
    verify(prepaid).retrieveIndividual("1");
  }

  @Test
  void retrieveOrganization_prepaid_only() {
    when(prepaid.retrieveOrganization("AC")).thenReturn(new OrganizationDomain("AC", null, null, null, null, false));
    var out = service.retrieveOrganization("AC", "prepaid");
    assertNotNull(out);
    verify(prepaid).retrieveOrganization("AC");
    verify(postpaid, never()).retrieveOrganization(anyString());
  }

  @Test
  void retrieveIndividual_invalid_id_returns_null() {
    assertNull(service.retrieveIndividual(" ", "postpaid"));
    verifyNoInteractions(postpaid, prepaid);
  }
}
