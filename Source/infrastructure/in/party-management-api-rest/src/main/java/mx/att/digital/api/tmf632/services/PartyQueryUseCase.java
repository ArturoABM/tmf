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
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.PartialErrorDomain;
import mx.att.digital.api.tmf632.models.ProfileUserConnector;
import mx.att.digital.api.tmf632.models.Reference;
import mx.att.digital.api.tmf632.models.RemoveCharacteristicDomain;
import mx.att.digital.api.tmf632.models.RemoveDomain;
import mx.att.digital.api.tmf632.models.RemoveItemDomain;
import mx.att.digital.api.tmf632.models.SCIM2Response;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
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
import mx.att.digital.api.tmf632.models.UpdateSCIM2Request;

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
  private static final String MSISDN_INVALID = "El msisdn no es valido para realizar recargas";
  private static final String MSISDN_NON_EXISTENT = "El msisdn no existe";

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
          return util.buildIndividualDomain(userSCIM2, userConnector, null);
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
         List<PartialErrorDomain>  lstErrors = null;
         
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

        //2. Actualizar user en BD extendida
             //Actualizar sólo si existe el usuario,
        UserConnector userConnActual = userConnectorClient.retrieveUserById(id);
        if(userConnActual != null){
            UserConnector userConnector = new UserConnector();
            List<AddressUserConnector> lstAllAddress = new ArrayList<>();
            List<ConsentUserConnector> lstAllConsents = new ArrayList<>();
            List<ContactUserConnector> lstAllContacts = new ArrayList<>();
            ProfileUserConnector profile = new ProfileUserConnector();
            if(individualNewDomain.getBirthDate() != null){
               profile.setBirthDate(individualNewDomain.getBirthDate());
            } 
            if(individualNewDomain.getPreferredGivenName() != null){
              profile.setAlias(individualNewDomain.getPreferredGivenName());
            }
            if(profile.getAlias() != null || profile.getBirthDate() != null){
              userConnector.setProfile(profile);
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
        lstErrors = new ArrayList<>();

        //UpdateOnlyAdresses
        if(!lstRequestUserAddress.isEmpty() &  
            lstRequestUserConsent.isEmpty() &  
            userConnectorEmpty(userConnector)){
            log.error("OnlyAddresses");
            for(UserConnectorRequest request : lstRequestUserAddress){
                userConnResp = userConnectorClient.updateResource(id, request.getUser().getAddresses().getFirst()
                                                  .getAddressId(), "addresses", request);

                if(userConnResp != null && userConnResp.getCodigo().equals("00")){}
                else{
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp != null ? userConnResp.getCodigo() : "01");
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

                if(userConnResp != null && userConnResp.getCodigo().equals("00")){}
                else{
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp != null ? userConnResp.getCodigo(): "01");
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

                if(userConnResp != null && userConnResp.getCodigo().equals("00")){}
                else{
                  error = new PartialErrorDomain();
                  error.setCode(userConnResp != null ? userConnResp.getCodigo() : "01");
                  error.setMessage("Error al acceder a la base de datos");
                  error.setPath("partyCharacteristic[name: contact].contactId: " + 
                                                        request.getUser().getContacts().getFirst().getAlias());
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
            
            userRequest.setUser(userConnector);
            userConnResp = userConnectorClient.updateUser(id, userRequest);
        }

         log.error("Lista de elementos a borrar:: " + lstIdsForRemove);
         if(!lstIdsForRemove.isEmpty()){
            for(Map<String, String> map : lstIdsForRemove){
                for (String key : map.keySet()) {
                     userConnResp = userConnectorClient.deleteResource(id, map.get(key), key); 
                     if(userConnResp != null &&
                        userConnResp.getCodigo().equals("00")){}
                    else{
                        error = new PartialErrorDomain();
                        error.setCode(userConnResp != null ? userConnResp.getCodigo() : "01");
                        error.setMessage("Error al acceder a la base de datos");
                        error.setPath("partyCharacteristic[name: " + key + "]."+key+"Id: " +map.get(key));
                       lstErrors.add(error);
                     }
                }
            }
         }      
     }
      IndividualUtil utilInd = new IndividualUtil();               
      return utilInd.buildIndividualDomain(userCIM2reponse, userConnectorClient.retrieveUserById(id), lstErrors);  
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
        List<ContactUserConnector> lstContactsUserConnector = null;
        List<PartialErrorDomain> lstPartialErrors = null;
        String now = OffsetDateTime.now().toString();  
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
            lstContactsUserConnector = new ArrayList<>();
            lstPartialErrors = new ArrayList<>();
            evaluateContacts(request, lstContactsUserConnector, lstPartialErrors, now);
            tmf632Response.setPartialErrors(lstPartialErrors);
            if(!lstContactsUserConnector.isEmpty()){
                UserConnectorContactsObj userConnectorContactsRequest =
                                  new UserConnectorContactsObj(new UserConnectorCont(
                                                          request.getId(), lstContactsUserConnector));          
            }
         }else {
            // 1.CIAM - creacion / rollback
            UpdateSCIM2Request ciamRequest = getCIAMRequest(request);
            SCIM2Response ciamResponse = customSCIM2Client.addUser(ciamRequest);
    
            // Se crea caracteristica userName y se agrega a response
            StringCharacteristicDomain userNameCh = new StringCharacteristicDomain();
               userNameCh.setType("StringCharacteristic");
               userNameCh.setValueType("string");
               userNameCh.setName("userName");
               userNameCh.setValue(ciamResponse.getUser().getUserName());
            tmf632Response.getPartyCharacteristic().add(userNameCh);
            
            //Extract contacts from request to iterate and evaluate by TMF629
            lstContactsUserConnector = new ArrayList<>();
            lstPartialErrors = new ArrayList<>();
			      
            evaluateContacts(request, lstContactsUserConnector, lstPartialErrors, now);
             tmf632Response.setPartialErrors(lstPartialErrors);
            //3.user-connector - Create in DB
            ProfileUserConnector profile = new ProfileUserConnector(request.getBirthDate(),
                                                                   request.getPreferredGivenName());
            UserConnectorRequest userConnectorRequest = new UserConnectorRequest(
                new UserConnector(
                    ciamResponse.getUser().getUserId(),
                    ciamRequest.getUser().getPhone(),
                    ciamRequest.getUser().getEmail(),
                    false,
                    new ArrayList<String>(),
                    false,
                    profile,
                    true,
                    now,
                    now,
                    getAddressUser(request),
                    getConsentsUser(request),
                    lstContactsUserConnector
                )
            );
           
            UserConnectorResponse userConnectorResponse = userConnectorClient.createUser(userConnectorRequest);

            if(userConnectorResponse != null){
              tmf632Response.setId(ciamResponse.getUser().getUserId());
            }else{
              // TODO ROLLBACK AL PRESENTARSE ERROR EN USER_CONNECTOR
              customSCIM2Client.deleteUserById(ciamResponse.getUser().getUserId());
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

    private void evaluateContacts(IndividualNewDomain request, List<ContactUserConnector> lstContactsUserConnector,  
                                  List<PartialErrorDomain> lstPartialErrors, String now){
      
      List<ContactDomain> lstContacts = getContactsFromRequest(request);
      for (ContactDomain aContact : lstContacts) {
        List<TMF629CustomResponse> tmf629CustomResponses = tmf629Port.getUser(aContact.getContactPhone());
        boolean tmf629IsEmpty=true;
        if(tmf629CustomResponses != null){
          tmf629IsEmpty = tmf629CustomResponses.get(0).getCharacteristic() == null;
        }

        //IF -      Evaluate response from TMF629, if contact list is empty add Partial error
        if(tmf629IsEmpty){
          PartialErrorDomain partialErrorDomain = new PartialErrorDomain();
          partialErrorDomain.setPath("partyCharacteristic[name: " + aContact.getAlias() + "]");
          partialErrorDomain.setCode("01");
          partialErrorDomain.setMessage(MSISDN_NON_EXISTENT);
          
          lstPartialErrors.add(partialErrorDomain);
          
          //ELSE IF-  Evaluate response from TMF629, if contact list is NOT empty 
         //           but it does not match with filters add Partial error
        } else if(!isValidPaymentCategory(tmf629CustomResponses)){
          
          PartialErrorDomain partialErrorDomain = new PartialErrorDomain();
          partialErrorDomain.setPath("partyCharacteristic[name: " + aContact.getAlias() + "]");
          partialErrorDomain.setCode("01");
          partialErrorDomain.setMessage(MSISDN_INVALID);
          
          lstPartialErrors.add(partialErrorDomain);
          
          //ELSE -    Add the current contact to the new list to can registe in User Connector later...
        } else {
          lstContactsUserConnector.add( new ContactUserConnector(
            aContact.getContactId(),
            aContact.getAlias(),
            aContact.getContactPhone(),
            Boolean.TRUE.equals(aContact.getIsActive()),
            now,
            now));
          }   
        }
    }

    private List<ContactDomain> getContactsFromRequest(IndividualNewDomain request) {

    return Optional.ofNullable(request.getPartyCharacteristic())
              .orElse(Collections.emptyList())
              .stream()
              .filter(ContactArrayCharacteristicsDomain.class::isInstance)
              .map(ContactArrayCharacteristicsDomain.class::cast)
              .filter(c -> "contacts".equalsIgnoreCase(c.getName()))
              .map(ContactArrayCharacteristicsDomain::getValue)
              .filter(Objects::nonNull)
              .flatMap(List::stream)
              .toList();
    }

    private UpdateSCIM2Request getCIAMRequest(IndividualNewDomain tmf632Request){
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
        
        UpdateSCIM2Request request = new UpdateSCIM2Request();
        Reference reference = new Reference("ADBILBAO");
        UserSCIM2 userSCIM2 = new UserSCIM2();
        
        userSCIM2.setUserName(email !=null && !email.isBlank() ? email : phone);
        userSCIM2.setPassword(password);
        userSCIM2.setConsent("S");
        userSCIM2.setNumberConsents(consentCount+"");
        userSCIM2.setIsAdmin("true");


        if(email !=null && !email.isBlank()){
           userSCIM2.setEmail(email);
        }
        if(phone !=null && !phone.isBlank()){
           userSCIM2.setPhone(phone);
        }
        if(tmf632Request.getGivenName() != null && !tmf632Request.getGivenName().isBlank()){
           userSCIM2.setFirstName(tmf632Request.getGivenName());
        }
        if(tmf632Request.getFamilyName() != null && !tmf632Request.getFamilyName().isBlank()){
           userSCIM2.setLastName(tmf632Request.getFamilyName());
        }
        if(urlPhoto != null && !urlPhoto.isBlank()){
          userSCIM2.setUrlPhoto(urlPhoto);
        }

        request.setReference(reference);
        request.setUser(userSCIM2);

        return request;
      
    }

    private boolean isValidPaymentCategory(List<TMF629CustomResponse> response) {
       return Optional.ofNullable(response)
                .orElse(List.of()).stream()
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