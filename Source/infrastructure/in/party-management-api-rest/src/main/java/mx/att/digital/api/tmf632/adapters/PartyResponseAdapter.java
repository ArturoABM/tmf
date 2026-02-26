package mx.att.digital.api.tmf632.adapters;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.*;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for transforming domain models into TMF632 API response DTOs.
 * Handles enrichment with TMF-compliant metadata, schemas, external references, and business logic for
 * characteristic derivation.
 */
@Slf4j
@Component
public class PartyResponseAdapter {

  private static final String INDIVIDUAL_SCHEMA = "https://schemas.company.com/tmf632/Individual";
  private static final String ORGANIZATION_SCHEMA = "https://schemas.company.com/tmf632/Organization";
  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  /**
   * Converts an Individual domain model to TMF632 API DTO.
   *
   * @param domain  the individual domain object
   * @param segment the segment identifier (prepaid/postpaid)
   * @return the individual API DTO, or null if domain is null
   */
  public Individual toIndividualDto(IndividualDomain domain, String segment) {
    return toIndividualDto(domain, segment, false);
  }

  /**
   * Converts an Individual domain model to TMF632 API DTO with optional isDefaultUser characteristic.
   *
   * @param domain             the individual domain object
   * @param segment            the segment identifier (prepaid/postpaid)
   * @param includeDefaultUser if true, adds random isDefaultUser characteristic
   * @return the individual API DTO, or null if domain is null
   */
  public Individual toIndividualDto(IndividualDomain domain, String segment, boolean includeDefaultUser) {
    if (domain == null) return null;

    Individual dto = new Individual();
    // ID y HREF - siempre presentes
    String id = domain.getId();
    dto.setId(id);
    dto.setHref("/partyManagement/v5/individual/" + id);

    // Campos TMF obligatorios - siempre presentes
    dto.setType("Individual");
    dto.setBaseType("Party");
    dto.setSchemaLocation(INDIVIDUAL_SCHEMA);

    // Campos básicos de Individual - SOLO si tienen valor
    String name = domain.getName();
    if (isNotBlank(name)) {
        dto.setName(name);
    }
    // Si name está vacío, NO llamar setName() para que sea null

    // Status - SOLO si tiene valor
    if (domain.getStatus() != null) {
        dto.setStatus(domain.getStatus().getValue());
    }

    // ContactMedium - siempre presente pero vacío si no hay datos
    dto.setContactMedium(new ArrayList<>());

    // Characteristic - platform y opcionalmente isDefaultUser
    List<Map<String, Object>> characteristics = new ArrayList<>();
    Map<String, Object> platformChar = new HashMap<>();
    platformChar.put("name", "platform");
    platformChar.put("value", derivePlatformFromId(id));
    characteristics.add(platformChar);

    // Add isDefaultUser if requested (temporary random until connector provides it)
    if (includeDefaultUser) {
      Map<String, Object> defaultUserChar = new HashMap<>();
      defaultUserChar.put("name", "isDefaultUser");
      defaultUserChar.put("value", String.valueOf(SECURE_RANDOM.nextBoolean()));
      characteristics.add(defaultUserChar);
    }

    dto.setCharacteristic(characteristics);

    // ExternalReference - siempre presente
    List<ExternalReference> externalRefs = buildExternalReferences(segment, id);
    dto.setExternalReference(externalRefs);

    return dto;
  }

  /**
   * Converts an Organization domain model to TMF632 API DTO.
   *
   * @param domain  the organization domain object
   * @param segment the segment identifier (prepaid/postpaid)
   * @return the organization API DTO, or null if domain is null
   */
  public Organization toOrganizationDto(OrganizationDomain domain, String segment) {
    if (domain == null) return null;
    
    Organization dto = new Organization();

    // ID y HREF - siempre presentes
    String id = domain.getId();
    dto.setId(id);
    dto.setHref("/partyManagement/v5/organization/" + id);

    // Campos TMF obligatorios - siempre presentes
    dto.setType("Organization");
    dto.setBaseType("Party");
    dto.setSchemaLocation(ORGANIZATION_SCHEMA);

    // Campos de Organization - SOLO si tienen valor
    String name = domain.getName();
    if (isNotBlank(name)) {
        dto.setName(name);
        dto.setTradingName(name);
    }

    // Status - NUNCA establecer para que sea siempre null
    // No llamar setStatus() bajo ninguna circunstancia

    // Campos booleanos - usar valor por defecto false
    dto.setIsLegalEntity(false);

    // ContactMedium - siempre presente pero vacío si no hay datos
    dto.setContactMedium(new ArrayList<>());
    
    // Characteristic - siempre presente pero vacío si no hay datos
    dto.setCharacteristic(new ArrayList<>());

    // ExistsDuring - siempre presente con valores por defecto
    Organization.TimePeriod existsDuring = new Organization.TimePeriod();
    existsDuring.setStartDateTime("2005-01-01T00:00:00Z");
    existsDuring.setEndDateTime("2040-01-01T00:00:00Z");
    dto.setExistsDuring(existsDuring);

    // ExternalReference - siempre presente
    List<ExternalReference> externalRefs = buildExternalReferences(segment, id);
    dto.setExternalReference(externalRefs);

    return dto;
  }

  /** 
   * @param segment the segment
   * @param id the id
   * @return List<ExternalReference>
   */
  private List<ExternalReference> buildExternalReferences(String segment, String id) {
    List<ExternalReference> refs = new ArrayList<>();
    ExternalReference extRef = new ExternalReference();
    
    String owner = "prepaid".equalsIgnoreCase(segment) ? "matrixx" : "amdocs";
    extRef.setExternalIdentifierType("partyId");
    extRef.setOwner(owner);
    
    if (isNotBlank(id)) {
      String externalId = "amdocs".equals(owner) ? "AMD-" + id : "MTX-" + id;
      extRef.setId(externalId);
    }
    
    refs.add(extRef);
    return refs;
  }

  /** 
   * @param id the id
   * @return String
   */
  @SuppressWarnings("unused")
  private String derivePlatformFromId(String id) {
    if (id == null) return "postpaid";
    return (id.length() % 2 == 0) ? "prepaid" : "postpaid";
  }

  /** 
   * @param s the s
   * @return boolean
   */
  // ELIMINADOS todos los métodos de helper problemáticos, Los tests no deberían depender de métodos internos privados
  private static boolean isNotBlank(String s) {
    return s != null && !s.trim().isEmpty();
  }


  /**
   * Individual tmf 632 to individual domain individual new domain.
   *
   * @param individualTMF632 tmf632Request
   * @return IndividualNewDomain individual new domain
   */
  public IndividualNewDomain individualTMF632toIndividualDomain(IndividualTMF632 individualTMF632) {
           PartyDomainUtil util = new PartyDomainUtil(individualTMF632);
           return util.individualReqToIndividualNewDomain();
  }


  /**
   * Individual domain to individual tmf 632 individual tmf 632.
   *
   * @param domain the domain
   * @return IndividualTMF632 individual tmf 632
   */
  public IndividualTMF632 individualDomainToIndividualTMF632(IndividualNewDomain domain){
           PartyIndividualUtil util = new PartyIndividualUtil(domain);
           return util.individualNewDomainToIndividualRequest();
    }



}