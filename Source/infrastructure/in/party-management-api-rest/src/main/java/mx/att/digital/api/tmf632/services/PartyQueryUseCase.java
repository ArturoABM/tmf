package mx.att.digital.api.tmf632.services;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.error.exception.ValidationResponseException;
import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.AddressUserConnector;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentDomain;
import mx.att.digital.api.tmf632.models.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactDomain;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.ContactUserConnector;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CIAMReference;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomCIAMAddUserRequest;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2GetResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.PartialErrorDomain;
import mx.att.digital.api.tmf632.models.ProfileUserConnector;
import mx.att.digital.api.tmf632.models.RemoveCharacteristicDomain;
import mx.att.digital.api.tmf632.models.RemoveDomain;
import mx.att.digital.api.tmf632.models.RemoveItemDomain;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.TMF629CustomRequest;
import mx.att.digital.api.tmf632.models.TMF629CustomResponse;
import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorAddress.UserConnectorAdd;
import mx.att.digital.api.tmf632.models.UserConnectorAddress.UserConnectorAddressObj;
import mx.att.digital.api.tmf632.models.UserConnectorConsents.UserConnectorCons;
import mx.att.digital.api.tmf632.models.UserConnectorConsents.UserConnectorConsentsObj;
import mx.att.digital.api.tmf632.models.UserConnectorContacts.UserConnectorCont;
import mx.att.digital.api.tmf632.models.UserConnectorContacts.UserConnectorContactsObj;
import mx.att.digital.api.tmf632.models.UserConnectorRequest;
import mx.att.digital.api.tmf632.models.UserConnectorResponse;
import mx.att.digital.api.tmf632.models.util.IndividualUtil;
import mx.att.digital.api.tmf632.models.util.ModelUtil;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.TMF629CustomerConnectorPort;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;
import mx.att.digital.api.tmf632.models.TMF629CustomResponse.TMF629Characteristic;

/**
 * Use case implementation for party query operations in the infrastructure layer.
 * Orchestrates retrieval from prepaid and postpaid connectors with fallback logic.
 * Prepaid connector takes priority when both return results.
 */
@Slf4j
@Service("partyQueryUseCase")
@Primary
@RequiredArgsConstructor
public class PartyQueryUseCase implements PartyQueryPort {

  private final PrepaidConnectorPort prepaid;
  private final PostpaidConnectorPort postpaid;
  private final CustomSCIM2ConnectorPort customSCIM2Client;
  private final UserConnectorPort userConnectorClient;
  private final TMF629CustomerConnectorPort tmf629Port;
  private static final Set<String> ALLOWED_PAYMENT_CATEGORIES =
                                   Set.of("prepago", "prepaid", "hybrid");

  @Override
  public IndividualDomain retrieveIndividual(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid individual id");
      return null;
    }

    if ("prepaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveIndividual(id));
    }
    if ("postpaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveIndividual(id));
    }

    IndividualDomain pre = safeGet(() -> prepaid.retrieveIndividual(id));
    IndividualDomain pos = safeGet(() -> postpaid.retrieveIndividual(id));

