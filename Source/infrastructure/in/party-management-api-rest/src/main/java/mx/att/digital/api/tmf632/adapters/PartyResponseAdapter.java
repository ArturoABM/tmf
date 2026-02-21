package mx.att.digital.api.tmf632.adapters;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.*;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for transforming domain models into TMF632 API response DTOs.
 * Handles enrichment with TMF-compliant metadata, schemas, external references,
 * and business logic for characteristic derivation.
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


    /**
     * To individual dto individual new.
     *
     * @param userSCIM2     the user scim 2
     * @param userConnector the user connector
     * @return the individual new
     */
    public IndividualNew toIndividualDto(UserCIM2 userSCIM2, UserConnector userConnector) {

          IndividualNew dto = new IndividualNew();
          ContactMedium contactMed;
          PartyCharacteristic characteristic;
          MediumCharacteristic mediumCharacteristic;
          ValidFor validFor;
          Consent consent;
          Contact contact;
          List<ContactMedium> contactMedium = new ArrayList<>();
          List<PartyCharacteristic> partyCharacteristics = new ArrayList<>();

          // ID y HREF - siempre presentes
          dto.setId(userSCIM2.userId());
          dto.setHref("/partyManagement/v5/individual/" + userSCIM2.userId());

          // Campos TMF obligatorios - siempre presentes
          dto.setType("Individual");
          dto.setBaseType("Party");
          dto.setSchemaLocation(INDIVIDUAL_SCHEMA);

          //TODO validar con Mike Barroso - ciam.accountStatus
          dto.setStatus(userSCIM2.isAdmin());
        
          //................ UserConnector ..................
          // TODO dto.setBirthDate(userConnector.);  
          
          /************* partyCharacteristic ***********/
          partyCharacteristics = new ArrayList<>();
          if(userConnector.interestedTAGs() != null){
             characteristic = new PartyCharacteristic();
             characteristic.setType("StringArrayCharacteristic");
             characteristic.setValueType("array");
             characteristic.setName("interestingItem");
             characteristic.setValue(userConnector.interestedTAGs());
             partyCharacteristics.add(characteristic);
          }

          if(userConnector.consents() != null){
             characteristic = new PartyCharacteristic();
             characteristic.setType("ObjectArrayCharacteristic");
             characteristic.setValueType("array");
             characteristic.setName("consents");
             List<Consent> consentValues = new ArrayList<>();
             for(ConsentUserConnector item: userConnector.consents()){
                 consent =  new Consent();
                 consent.setConsentId(item.consentId());
                 consent.setConsentType(item.consentType());
                 consent.setStatus(item.status());
                 consent.setCreatedAt(item.createdAt());
                 consent.setUpdatedAt(item.updatedAt());
                 consentValues.add(consent);
             }
             characteristic.setValue(consentValues);
             partyCharacteristics.add(characteristic);
          }

          if(userConnector.contacts() != null){
            characteristic = new PartyCharacteristic();
            characteristic.setType("ObjectArrayCharacteristic");
            characteristic.setValueType("array");
            characteristic.setName("contacts");
            List<Contact> contactValues = new ArrayList<>();
            for(ContactUserConnector item: userConnector.contacts()){
                contact =  new Contact();
                contact.setAlias(item.alias());
                contact.setContactId(item.contactId());
                contact.setContactPhone(item.contactPhone());
                contact.setCreatedAt(item.createdAt());
                contact.setIsActive(item.isActive());
                contact.setUpdatedAt(item.updatedAt());
                contactValues.add(contact);
            }
            characteristic.setValue(contactValues);
            partyCharacteristics.add(characteristic);
          }

          dto.setPartyCharacteristic(partyCharacteristics);

          /************* contactMedium ***********/
          if(!userConnector.msisdn().isEmpty()){
                contactMed = new ContactMedium();
                contactMed.setType("PhoneContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerPhone");
                contactMed.setPhoneNumber(userConnector.msisdn());
                    
                contactMedium.add(contactMed);        
          }

          if(!userConnector.email().isEmpty()){
                contactMed = new ContactMedium();
                contactMed.setType("EmailContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerEmail");
                contactMed.setPhoneNumber(userConnector.email());

                contactMedium.add(contactMed);   
          }

          if(userConnector.addresses() != null){
            for(AddressUserConnector address: userConnector.addresses()){
                contactMed = new ContactMedium();
                contactMed.setType("GeographicAddressContactMedium");
                contactMed.setId(address.addressId());
                contactMed.setPreferred(true);
                contactMed.setMediumType("addressList");
                validFor = new ValidFor();
                validFor.setEndtDateTime(address.createdAt());
                contactMed.setValidFor(validFor);
                contactMed.setCity(address.state());
                contactMed.setPostCode(address.postalCode());
                contactMed.setStreet1(address.streetAndNumber());
                mediumCharacteristic = new MediumCharacteristic();
                mediumCharacteristic.setType("GeographicAddressMX");
                mediumCharacteristic.setNeighborhood(address.neighborhood());
                mediumCharacteristic.setMunicipality(address.municipality());
                mediumCharacteristic.setReference(address.reference());
                contactMed.setMediumCharacteristic(mediumCharacteristic);
                contactMedium.add(contactMed);
            } 
            dto.setContactMedium(contactMedium);
          }
          return dto;
  }

    /**
     * To individual dto individual new.
     *
     * @param userSCIM2 the user scim 2
     * @return the individual new
     */
    public IndividualNew toIndividualDto(UserDeleteCIM2 userSCIM2) {
          IndividualNew dto = new IndividualNew();
          dto.setId(userSCIM2.userId());
          dto.setStatus("inacive");
          return dto;
   }
}