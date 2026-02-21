package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * The type Party query use case test.
 */
public class PartyQueryUseCaseTest {

  private PrepaidConnectorPort prepaid;
  private PostpaidConnectorPort postpaid;
  private CustomSCIM2ConnectorPort customSCIM2;
  private UserConnectorPort userConn;

  private PartyQueryUseCase useCase;

    /**
     * Sets .
     */
    @BeforeEach
  void setup() {
    prepaid = mock(PrepaidConnectorPort.class);
    postpaid = mock(PostpaidConnectorPort.class);
    customSCIM2 = mock(CustomSCIM2ConnectorPort.class);
    userConn = mock(UserConnectorPort.class);
    
    useCase = new PartyQueryUseCase(prepaid, postpaid, customSCIM2, userConn);
  }

    /**
     * Individual only prepaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Individual: solo prepaid OK")
  void individual_only_prepaid() throws Exception {
    IndividualDomain pre = mock(IndividualDomain.class);
    when(prepaid.retrieveIndividual("A")).thenReturn(pre);
    when(postpaid.retrieveIndividual("A")).thenReturn(null);

    var result = useCase.retrieveIndividual("A", null);
    assertNotNull(result);
    assertEquals(pre, result);
  }

    /**
     * Individual only postpaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Individual: solo postpaid OK")
  void individual_only_postpaid() throws Exception {
    IndividualDomain pos = mock(IndividualDomain.class);
    when(prepaid.retrieveIndividual("A")).thenReturn(null);
    when(postpaid.retrieveIndividual("A")).thenReturn(pos);

    var result = useCase.retrieveIndividual("A", null);
    assertNotNull(result);
    assertEquals(pos, result);
  }

    /**
     * Individual both ok prepaid wins.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Individual: ambos OK → gana prepaid")
  void individual_both_ok_prepaid_wins() throws Exception {
    IndividualDomain pre = mock(IndividualDomain.class);
    IndividualDomain pos = mock(IndividualDomain.class);
    when(prepaid.retrieveIndividual("A")).thenReturn(pre);
    when(postpaid.retrieveIndividual("A")).thenReturn(pos);

    var result = useCase.retrieveIndividual("A", null);
    assertEquals(pre, result);
  }

    /**
     * Individual none ok.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Individual: ninguno OK → null (controlador debe responder 404)")
  void individual_none_ok() throws Exception {
    when(prepaid.retrieveIndividual("A")).thenReturn(null);
    when(postpaid.retrieveIndividual("A")).thenReturn(null);

    var result = useCase.retrieveIndividual("A", null);
    assertNull(result);
  }

    /**
     * Organization only prepaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Organization: solo prepaid OK")
  void organization_only_prepaid() throws Exception {
    OrganizationDomain pre = mock(OrganizationDomain.class);
    when(prepaid.retrieveOrganization("B")).thenReturn(pre);
    when(postpaid.retrieveOrganization("B")).thenReturn(null);

    var result = useCase.retrieveOrganization("B", null);
    assertNotNull(result);
    assertEquals(pre, result);
  }

    /**
     * Organization only postpaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Organization: solo postpaid OK")
  void organization_only_postpaid() throws Exception {
    OrganizationDomain pos = mock(OrganizationDomain.class);
    when(prepaid.retrieveOrganization("B")).thenReturn(null);
    when(postpaid.retrieveOrganization("B")).thenReturn(pos);

    var result = useCase.retrieveOrganization("B", null);
    assertNotNull(result);
    assertEquals(pos, result);
  }

    /**
     * Organization both ok prepaid wins.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Organization: ambos OK → gana prepaid")
  void organization_both_ok_prepaid_wins() throws Exception {
    OrganizationDomain pre = mock(OrganizationDomain.class);
    OrganizationDomain pos = mock(OrganizationDomain.class);
    when(prepaid.retrieveOrganization("B")).thenReturn(pre);
    when(postpaid.retrieveOrganization("B")).thenReturn(pos);

    var result = useCase.retrieveOrganization("B", null);
    assertEquals(pre, result);
  }

    /**
     * Organization none ok.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Organization: ninguno OK → null (controlador debe responder 404)")
  void organization_none_ok() throws Exception {
    when(prepaid.retrieveOrganization("B")).thenReturn(null);
    when(postpaid.retrieveOrganization("B")).thenReturn(null);

    var result = useCase.retrieveOrganization("B", null);
    assertNull(result);
  }

    /**
     * Forced segment prepaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Segment forzado: prepaid")
  void forced_segment_prepaid() throws Exception {
    IndividualDomain pre = mock(IndividualDomain.class);
    when(prepaid.retrieveIndividual("X")).thenReturn(pre);
    var result = useCase.retrieveIndividual("X", "prepaid");
    assertEquals(pre, result);
    verify(postpaid, never()).retrieveIndividual("X");
  }

    /**
     * Forced segment postpaid.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Segment forzado: postpaid")
  void forced_segment_postpaid() throws Exception {
    IndividualDomain pos = mock(IndividualDomain.class);
    when(postpaid.retrieveIndividual("X")).thenReturn(pos);
    var result = useCase.retrieveIndividual("X", "postpaid");
    assertEquals(pos, result);
    verify(prepaid, never()).retrieveIndividual("X");
  }

    /**
     * Invalid id.
     */
    @Test
  @DisplayName("ID inválido → null")
  void invalid_id() {
    var result = useCase.retrieveIndividual("", null);
    assertNull(result);
  }
}