package mx.att.digital.api.tmf632.adapters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ResourceNotFoundException;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNew;
import mx.att.digital.api.tmf632.models.IndividualRequest;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * REST controller for TMF632 Party Management API endpoints.
 * Provides endpoints to retrieve individual and organization party information
 * following the TM Forum TMF632 specification.
 */
@Slf4j
@RestController
@RequestMapping("/partyManagement/v5")
@RequiredArgsConstructor
public class PartyController {

  private final PartyQueryPort queryPort;
  private final PartyResponseAdapter responseAdapter;

    /**
     * Retrieves an individual party by phone number (MSISDN).
     * This endpoint must be declared BEFORE the generic /{id} endpoint
     * to avoid path conflicts where "customer" would be interpreted as an ID.
     *
     * @param msisdn the mobile station international subscriber directory number (phone number)
     * @return response entity containing the individual party data
     * @throws ResourceNotFoundException if the individual is not found
     */
    @GetMapping("/individual/customer")
    public ResponseEntity<?> getIndividualByMsisdn(@RequestParam String msisdn) {
      log.info("[CONTROLLER] 📥 GET /individual/customer?msisdn={}", msisdn);
      IndividualDomain out = queryPort.retrieveIndividualByMsisdn(msisdn, null);
      if (out == null) {
          log.info("[CONTROLLER] ❌ Individual not found for msisdn: {}", msisdn);
          throw new ResourceNotFoundException("Individual not found for msisdn: " + msisdn);
      }
      log.info("[CONTROLLER] ✅ Individual found for msisdn: {}, customerId: {}", msisdn, out.getId());
      Individual dto = responseAdapter.toIndividualDto(out, null, true);
      return ResponseEntity.ok(dto);
    }

    /**
     * Retrieves an organization party by ID.
     *
     * @param id the organization party identifier
     * @return response entity containing the organization party data
     * @throws ResourceNotFoundException if the organization is not found
     */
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

    /**
     * Retrieves an individual party by ID.
     *
     * @param id the individual party identifier
     * @param role app from is calling
     * @return response entity containing the individual party data
     * @throws ResourceNotFoundException if the individual is not found
     */
  @GetMapping("/individual/{id}")
  public ResponseEntity<?> getIndividualNew(@PathVariable String id, @RequestParam String role) {
    log.info("[CONTROLLER] 📥 GET /individual/{}", id);
    log.info("[CONTROLLER] 🔍 PartyQueryPort class: {}", queryPort.getClass().getName());
    log.info("[CONTROLLER] 🔍 PartyQueryPort toString: {}", queryPort);
    log.info("[CONTROLLER] 🔍 PartyQueryPort package: {}", queryPort.getClass().getPackage());
    log.info("[CONTROLLER] ✅ INITIALIZED - PartyQueryPort: {}",
              queryPort != null ? queryPort.getClass().getSimpleName() : "NULL");

      UserCIM2 userCIM2 = queryPort.retrieveUserFromSCIM2(id);

      if (userCIM2 == null) {
          log.info("[CONTROLLER] ❌ Individual not found: {}", id);
          throw new ResourceNotFoundException("Individual not found: " + id);
      }
      log.info("[CONTROLLER] ✅ IndividualCIM2 found: {}", id);
      
      UserConnector userConn = queryPort.retrieveUserByIdFromConnector(id);
        if (userConn == null) {
        } else {
            log.info("[CONTROLLER] ✅ IndividualConnectorfound: {}", id);
        }

        IndividualNew dto = responseAdapter.toIndividualDto(userCIM2, userConn);

      return ResponseEntity.ok(dto);
  }

    /**
     * Delete individual response entity.
     *
     * @param id the id
     * @param role app from is calling
     * @return the response entity
     */
    @DeleteMapping("/individual/{id}")
  public ResponseEntity<?> deleteIndividual(@PathVariable String id, @RequestParam String role) {
    log.info("[CONTROLLER] 📥 DELETE /individual/{}", id);
    log.info("[CONTROLLER] 🔍 PartyQueryPort class: {}", queryPort.getClass().getName());
    log.info("[CONTROLLER] 🔍 PartyQueryPort toString: {}", queryPort);
    log.info("[CONTROLLER] 🔍 PartyQueryPort package: {}", queryPort.getClass().getPackage());
    log.info("[CONTROLLER] ✅ INITIALIZED - PartyQueryPort: {}",
                                   queryPort != null ? queryPort.getClass().getSimpleName() : "NULL");

      UserDeleteCIM2 userCIM2 = queryPort.deleteUserFromSCIM2(id);
      if (userCIM2 == null) {
          log.info("[CONTROLLER] ❌ Individual not found: {}", id);
          throw new ResourceNotFoundException("Individual not found: " + id);
      }

      UserConnectorDelete userConn = queryPort.deleteUserByIdFromConnector(userCIM2.userId());
      
      log.info("[CONTROLLER] ✅ IndividualCIM2 delete: {}", id);

        if (userConn == null) {
        } else {
            log.info("[CONTROLLER] ✅ IndividualConnector delete: {}", id);
        }

        IndividualNew dto = responseAdapter.toIndividualDto(userCIM2);

      return ResponseEntity.ok(dto);
  }

    /**
     * Create individual response entity.
     *
     * @param individual the individual
     * @param role app from is calling
     * @return the response entity
     */
    @PostMapping("/individual")
  public ResponseEntity<?> createIndividual(@RequestBody IndividualRequest individual, @RequestParam String role) {
    log.info("[CONTROLLER] 📥 CREATE /individual/{}", individual);
    log.info("[CONTROLLER] 🔍 PartyQueryPort class: {}", queryPort.getClass().getName());
    log.info("[CONTROLLER] 🔍 PartyQueryPort toString: {}", queryPort);
    log.info("[CONTROLLER] 🔍 PartyQueryPort package: {}", queryPort.getClass().getPackage());
    log.info("[CONTROLLER] ✅ INITIALIZED - PartyQueryPort: {}",
                                   queryPort != null ? queryPort.getClass().getSimpleName() : "NULL");


      // TODO MOCK
         individual.setFullName(individual.getGivenName() + " " + individual.getFamilyName());     
         individual.setStatus("active");                        
         individual.setId("0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8");
         individual.setHref("/partyManagement/v5/individual/0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8");
      return ResponseEntity.ok(individual);
  }

    /**
     * Update individual response entity.
     *
     * @param id the id
     * @param role app from is calling
     * @param individual the individual
     * @return the response entity
     */
    @PatchMapping("/individual/{id}")
  public ResponseEntity<?> updateIndividual(@PathVariable String id, @RequestParam String role, 
                                            @RequestBody IndividualRequest individual) {
    log.info("[CONTROLLER] 📥 UPDATE /individual/{}", id);
    log.info("[CONTROLLER] 🔍 PartyQueryPort class: {}", queryPort.getClass().getName());
    log.info("[CONTROLLER] 🔍 PartyQueryPort toString: {}", queryPort);
    log.info("[CONTROLLER] 🔍 PartyQueryPort package: {}", queryPort.getClass().getPackage());
    log.info("[CONTROLLER] ✅ INITIALIZED - PartyQueryPort: {}",
                                   queryPort != null ? queryPort.getClass().getSimpleName() : "NULL");

      // TODO MOCK
         individual.setFullName(individual.getGivenName() + " " + individual.getFamilyName());     
         individual.setStatus("active");                        
         individual.setId(id);
         individual.setHref("/partyManagement/v5/individual/" + id);
      return ResponseEntity.ok(individual);
  }

}