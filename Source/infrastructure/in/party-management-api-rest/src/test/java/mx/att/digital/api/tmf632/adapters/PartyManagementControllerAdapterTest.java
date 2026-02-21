package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.mappers.PartyMapper;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualStateTypeDomain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * The type Party management controller adapter test.
 */
@ExtendWith(MockitoExtension.class)
class PartyManagementControllerAdapterTest {

  @Mock
  private PartyMapper partyMapper;

  private PartyManagementControllerAdapter adapter;

    /**
     * Sets up.
     */
    @BeforeEach
  void setUp() {
    adapter = new PartyManagementControllerAdapter(partyMapper);
  }

    /**
     * Create response individual with initialized status returns ok.
     */
    @Test
  void createResponseIndividual_withInitializedStatus_returnsOk() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(IndividualStateTypeDomain.INITIALIZED)
        .build();

    Individual individual = new Individual();
    when(partyMapper.toApi(any(IndividualDomain.class))).thenReturn(individual);

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
  }

    /**
     * Create response individual with validated status returns ok.
     */
    @Test
  void createResponseIndividual_withValidatedStatus_returnsOk() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(IndividualStateTypeDomain.VALIDATED)
        .build();

    Individual individual = new Individual();
    when(partyMapper.toApi(any(IndividualDomain.class))).thenReturn(individual);

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
  }

    /**
     * Create response individual with deceased status returns not found.
     */
    @Test
  void createResponseIndividual_withDeceasedStatus_returnsNotFound() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(IndividualStateTypeDomain.DECEASED)
        .build();

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

    /**
     * Create response individual with null status returns not found.
     */
    @Test
  void createResponseIndividual_withNullStatus_returnsNotFound() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(null)
        .build();

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

    /**
     * Create response individual with null domain returns not found.
     */
    @Test
  void createResponseIndividual_withNullDomain_returnsNotFound() {
    ResponseEntity<Individual> response = adapter.createResponseIndividual(null);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

    /**
     * Create response individual with initialized and mapper returns ok with body.
     */
    @Test
  void createResponseIndividual_withInitializedAndMapper_returnsOkWithBody() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(IndividualStateTypeDomain.INITIALIZED)
        .name("John Doe")
        .build();

    Individual individual = new Individual();
    individual.setName("John Doe");
    when(partyMapper.toApi(any(IndividualDomain.class))).thenReturn(individual);

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("John Doe", response.getBody().getName());
  }

    /**
     * Create response individual with validated and mapper returns ok with body.
     */
    @Test
  void createResponseIndividual_withValidatedAndMapper_returnsOkWithBody() {
    IndividualDomain domain = IndividualDomain.builder()
        .status(IndividualStateTypeDomain.VALIDATED)
        .name("Jane Doe")
        .build();

    Individual individual = new Individual();
    individual.setName("Jane Doe");
    when(partyMapper.toApi(any(IndividualDomain.class))).thenReturn(individual);

    ResponseEntity<Individual> response = adapter.createResponseIndividual(domain);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Jane Doe", response.getBody().getName());
  }
}
