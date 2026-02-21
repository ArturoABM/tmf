package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.errors.GlobalExceptionHandler;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PartyControllerTest {

  @Mock PartyQueryPort queryPort;
  @Mock PartyResponseAdapter responseAdapter;
  MockMvc mvc;

  @BeforeEach
  void setup(){
    mvc = MockMvcBuilders
            .standaloneSetup(new PartyController(queryPort, responseAdapter))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void individual_ok() throws Exception {
    when(queryPort.retrieveIndividual(eq("123"), isNull())).thenReturn(new IndividualDomain());
    Individual dto = new Individual();
    dto.setId("123");
    when(responseAdapter.toIndividualDto(any(IndividualDomain.class), isNull())).thenReturn(dto);

    mvc.perform(get("/partyManagement/v5/individual/123"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$.id").value("123"));
  }

  @Test
  void organization_not_found() throws Exception {
    when(queryPort.retrieveOrganization(eq("ACME"), isNull())).thenReturn(null);

    mvc.perform(get("/partyManagement/v5/organization/ACME"))
       .andExpect(status().isNotFound())
       .andExpect(jsonPath("$.code").value("notFound"));
  }

  // Tests for getIndividualByMsisdn

  @Test
  void individualByMsisdn_ok() throws Exception {
    IndividualDomain domain = new IndividualDomain();
    domain.setId("186180009");
    domain.setName("Test User");

    when(queryPort.retrieveIndividualByMsisdn(eq("5510500794"), isNull())).thenReturn(domain);

    Individual dto = new Individual();
    dto.setId("186180009");
    dto.setName("Test User");

    when(responseAdapter.toIndividualDto(any(IndividualDomain.class), isNull(), eq(true))).thenReturn(dto);

    mvc.perform(get("/partyManagement/v5/individual/customer")
           .param("msisdn", "5510500794"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$.id").value("186180009"))
       .andExpect(jsonPath("$.name").value("Test User"));
  }

  @Test
  void individualByMsisdn_notFound() throws Exception {
    when(queryPort.retrieveIndividualByMsisdn(eq("9999999999"), isNull())).thenReturn(null);

    mvc.perform(get("/partyManagement/v5/individual/customer")
           .param("msisdn", "9999999999"))
       .andExpect(status().isNotFound())
       .andExpect(jsonPath("$.code").value("notFound"));
  }

  @Test
  void individualByMsisdn_prepaidFound() throws Exception {
    IndividualDomain domain = new IndividualDomain();
    domain.setId("0-1-5-1203");
    domain.setName("John Doe");

    when(queryPort.retrieveIndividualByMsisdn(eq("5624864455"), isNull())).thenReturn(domain);

    Individual dto = new Individual();
    dto.setId("0-1-5-1203");
    dto.setName("John Doe");

    when(responseAdapter.toIndividualDto(any(IndividualDomain.class), isNull(), eq(true))).thenReturn(dto);

    mvc.perform(get("/partyManagement/v5/individual/customer")
           .param("msisdn", "5624864455"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$.id").value("0-1-5-1203"))
       .andExpect(jsonPath("$.name").value("John Doe"));
  }
}