    if (pre != null && pos == null) {
      return pre;
    }
    if (pre == null && pos != null) {
      return pos;
    }
    if (pre != null && pos != null) {
      return pre; // prepaid wins
    }
    return null;
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid organization id");
      return null;
    }

    if ("prepaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveOrganization(id));
    }
    if ("postpaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveOrganization(id));
    }

    OrganizationDomain pre = safeGet(() -> prepaid.retrieveOrganization(id));
    OrganizationDomain pos = safeGet(() -> postpaid.retrieveOrganization(id));

    if (pre != null && pos == null) {
      return pre;
    }
    if (pre == null && pos != null) {
      return pos;
    }
    if (pre != null && pos != null) {
      return pre; // prepaid wins
    }
    return null;
  }

  @Override
  public IndividualDomain retrieveIndividualByMsisdn(String msisdn, String segment) {
    if (!StringUtils.hasText(msisdn)) {
      log.warn("[USE CASE] Invalid msisdn");
      return null;
    }

    if ("prepaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
    }
    if ("postpaid".equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));
    }

    IndividualDomain pre = safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
    IndividualDomain pos = safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));

    if (pre != null && pos == null) {
      return pre;
    }
    if (pre == null && pos != null) {
      return pos;
    }
    if (pre != null && pos != null) {
      return pre; // prepaid wins
    }
    return null;
  }

  private <T> T safeGet(SupplierWithException<T> supplier) {
    try {
      return supplier.get();
    } catch (RuntimeException e) {
      log.error("[USE CASE] Downstream connector error", e);
      return null;
    }
  }

  /**
   * Functional interface for suppliers that may throw exceptions.
   * Used to wrap connector calls in exception handling logic.
   *
   * @param <T> the type of result supplied
   */
  @FunctionalInterface
  private interface SupplierWithException<T> {
      /**
       * Gets a result, potentially throwing a runtime exception.
       *
       * @return the supplied result
       */
      T get();
  }

  // BM215D
  @Override
  public  IndividualNewDomain retrieveUser(String id){
          if (!StringUtils.hasText(id)) {
            log.warn("[USE CASE - retrieveUser] Invalid individual id");
            return null;
          }

          UserSCIM2 userSCIM2 = null;
          UserConnector userConnector = null;
          // TODO <VALIDAR CON ARQ> condicion para identificar si se invoca por id o por userName
          // 1. Busqueda en SCIM2
          if(id.length() > 30){
            userSCIM2 = customSCIM2Client.retrieveUserInfoById(id);
          }else{
            userSCIM2 = customSCIM2Client.retrieveUserInfoByName(id);
          }
          
          if(userSCIM2 != null){
             userConnector = userConnectorClient.retrieveUserById(userSCIM2.getUserId());
          } else{
            log.warn("[USE CASE - retrieveUser] Invalid individual id");
            return null;
          }      
          
          IndividualUtil util = new IndividualUtil();
          return util.buildIndividualDomain(userSCIM2, userConnector);
          }


  @Override
  public IndividualNewDomain deleteUser(String id){
    if (!StringUtils.hasText(id)) {
          log.warn("[USE CASE] Invalid individual id");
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
      // Se elimina en DB - userConnector
      UserConnectorResponse userConnResp = userConnectorClient.deleteUser(id);
      if(userConnResp != null){
        log.error("Delete User-Connector Response:: " + userConnResp );
      }

      return individual;
  }

  @Override
  public IndividualNewDomain updateUser(String id, IndividualNewDomain individualNewDomain){
         UserConnectorResponse userConnResp = null;
         
         if (!StringUtils.hasText(id)) {
             log.warn("[USE CASE - updateUser] Invalid individual id");
             return null;
        }

        //1. Update user en CIAM,
             //Actualizar sólo si se encuentra en CIAM y hay campos por actualizar
        UserSCIM2 actualCIM2 = customSCIM2Client.retrieveUserInfoById(id);
            //Actualizar sólo se hay campos presentes en el request.
        ModelUtil util = new ModelUtil();
        UserSCIM2 requestCIM2 = util.buildUserSCIM2(individualNewDomain, actualCIM2);
        UserSCIM2 userCIM2reponse = customSCIM2Client.updateUserById(id, requestCIM2);

        //2. Actualizar user en DB extendida
             //Actualizar sólo si existe el usuario 
        UserConnector userConnActual = userConnectorClient.retrieveUserById(id);
        if(userConnActual != null){
            UserConnector userConnector = new UserConnector();
            List<AddressUserConnector> lstAllAddress = new ArrayList<>();
            List<ConsentUserConnector> lstAllConsents = new ArrayList<>();
            List<ContactUserConnector> lstAllContacts = new ArrayList<>();
            if(individualNewDomain.getBirthDate() != null){
               //userConnector.getBirthDate()...
            } 
             // Mapping addresses, sólo si existen las caracteristicas en el request
             // Construye lista de requests
            UserConnectorRequest userRequest;
            UserConnector userResource;
            List<Map<String, String>>lstIdsForRemove = new ArrayList<>();
            Map<String, String> mapIdToRemove;
            List<UserConnectorRequest> lstRequestUserAddress = new ArrayList<>();
            if(individualNewDomain.getContactMedium() != null){
              List<AddressUserConnector> lstAddresses;
              AddressUserConnector address;
              for(ContactMediumDomain cm : individualNewDomain.getContactMedium()){
                if(cm.getValidFor()!=null)
                {
                  if(cm.getValidFor().getEndtDateTime()!=null){
                     mapIdToRemove = new HashMap<String,String>();
                     mapIdToRemove.put("addresses", cm.getId());
                     lstIdsForRemove.add(mapIdToRemove); 
                  }
                }
                if("PhoneContactMedium".equals(cm.getType())){
                  userConnector.setMsisdn(cm.getPhoneNumber());
                }
                if("EmailContactMedium".equals(cm.getType())){
                  userConnector.setEmail(cm.getEmailAddress());
                }
                if("GeographicAddressContactMedium".equals(cm.getType())){
                    address = new AddressUserConnector();
                    address.setAddressId(cm.getId());
                    address.setState(cm.getCity());
                    address.setPostalCode(cm.getPostCode());
                    address.setStreetAndNumber(cm.getStreet1());
                    if(cm.getMediumCharacteristic() != null){
                      address.setNeighborhood(cm.getMediumCharacteristic().getNeighborhood());
                      address.setMunicipality(cm.getMediumCharacteristic().getMunicipality());
                      address.setReference(cm.getMediumCharacteristic().getReference());
                   }

                    lstAddresses = new ArrayList<>();
                    lstAddresses.add(address);
                    lstAllAddress.add(address);
                    userResource = new UserConnector();
                    userResource.setAddresses(lstAddresses);
                    userRequest = new UserConnectorRequest();
                    userRequest.setUser(userResource);
                    lstRequestUserAddress.add(userRequest); 
                }     
              }
            }
            
            // Mapping Consents and Contacts, sólo si existen las caracteristicas en el request
            List<ConsentUserConnector> lstConsents = new ArrayList<>();
            ConsentUserConnector consent;
            List<ContactUserConnector> lstContacts = new ArrayList<>();
            ContactUserConnector contact;
            List<UserConnectorRequest> lstRequestUserConsent = new ArrayList<>();
            List<UserConnectorRequest> lstRequestUserContact = new ArrayList<>();
            if(individualNewDomain.getPartyCharacteristic() != null){
              for(AbstractCharacteristicDomain ch : individualNewDomain.getPartyCharacteristic()){
                if("interestingItem".equals(ch.getName())){
                  userConnector.setInterestedTAGs(((StringArrayCharacteristicDomain)ch).getValue());
                }
                if("consents".equals(ch.getName())){
                  if(ch.getClass().equals(RemoveCharacteristicDomain.class)){
                     List<RemoveDomain> lstRemoveDomain = ((RemoveCharacteristicDomain)ch).getValue();
                     for(RemoveDomain removeDom : lstRemoveDomain){
                        for(RemoveItemDomain itemDom : removeDom.getItems()){
                          mapIdToRemove = new HashMap<String,String>();
                          mapIdToRemove.put("consents", itemDom.getConsentId());
                          lstIdsForRemove.add(mapIdToRemove); 
                        }
                     }
                  }else{
                    List<ConsentDomain> lstConsentsDomain = ((ConsentArrayCharacteristicsDomain)ch).getValue();
                    for(ConsentDomain cd : lstConsentsDomain){
                      consent = new ConsentUserConnector();
                      consent.setConsentId(cd.getConsentId());
                      consent.setConsentType(cd.getConsentType());
                      consent.setStatus(cd.getStatus());
                      consent.setCreatedAt(cd.getCreatedAt());
                      consent.setUpdatedAt(cd.getUpdatedAt());
                      lstConsents = new ArrayList<>();
                      lstConsents.add(consent);
                      lstAllConsents.add(consent);
                      userResource = new UserConnector();
                      userResource.setConsents(lstConsents);
                      userRequest = new UserConnectorRequest();
                      userRequest.setUser(userResource);
                      lstRequestUserConsent.add(userRequest);
                    }
                  }
                }
                if("contacts".equals(ch.getName())){
                  if(ch.getClass().equals(RemoveCharacteristicDomain.class)){
                     List<RemoveDomain> lstRemoveDomain = ((RemoveCharacteristicDomain)ch).getValue();
                     for(RemoveDomain removeDom : lstRemoveDomain){
                        for(RemoveItemDomain itemDom : removeDom.getItems()){
                          mapIdToRemove = new HashMap<String,String>();
                          mapIdToRemove.put("contacts", itemDom.getContactId());
                          lstIdsForRemove.add(mapIdToRemove); 
                        }
                     }
                  }else{
                    List<ContactDomain> lstContactDomain = ((ContactArrayCharacteristicsDomain)ch).getValue();
                    for(ContactDomain dd : lstContactDomain){
                      contact = new ContactUserConnector();
                      contact.setContactId(dd.getContactId());
                      contact.setAlias(dd.getAlias());
                      contact.setContactPhone(dd.getContactPhone());
                      contact.setIsActive(dd.getIsActive());
                      contact.setCreatedAt(dd.getCreatedAt());
                      contact.setUpdatedAt(dd.getUpdatedAt());
                      lstContacts = new ArrayList<>();
                      lstContacts.add(contact);
                      lstAllContacts.add(contact);
                      userResource = new UserConnector();
                      userResource.setContacts(lstContacts);
                      userRequest = new UserConnectorRequest();
                      userRequest.setUser(userResource);
                      lstRequestUserContact.add(userRequest);
                    }    
                  }
                }
             }
           }
       
        PartialErrorDomain error;
        List<PartialErrorDomain>  lstErrors = new ArrayList<>();

        //UpdateOnlyAdresses
        if(!lstRequestUserAddress.isEmpty() &  
            lstRequestUserConsent.isEmpty() &  
            userConnectorEmpty(userConnector)){
            //log.error("OnlyAddresses");
            for(UserConnectorRequest request : lstRequestUserAddress){
                userConnResp = userConnectorClient.updateResource(id, request.getUser().getAddresses().getFirst()
                                                  .getAddressId(), "addresses", request);

                if(!userConnResp.getCodigo().equals("00")){
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp.getCodigo());
                  error.setMessage("Error al acceder a la base de datos");
                  error.setPath("contactMedium[type: GeographicAddressContactMedium].id: " + 
                                                      request.getUser().getAddresses().getFirst().getAddressId());
                  lstErrors.add(error);
                }
            }
          }

        //OnlyConsents
        if(lstRequestUserAddress.isEmpty() & 
          !lstRequestUserConsent.isEmpty() &
           lstRequestUserContact.isEmpty() &
           userConnectorEmpty(userConnector)){
           //log.error("OnlyConsents");
           for(UserConnectorRequest request : lstRequestUserConsent){
               userConnResp = userConnectorClient.updateResource(id, request.getUser().getConsents().getFirst()
                                                 .getConsentId(), "consents", request);

                if(!userConnResp.getCodigo().equals("00")){
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp.getCodigo());
                  error.setMessage("Error al acceder a la base de datos");
                  error.setPath("partyCharacteristic[name: consents].consentId: " + request.getUser().getConsents()
                                                                                       .getFirst().getConsentId());
                  log.error("Error ::: " + userConnResp);
                  lstErrors.add(error);
                }
            }
        }

        //OnlyContacts
        if(lstRequestUserAddress.isEmpty() & 
           lstRequestUserConsent.isEmpty() &
          !lstRequestUserContact.isEmpty() &
            userConnectorEmpty(userConnector)){
            //log.error("OnlyContacts");
            for(UserConnectorRequest request : lstRequestUserContact){
                userConnResp = userConnectorClient.updateResource(id, request.getUser().getContacts().getFirst().
                                                                getContactId(), "contacts", request);

                if(!userConnResp.getCodigo().equals("00")){
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp.getCodigo());
                  error.setMessage("Error al acceder a la base de datos");
                  error.setPath("partyCharacteristic[name: contact].contactId: " + 
                                                        request.getUser().getContacts().getFirst().getContactId());
                  lstErrors.add(error);
                }
            }
        }

        //AllUser
        if(!userConnectorEmpty(userConnector)){
            log.error("AllUser");
            if(!lstRequestUserAddress.isEmpty()){
                userConnector.setAddresses(lstAllAddress);
            }
            if(!lstRequestUserConsent.isEmpty()){
                userConnector.setConsents(lstAllConsents);
            }
            if(!lstRequestUserContact.isEmpty()){
                userConnector.setContacts(lstAllContacts);
            }

            userRequest = new UserConnectorRequest();
            
            ProfileUserConnector profile = new ProfileUserConnector(); 
            if(individualNewDomain.getBirthDate() != null){
               
               profile.setBirthDate(id);
            }
            if(individualNewDomain.getPreferredGivenName() != null){
               profile.setAlias(individualNewDomain.getPreferredGivenName());
            }
            //TODO userConnector.setProfile(profile);
            userRequest.setUser(userConnector);
            userConnResp = userConnectorClient.updateUser(id, userRequest);
        }

         log.error("Lista de elementos a borrar:: " + lstIdsForRemove);
         if(!lstIdsForRemove.isEmpty()){
            for(Map<String, String> map : lstIdsForRemove){
                for (String key : map.keySet()) {
                     userConnResp = userConnectorClient.deleteResource(id, map.get(key), key); 
                     if(!userConnResp.getCodigo().equals("00")){
                        error = new PartialErrorDomain();
                        error.setCode(userConnResp.getCodigo());
                        error.setMessage("Error al acceder a la base de datos");
                        error.setPath("partyCharacteristic[name: " + key + "]."+key+"Id: " +map.get(key));
                      lstErrors.add(error);
                     }
                }
            }
         }
         if(!lstErrors.isEmpty()){
            individualNewDomain.setPartialErrors(lstErrors);
         }        
     }
      IndividualUtil utilInd = new IndividualUtil();               
      return utilInd.buildIndividualDomain(userCIM2reponse, userConnectorClient.retrieveUserById(id));  
  }

  private Boolean userConnectorEmpty(UserConnector user){
          if(user.getMsisdn() == null &
             user.getEmail() == null &
             user.getCreatedAt() == null &
             user.getUpdatedAt() == null &
             user.getInterestedTAGs() == null & 
             user.getVerifiedEmail() == null &
             user.getIsActive() == null &
             user.getIsPasswordTMP() == null){
             return true;
             }          
          return false;
  }

