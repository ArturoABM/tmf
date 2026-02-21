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

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

/**
 * The type Party service use case additional test.
 */
@ExtendWith(MockitoExtension.class)
class PartyServiceUseCaseAdditionalTest {

    /**
     * The Postpaid.
     */
    @Mock PostpaidConnectorPort postpaid;
    /**
     * The Prepaid.
     */
    @Mock PrepaidConnectorPort  prepaid;

    /**
     * The Service.
     */
    @InjectMocks PartyServiceUseCase service;

    /**
     * Retrieve organization both fallback to prepaid.
     */
    @Test
  void retrieveOrganization_both_fallback_to_prepaid() {
    when(postpaid.retrieveOrganization("AC")).thenReturn(null);
    OrganizationDomain org = new OrganizationDomain("AC", null, null, null, null, false);
    when(prepaid.retrieveOrganization("AC")).thenReturn(org);

    OrganizationDomain out = service.retrieveOrganization("AC", "both");
    assertSame(org, out);
    verify(postpaid).retrieveOrganization("AC");
    verify(prepaid).retrieveOrganization("AC");
  }

    /**
     * Retrieve organization blank id returns null.
     */
    @Test
  void retrieveOrganization_blank_id_returns_null() {
    assertNull(service.retrieveOrganization(" ", "postpaid"));
    verifyNoInteractions(postpaid, prepaid);
  }

    /**
     * Retrieve individual unknown segment behaves as both.
     */
    @Test
  void retrieveIndividual_unknown_segment_behaves_as_both() {
    when(postpaid.retrieveIndividual("ID")).thenReturn(null);
    IndividualDomain ind = new IndividualDomain("ID", null, null, null, null, null, null, null);
    when(prepaid.retrieveIndividual("ID")).thenReturn(ind);

    IndividualDomain out = service.retrieveIndividual("ID", "???");
    assertSame(ind, out);
    verify(postpaid).retrieveIndividual("ID");
    verify(prepaid).retrieveIndividual("ID");
  }
}
