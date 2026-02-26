package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;


/**
 * Use case implementation for party query operations.
 * Orchestrates retrieval of party information from prepaid and postpaid connectors
 * based on segment parameters. Implements fallback logic and error handling.
 */
@Slf4j
@Service("partyQueryUseCase")
@Primary
@RequiredArgsConstructor
public class PartyQueryUseCase implements PartyQueryPort {

    private final PostpaidConnectorPort postpaid;
    private final PrepaidConnectorPort prepaid;
    private final CustomSCIM2ConnectorPort customSCIM2;
    private final UserConnectorPort userConnector;

    @Override
    public IndividualDomain retrieveIndividual(String id, String segment) {
        log.info("[USE CASE] Looking for individual id={}, segment={}", id, segment);

        if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
        }

        String seg = normalize(segment);

        switch (seg) {
            case "POSTPAID":
                return postpaid.retrieveIndividual(id);
            case "PREPAID":
                return prepaid.retrieveIndividual(id);
            default:
                IndividualDomain p = postpaid.retrieveIndividual(id);
                if (p != null) {
                    return p;
                }
                return prepaid.retrieveIndividual(id);
        }
    }

    @Override
    public OrganizationDomain retrieveOrganization(String id, String fields) {
        log.info("[USE CASE] Looking for organization id={}, fields={}", id, fields);

        if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
        }

        String seg = normalize(fields);

        switch (seg) {
            case "POSTPAID":
                return postpaid.retrieveOrganization(id);
            case "PREPAID":
                return prepaid.retrieveOrganization(id);
            default:
                OrganizationDomain org = postpaid.retrieveOrganization(id);
                if (org != null) {
                    return org;
                }
                return prepaid.retrieveOrganization(id);
        }
    }

    private String normalize(String segment) {
        if (segment == null) return "BOTH";
        String s = segment.trim().toUpperCase();
        if (s.isEmpty()) return "BOTH";
        if (s.equals("POSTPAID") || s.equals("PREPAID")) return s;
        return "BOTH";
    }

    @Override
    public IndividualDomain retrieveIndividualByMsisdn(String msisdn, String segment) {
        log.info("[USE CASE] Looking for individual by msisdn={}, segment={}", msisdn, segment);

        if (msisdn == null || msisdn.isBlank()) {
            log.warn("[USE CASE] Blank msisdn -> returning null");
            return null;
        }

        String seg = normalize(segment);

        switch (seg) {
            case "POSTPAID":
                return postpaid.retrieveIndividualByCustomerdn(msisdn);
            case "PREPAID":
                return prepaid.retrieveIndividualByMdn(msisdn);
            default:
                IndividualDomain p = postpaid.retrieveIndividualByCustomerdn(msisdn);
                if (p != null) {
                    return p;
                }
                return prepaid.retrieveIndividualByMdn(msisdn);
        }
    }

  @Override
  public  IndividualNewDomain retrieveUser(String id){
        if (id == null || id.isBlank()) {
            log.warn("[USE CASE - retrieveUser] Blank id -> returning null");
            return null;
        }
          IndividualNewDomain individual = new IndividualNewDomain();
          UserSCIM2 userSCIM2;
          // TODO User UserConnector

            // TODO <VALIDAR CON ARQ> condicion para identificar si se invoca por id o por userName
            // 1. Busqueda en SCIM2
            if(id.length() > 30){
                userSCIM2 = customSCIM2.retrieveUserInfoById(id);
            }else{
                userSCIM2 = customSCIM2.retrieveUserInfoByName(id);
            }

            individual.setId(userSCIM2.getUserId());
            // No encontrdo en CIAM - user-connector.user.profile.birthDay
            individual.setBirthDate("");
            individual.setGivenName(userSCIM2.getFirstName());
            // no encontrado en CIAM - ciam.user.profileName
            individual.setPreferredGivenName("");
            individual.setFamilyName(userSCIM2.getLastName());
            individual.setFullName(userSCIM2.getFirstName() + " " + userSCIM2.getLastName());
            // no encontrado en CIAM - ciam.accountStatus
            individual.setStatus("");

            //TODO Foto de perfil
            //TODO set userConnector

          return individual;
          }

  @Override
  public IndividualNewDomain deleteUser(String id){
        if (id == null || id.isBlank()) {
            log.warn("[USE CASE - deleteUser] Blank id -> returning null");
            return null;
        }
    UserSCIM2Delete resp;
      if (id.length() < 30) {           
          resp = customSCIM2.deleteUserById(customSCIM2.retrieveUserInfoById(id).getUserId());
      } else {
          resp = customSCIM2.deleteUserById(id);
      }

      IndividualNewDomain individual = new IndividualNewDomain();
      if(resp != null && resp.getDeleted()){
         individual.setId(resp.getUserId());
         individual.setStatus("inactive");
      }
      return individual;
  }

  @Override
  public IndividualNewDomain createUser(String id, IndividualNewDomain individualRequest){
        if (id == null || id.isBlank()) {
                log.warn("[USE CASE - createUser] Blank id -> returning null");
                return null;
        }
    return null;
  }

  @Override
  public IndividualNewDomain updateUser(String id, IndividualNewDomain individualNewDomain){
         IndividualNewDomain response = null;
        if (id == null || id.isBlank()) {
            log.warn("[USE CASE - updateUser] Blank id -> returning null");
            return null;
        }
       
        UserSCIM2 requestCIM2 = individualToUserSCIM2(individualNewDomain, id);

        if(requestCIM2 != null){
           UserSCIM2 userCIM2reponse = customSCIM2.updateUserById(id, requestCIM2);
          
           if(userCIM2reponse != null){
               individualNewDomain.setId(userCIM2reponse.getUserId());
               individualNewDomain.setFullName(userCIM2reponse.getFirstName() + " " + userCIM2reponse.getLastName());
               response = individualNewDomain;
            }     
        } else{
          log.warn("[USE CASE - updateUserFromSCIM2] Invalid individual id");
        }
        return response;
  }

  private UserSCIM2 individualToUserSCIM2(IndividualNewDomain individual, String id){
          String email = null; 
          String phone = null;         
          String urlPhoto = null;   
          
          UserSCIM2 userSCIM2 = customSCIM2.retrieveUserInfoById(id);

          // Duda... Se puede hacer actualización por null o vacío?
          if(individual.getContactMedium() != null){
             for(ContactMediumDomain cm : individual.getContactMedium()){
                 if(cm.getType().equals("PhoneContactMedium")){
                    phone = cm.getPhoneNumber();
                 }
                 if(cm.getType().equals("EmailContactMedium")){
                    email = cm.getEmailAddress();
                 }
             }
          }

          if(individual.getPartyCharacteristic() != null){
             for(AbstractCharacteristicDomain ch: individual.getPartyCharacteristic()){
                if(ch.getName().equals("avatarPicture")){
                   urlPhoto = ((StringCharacteristicDomain)ch).getValue();
                }
             }
          }
          
          if(individual.getGivenName() != null){
             userSCIM2.setFirstName(individual.getGivenName());
          }
          if(individual.getFamilyName() != null){
            userSCIM2.setLastName(individual.getFamilyName());
          }
          if(phone != null){
             userSCIM2.setPhone(phone);
          }
          if(email != null){
            userSCIM2.setEmail(email);
          }
          if(urlPhoto!= null){
            userSCIM2.setUrlPhoto(urlPhoto);
          }        
             
          return userSCIM2;  
          }       

}
