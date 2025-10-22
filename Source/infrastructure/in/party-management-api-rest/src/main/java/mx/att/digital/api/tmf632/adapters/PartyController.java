package mx.att.digital.api.tmf632.adapters;

import lombok.RequiredArgsConstructor;
import mx.att.digital.api.tmf632.errors.ResourceNotFoundException;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partyManagement/v5")
@RequiredArgsConstructor
public class PartyController {

  private final PartyQueryPort queryPort;
  private final PartyResponseAdapter responseAdapter;

  @GetMapping("/individual/{id}")
  public ResponseEntity<?> getIndividual(@PathVariable String id) {
    IndividualDomain out = queryPort.retrieveIndividual(id, null);
    if (out == null) throw new ResourceNotFoundException("Individual not found: " + id);
    Individual dto = responseAdapter.toIndividualDto(out, null);
    return ResponseEntity.ok(dto);
  }

  @GetMapping("/organization/{id}")
  public ResponseEntity<?> getOrganization(@PathVariable String id) {
    OrganizationDomain out = queryPort.retrieveOrganization(id, null);
    if (out == null) throw new ResourceNotFoundException("Organization not found: " + id);
    Organization dto = responseAdapter.toOrganizationDto(out, null);
    return ResponseEntity.ok(dto);
  }
}
