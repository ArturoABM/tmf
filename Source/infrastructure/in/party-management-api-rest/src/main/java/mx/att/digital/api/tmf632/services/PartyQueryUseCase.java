package mx.att.digital.api.tmf632.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.connectors.UserConnectorClient;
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
import mx.att.digital.api.tmf632.models.RemoveCharacteristicDomain;
import mx.att.digital.api.tmf632.models.RemoveDomain;
import mx.att.digital.api.tmf632.models.RemoveItemDomain;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorMock;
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
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;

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
      log.error("User-Connector Response:: " + userConnResp );

      return individual;
  }

  @Override
  public IndividualNewDomain createUser(String id, IndividualNewDomain individualRequest){
        UserConnector userConnector = new UserConnectorMock().getUserById().getUser();
        UserSCIM2 userCIM2 = new UserSCIM2();
             userCIM2.setEmail("a@a.com");
             userCIM2.setConsent("S");
             userCIM2.setFirstName("FirstName");
             userCIM2.setLastName("LastName");
             userCIM2.setNumberConsents("1");
             userCIM2.setPhone("5534903378");
             userCIM2.setIsAdmin("false");
             userCIM2.setUserId("1111f23f-40bb-4e38-922e-f54669111b71");
             userCIM2.setUrlPhoto("https://[nombre-bucket].s3.[región].amazonaws.com/[nombre-objetos]");
        IndividualUtil utilInd = new IndividualUtil();
        return utilInd.buildIndividualDomain(userCIM2, userConnector);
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
                    address.setNeighborhood(cm.getMediumCharacteristic().getNeighborhood());
                    address.setMunicipality(cm.getMediumCharacteristic().getMunicipality());
                    address.setReference(cm.getMediumCharacteristic().getReference());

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
}    