@SuppressWarnings("unused")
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
            List<TMF629CustomResponse> tmf629CustomResponses = tmf629Port.addUser(getTMF629Request(request), 
            ciamResponse.user().phone());

            boolean tmf629IsEmpty=false;
            if(tmf629CustomResponses != null){
              tmf629IsEmpty = tmf629CustomResponses.get(0).getCharacteristic()==null;
            }
            
            /*tmf629CustomResponses.stream()
                   .map(TMF629CustomResponse::getCharacteristic)
                   .filter(Objects::nonNull)
                   .anyMatch(list -> !list.isEmpty());*/
            if(tmf629IsEmpty){
                customSCIM2Client.deleteUserById(ciamResponse.user().userId());
                throw new ValidationResponseException("01", "El msisdn no existe", "");
               
               
            } else if(isValidPaymentCategory(tmf629CustomResponses)){
                customSCIM2Client.deleteUserById(ciamResponse.user().userId());
                throw new ValidationResponseException("01", "El msisdn no es valido para realizar recargas", "");
            }
 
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

            if(userConnectorResponse != null){
              tmf632Response.setId(ciamResponse.user().userId());
            }else{
              // TODO ROLLBACK AL PRESENTARSE ERROR EN USER_CONNECTOR
              customSCIM2Client.deleteUserById(ciamResponse.user().userId());
              throw new ValidationResponseException("01", "El msisdn no existe", "");
            }                  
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

        String password = Optional.ofNullable(tmf632Request.getPartyCharacteristic())
        .orElse(Collections.emptyList())
        .stream()
        .filter(StringCharacteristicDomain.class::isInstance)
        .map(StringCharacteristicDomain.class::cast)
        .filter(sc -> "password".equals(sc.getName()))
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
                "true",
                password)
            );
        
    }

    private boolean isValidPaymentCategory(List<TMF629CustomResponse> response) {
 
        return response.stream()
                .flatMap(pr -> Optional.ofNullable(pr.getCharacteristic())
                        .orElse(List.of())
                        .stream())
                .filter(c -> "Characteristic".equalsIgnoreCase(c.type()))
                .filter(c -> "paymentCategory".equalsIgnoreCase(c.name()))
                .map(TMF629Characteristic::valueType)
                .filter(Objects::nonNull)
                .map(String::toLowerCase)
                .anyMatch(ALLOWED_PAYMENT_CATEGORIES::contains);
    }
}    