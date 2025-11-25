package mx.att.digital.api.tmf632.adapters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@RestController
@RequestMapping("/partyManagement/v5")
@RequiredArgsConstructor
public class PartyController {

  private final PartyQueryPort queryPort;
  private final PartyResponseAdapter responseAdapter;

  @GetMapping("/individual/{id}")
  public ResponseEntity<?> getIndividual(@PathVariable String id) {
    log.info("[CONTROLLER] 📥 GET /individual/{}", id);
    log.info("[CONTROLLER] 🔍 PartyQueryPort class: {}", queryPort.getClass().getName());
    log.info("[CONTROLLER] 🔍 PartyQueryPort toString: {}", queryPort);
    log.info("[CONTROLLER] 🔍 PartyQueryPort package: {}", queryPort.getClass().getPackage());
    log.info("[CONTROLLER] ✅ INITIALIZED - PartyQueryPort: {}", 
              queryPort != null ? queryPort.getClass().getSimpleName() : "NULL");
      
      IndividualDomain out = queryPort.retrieveIndividual(id, null);
      if (out == null) {
          log.info("[CONTROLLER] ❌ Individual not found: {}", id);
          throw new ResourceNotFoundException("Individual not found: " + id);
      }
      log.info("[CONTROLLER] ✅ Individual found: {}", id);
      Individual dto = responseAdapter.toIndividualDto(out, null);
      return ResponseEntity.ok(dto);
  }

  @GetMapping("/organization/{id}")
  public ResponseEntity<?> getOrganization(@PathVariable String id) {
      log.info("[CONTROLLER] 📥 GET /organization/{}", id);
      OrganizationDomain out = queryPort.retrieveOrganization(id, null);
      if (out == null) {
          log.info("[CONTROLLER] ❌ Organization not found: {}", id);
          throw new ResourceNotFoundException("Organization not found: " + id);
      }
      log.info("[CONTROLLER] ✅ Organization found: {}", id);
      Organization dto = responseAdapter.toOrganizationDto(out, null);
      return ResponseEntity.ok(dto);
  }
}