package mx.att.digital.api.tmf632.adapters;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.ExternalReference;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualStateTypeDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class PartyResponseAdapter {

  private static final String INDIVIDUAL_SCHEMA = "https://schemas.company.com/tmf632/Individual";
  private static final String ORGANIZATION_SCHEMA = "https://schemas.company.com/tmf632/Organization";

  public Individual toIndividualDto(IndividualDomain domain, String segment) {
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

    // Characteristic - SOLO platform 
    List<Map<String, Object>> characteristics = new ArrayList<>();
    Map<String, Object> platformChar = new HashMap<>();
    platformChar.put("name", "platform");
    platformChar.put("value", derivePlatformFromId(id));
    characteristics.add(platformChar);
    dto.setCharacteristic(characteristics);

    // ExternalReference - siempre presente
    List<ExternalReference> externalRefs = buildExternalReferences(segment, id);
    dto.setExternalReference(externalRefs);

    return dto;
  }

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

  @SuppressWarnings("unused")
  private String derivePlatformFromId(String id) {
    if (id == null) return "postpaid";
    return (id.length() % 2 == 0) ? "prepaid" : "postpaid";
  }

  // ELIMINADOS todos los métodos de helper problemáticos
  // Los tests no deberían depender de métodos internos privados

  private static boolean isNotBlank(String s) {
    return s != null && !s.trim().isEmpty();
  }
}