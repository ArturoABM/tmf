package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.AddressUserConnector;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.ContactUserConnector;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.ProfileUserConnector;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.TMF629CustomRequest;
import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRequest;
import mx.att.digital.api.tmf632.models.UserConnectorResponse;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CIAMReference;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomCIAMAddUserRequest;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2GetResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.UserConnectorAddress.UserConnectorAdd;
import mx.att.digital.api.tmf632.models.UserConnectorAddress.UserConnectorAddressObj;
import mx.att.digital.api.tmf632.models.UserConnectorConsents.UserConnectorCons;
import mx.att.digital.api.tmf632.models.UserConnectorConsents.UserConnectorConsentsObj;
import mx.att.digital.api.tmf632.models.UserConnectorContacts.UserConnectorCont;
import mx.att.digital.api.tmf632.models.UserConnectorContacts.UserConnectorContactsObj;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.TMF629CustomerConnectorPort;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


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
    private final CustomSCIM2ConnectorPort customSCIM2Client;
    private final UserConnectorPort userConnectorClient;
    private final TMF629CustomerConnectorPort tmf629Port;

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

            // 1. Busqueda en SCIM2
            if(id.length() > 30){
                userSCIM2 = customSCIM2Client.retrieveUserInfoById(id);
            }else{
                userSCIM2 = customSCIM2Client.retrieveUserInfoByName(id);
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
          resp = customSCIM2Client.deleteUserById(customSCIM2Client.retrieveUserInfoById(id).getUserId());
      } else {
          resp = customSCIM2Client.deleteUserById(id);
      }

      IndividualNewDomain individual = new IndividualNewDomain();
      if(resp != null && resp.getDeleted()){
         individual.setId(resp.getUserId());
         individual.setStatus("inactive");
      }
      return individual;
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
           UserSCIM2 userCIM2reponse = customSCIM2Client.updateUserById(id, requestCIM2);
          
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

    private UserSCIM2 individualToUserSCIM2(IndividualNewDomain individual, String id) {
        UserSCIM2 scim = customSCIM2Client.retrieveUserInfoById(id);
        applyNames(individual, scim);
        applyContacts(individual.getContactMedium(), scim);
        applyPhoto(individual.getPartyCharacteristic(), scim);
        return scim;
    }

    private void applyNames(IndividualNewDomain ind, UserSCIM2 scim) {
        if (ind.getGivenName()   != null) {scim.setFirstName(ind.getGivenName());}
        if (ind.getFamilyName()  != null) {scim.setLastName(ind.getFamilyName());}
    }

    private void applyContacts(Collection<ContactMediumDomain> cms, UserSCIM2 scim) {
        if (cms == null) return;
        for (ContactMediumDomain cm : cms) {
            if(cm.getType().equals("PhoneContactMedium")) {
                scim.setPhone(cm.getPhoneNumber());
            }
            if(cm.getType().equals("EmailContactMedium")){
                scim.setEmail(cm.getEmailAddress());
            }
        }
    }

    private void applyPhoto(Collection<AbstractCharacteristicDomain> chars, UserSCIM2 scim) {
        if (chars == null) return;
        for (AbstractCharacteristicDomain ch : chars) {
            if ("avatarPicture".equals(ch.getName()) && ch instanceof StringCharacteristicDomain sc) {
                scim.setUrlPhoto(sc.getValue());
            }
        }
    }

    @Override
    public IndividualNewDomain createUser(String role, IndividualNewDomain request){
            
        IndividualNewDomain tmf632Response = request;
        //3.user-connector - Create in DB
        // Conditionals for characteristics(address, contacts, consents)
        if(request.getId() != null && !request.getId().isBlank()){
            
            // 3.2 - address
            List<AddressUserConnector> addresses = getAddressUser(request);
            if(addresses != null && !addresses.isEmpty()){
                UserConnectorAddressObj userConnectorAddressRequest = 
                                     new UserConnectorAddressObj(new UserConnectorAdd(request.getId(), addresses));
                UserConnectorResponse addressesUserResponse = 
                                      userConnectorClient.addAddressUser(userConnectorAddressRequest);
            }
            
            // 3.3 - consents
            List<ConsentUserConnector> consents = getConsentsUser(request);
            if(consents != null && !consents.isEmpty()){
                UserConnectorConsentsObj userConnectorConsentsRequest = 
                                    new UserConnectorConsentsObj(new UserConnectorCons(request.getId(), consents));
                UserConnectorResponse consentsUserResponse = 
                                      userConnectorClient.addConsentsUser(userConnectorConsentsRequest);
            }
            
            // 3.4 - contacts
            List<ContactUserConnector> lstContactsUser  = getContactsUser(request);
            if(lstContactsUser != null && !lstContactsUser.isEmpty()){
                UserConnectorContactsObj userConnectorContactsRequest = 
                                 new UserConnectorContactsObj(new UserConnectorCont(request.getId(), lstContactsUser));
                UserConnectorResponse contactsUserResponse = 
                                 userConnectorClient.addContactsUser(userConnectorContactsRequest);
            }
            
        } else {
            // 1.CIAM - creacion / rollback
            CustomCIAMAddUserRequest ciamRequest = getCIAMRequest(request);
            CustomSCIM2GetResponse ciamResponse = customSCIM2Client.addUser(ciamRequest);
            // 2.TMF629
            //List<TMF629CustomResponse> tmf629CustomResponses = 
            tmf629Port.addUser(getTMF629Request(request), ciamResponse.user().phone());
            
            //3.user-connector - Create in DB
            String now = OffsetDateTime.now().toString();
            ProfileUserConnector profile = new ProfileUserConnector(request.getBirthDate(),
                                                                   request.getPreferredGivenName());
            UserConnectorRequest userConnectorRequest = new UserConnectorRequest(
                new UserConnector(
                    ciamResponse.user().userId(), 
                    ciamRequest.user().phone(),
                    ciamRequest.user().email(), 
                    false,
                    new ArrayList<String>(),
                    false,
                    profile,
                    true,
                    now,
                    now,
                    getAddressUser(request), 
                    getConsentsUser(request),
                    getContactsUser(request)
                )
            );
            
            UserConnectorResponse userConnectorResponse = userConnectorClient.createUser(userConnectorRequest);
            tmf632Response.setId(ciamResponse.user().userId());
        }
        
        return tmf632Response;
    }

    

    private List<AddressUserConnector> getAddressUser(IndividualNewDomain request) {

        String now = OffsetDateTime.now().toString();

        return Optional.ofNullable(request.getContactMedium())
                .orElse(Collections.emptyList())
                .stream()
                .filter(cm -> "GeographicAddressContactMedium".equals(cm.getType()))
                .map(cm -> new AddressUserConnector(
                        cm.getId(),                                      // addressId
                        cm.getPostCode(),                                // postalCode
                        cm.getMediumCharacteristic() != null 
                            ? cm.getMediumCharacteristic().getNeighborhood()
                            : null,
                        cm.getCity(),                                    // state (modelo actual)
                        cm.getMediumCharacteristic() != null 
                            ? cm.getMediumCharacteristic().getMunicipality()
                            : null,
                        cm.getStreet1(),                                  // streetAndNumber
                        cm.getMediumCharacteristic() != null 
                            ? cm.getMediumCharacteristic().getReference()
                            : null,
                        Boolean.TRUE,                                     // isActive
                        now,
                        now
                ))
                .toList();
    }

    private List<ConsentUserConnector> getConsentsUser(IndividualNewDomain request) {

        OffsetDateTime now = OffsetDateTime.now();

        return Optional.ofNullable(request.getPartyCharacteristic())
                .orElse(Collections.emptyList())
                .stream()
                .filter(ConsentArrayCharacteristicsDomain.class::isInstance)
                .map(ConsentArrayCharacteristicsDomain.class::cast)
                .filter(c -> "consents".equals(c.getName()))
                .map(ConsentArrayCharacteristicsDomain::getValue)
                .filter(Objects::nonNull)
                .flatMap(List::stream) // Stream<ConsentDomain>
                .map(consent -> new ConsentUserConnector(
                        consent.getConsentId(),
                        consent.getConsentType(),
                        consent.getStatus(),
                        now.toString(),
                        now.toString()
                ))
                .toList();
    }

    private List<ContactUserConnector> getContactsUser(IndividualNewDomain request) {

        OffsetDateTime now = OffsetDateTime.now();

        return Optional.ofNullable(request.getPartyCharacteristic())
                .orElse(Collections.emptyList())
                .stream()
                .filter(ContactArrayCharacteristicsDomain.class::isInstance)
                .map(ContactArrayCharacteristicsDomain.class::cast)
                .filter(c -> "contacts".equals(c.getName()))
                .map(ContactArrayCharacteristicsDomain::getValue)
                .filter(Objects::nonNull)
                .flatMap(List::stream) // Stream<ContactDomain>
                .map(contact -> new ContactUserConnector(
                        contact.getContactId(),
                        contact.getAlias(),
                        contact.getContactPhone(),
                        Boolean.TRUE.equals(contact.getIsActive()),
                        now.toString(),
                        now.toString()
                ))
                .toList();
    }

    private List<TMF629CustomRequest> getTMF629Request(IndividualNewDomain individualRequest){
        TMF629CustomRequest tmf629Request = new TMF629CustomRequest();
        tmf629Request.setBaseType(individualRequest.getBaseType());
        List<TMF629CustomRequest> lstTMF629Request = new ArrayList<>();
        lstTMF629Request.add(tmf629Request);
        
        return lstTMF629Request;
    }

    private CustomCIAMAddUserRequest getCIAMRequest(IndividualNewDomain tmf632Request){
        String email = Optional.ofNullable(tmf632Request.getContactMedium())
        .orElse(Collections.emptyList())
        .stream()
        .filter(cm -> "EmailContactMedium".equals(cm.getType()))
        .map(ContactMediumDomain::getEmailAddress)
        .findFirst()
        .orElse(null);

        String phone = Optional.ofNullable(tmf632Request.getContactMedium())
        .orElse(Collections.emptyList())
        .stream()
        .filter(cm -> "PhoneContactMedium".equals(cm.getType()))
        .map(ContactMediumDomain::getPhoneNumber)
        .findFirst()
        .orElse(null);
        
        String urlPhoto = Optional.ofNullable(tmf632Request.getPartyCharacteristic())
        .orElse(Collections.emptyList())
        .stream()
        .filter(StringCharacteristicDomain.class::isInstance)
        .map(StringCharacteristicDomain.class::cast)
        .filter(sc -> "avatarPicture".equals(sc.getName()))
        .map(StringCharacteristicDomain::getValue)
        .findFirst()
        .orElse(null);

        int consentCount = Optional.ofNullable(tmf632Request.getPartyCharacteristic())
        .orElse(Collections.emptyList())
        .stream()
        .filter(ConsentArrayCharacteristicsDomain.class::isInstance)
        .map(ConsentArrayCharacteristicsDomain.class::cast)
        .map(ConsentArrayCharacteristicsDomain::getValue)
        .filter(Objects::nonNull)
        .mapToInt(List::size)
        .findFirst()
        .orElse(0);

         String password = Optional.ofNullable(tmf632Request.getPartyCharacteristic())
        .orElse(Collections.emptyList())
        .stream()
        .filter(StringCharacteristicDomain.class::isInstance)
        .map(StringCharacteristicDomain.class::cast)
        .filter(sc -> "password".equals(sc.getName()))
        .map(StringCharacteristicDomain::getValue)
        .findFirst()
        .orElse(null);
        
        return new CustomCIAMAddUserRequest(
            new CIAMReference("ADBILBAO"),
             new UserCIM2(
                null, 
                email, 
                tmf632Request.getGivenName(), 
                tmf632Request.getFamilyName(),
                email,
                phone,
                "S",
                urlPhoto,
                consentCount+"",
                "false",
                password)
            );
        
    }

}
