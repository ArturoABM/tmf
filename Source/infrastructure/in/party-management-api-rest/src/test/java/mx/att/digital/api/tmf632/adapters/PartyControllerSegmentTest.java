package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.errors.GlobalExceptionHandler;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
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
class PartyControllerSegmentTest {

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
  void individual_postpaid_ok() throws Exception {
    when(queryPort.retrieveIndividual(eq("999"), isNull())).thenReturn(new IndividualDomain());
    Individual dto = new Individual();
    dto.setId("999");
    when(responseAdapter.toIndividualDto(any(IndividualDomain.class), isNull())).thenReturn(dto);

    mvc.perform(get("/partyManagement/v5/individual/999"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$.id").value("999"));
  }

  @Test
  void individual_not_found_404() throws Exception {
    when(queryPort.retrieveIndividual(eq("404"), isNull())).thenReturn(null);

    mvc.perform(get("/partyManagement/v5/individual/404"))
       .andExpect(status().isNotFound())
       .andExpect(jsonPath("$.code").value("notFound"));
  }

  @Test
  void organization_prepaid_ok() throws Exception {
    when(queryPort.retrieveOrganization(eq("AC"), isNull())).thenReturn(new OrganizationDomain());
    Organization dto = new Organization();
    dto.setId("AC");
    when(responseAdapter.toOrganizationDto(any(OrganizationDomain.class), isNull())).thenReturn(dto);

    mvc.perform(get("/partyManagement/v5/organization/AC"))
       .andExpect(status().isOk())
       .andExpect(jsonPath("$.id").value("AC"));
  }
}
