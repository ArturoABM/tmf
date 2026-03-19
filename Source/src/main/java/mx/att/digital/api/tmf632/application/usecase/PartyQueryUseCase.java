package mx.att.digital.api.tmf632.application.usecase;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.util.PartyQueryUseCaseUtils;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.util.ProcessContactMediumUtils;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.util.ProcessPartyCharacteristicsUtils;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Individual;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Organization;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Request;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Response;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2User;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2UserDelete;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.tmf629.TMF629CustomResponse;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.tmf629.TMF629CustomResponse.TMF629Characteristic;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnector;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorAddress;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorConsent;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorContact;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorProfile;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorRequest;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorResponse;
import  mx.att.digital.api.tmf632.infrastructure.exception.ValidationResponseException;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.Contact;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.IndividualTMF632;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.PartialError;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.StringCharacteristic;
import mx.att.digital.api.tmf632.application.port.in.PartyQueryPort;
import mx.att.digital.api.tmf632.application.port.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.TMF629CustomerConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.UserConnectorPort;
import mx.att.digital.api.tmf632.application.usecase.util.ExecuteUpdates;
import mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util;
import mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632ResponseUtil;
import mx.att.digital.api.tmf632.application.usecase.util.SCIAM2Util;
import mx.att.digital.api.tmf632.application.usecase.util.UserConnectorUtil;

/**
 * The type Party query use case.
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
  private static final String STR_PREPAID = "prepaid";
  private static final String STR_POSTPAID = "postpaid";
  private static final Set<String> ALLOWED_PAYMENT_CATEGORIES =
                                   Set.of("prepago", STR_PREPAID, "hybrid");
  private static final String MSISDN_INVALID = "El msisdn no es valido para realizar recargas";
  private static final String MSISDN_NON_EXISTENT = "El msisdn no existe";

  @Override
  public Individual retrieveIndividual(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid individual id");
      return null;
    }

    if (STR_PREPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveIndividual(id));
    }
    if (STR_POSTPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveIndividual(id));
    }

    Individual pre = safeGet(() -> prepaid.retrieveIndividual(id));
    Individual pos = safeGet(() -> postpaid.retrieveIndividual(id));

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
  public Organization retrieveOrganization(String id, String segment) {
    if (!StringUtils.hasText(id)) {
      log.warn("[USE CASE] Invalid organization id");
      return null;
    }

    if (STR_PREPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveOrganization(id));
    }
    if (STR_POSTPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveOrganization(id));
    }

    Organization pre = safeGet(() -> prepaid.retrieveOrganization(id));
    Organization pos = safeGet(() -> postpaid.retrieveOrganization(id));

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
  public Individual retrieveIndividualByMsisdn(String msisdn, String segment) {
    if (!StringUtils.hasText(msisdn)) {
      log.warn("[USE CASE] Invalid msisdn");
      return null;
    }

    if (STR_PREPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
    }
    if (STR_POSTPAID.equalsIgnoreCase(segment)) {
      return safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));
    }

    Individual pre = safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
    Individual pos = safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));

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

  @FunctionalInterface
  private interface SupplierWithException<T> {
      /**
       * Get t.
       *
       * @return the t
       */
      T get();
  }

  @Override
  public  IndividualTMF632 retrieveUser(String id){
          if (!StringUtils.hasText(id)) {
            log.warn("[USE CASE - retrieveUser] Invalid individual id");
            return null;
          }

          SCIM2User userSCIM2 = null;
          UserConnector userConnector = null;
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
          
          IndividualTMF632ResponseUtil util = new IndividualTMF632ResponseUtil();
          return util.buildIndividualResponse(userSCIM2, userConnector, null);
          }

  @Override
  public IndividualTMF632 deleteUser(String id){
    if (!StringUtils.hasText(id)) {
          log.warn("[USE CASE] Invalid individual id");
          return null;
    }
    SCIM2UserDelete resp;
      if (id.length() < 30) {           
          resp = customSCIM2Client.deleteUserById(customSCIM2Client.retrieveUserInfoById(id).getUserId());
      } else {
          resp = customSCIM2Client.deleteUserById(id);
      }

      IndividualTMF632 individual = new IndividualTMF632();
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
  public IndividualTMF632 updateUser(String id, IndividualTMF632 request){
        PartyQueryUseCaseUtils utils = new PartyQueryUseCaseUtils(new ProcessContactMediumUtils(),
        new ProcessPartyCharacteristicsUtils(),
        new ExecuteUpdates(userConnectorClient));

        if (!StringUtils.hasText(id)) {
        log.warn("[USE CASE - updateUser] Invalid individual id");
        return null;
        }

        // 1. Actualizar en CIAM
        SCIM2User actualCIM2 = customSCIM2Client.retrieveUserInfoById(id);
        SCIM2User requestCIM2 = SCIAM2Util.buildUserToUpdate(request, actualCIM2);
        SCIM2User userCIM2response = customSCIM2Client.updateUserById(id, requestCIM2);

        // 2. Actualizar en DB extendida (sólo si el usuario existe)
        UserConnector userConnActual = userConnectorClient.retrieveUserById(id);
        List<PartialError> lstErrors = null;
        if (userConnActual != null) {
         lstErrors = utils.updateExtendedDatabase(id, request);
        }

        return new IndividualTMF632ResponseUtil().buildIndividualResponse(userCIM2response, userConnectorClient.retrieveUserById(id), lstErrors);  
  }

    @SuppressWarnings("unused")
    @Override
    public IndividualTMF632 createUser(String role, IndividualTMF632 request){
        List<UserConnectorContact> lstContactsUserConnector = null;
        List<PartialError> lstPartialErrors = null;
        String now = OffsetDateTime.now().toString();  
        
        IndividualTMF632 tmf632Response = request;
        
        //3.user-connector - Create in DB
        // Conditionals for characteristics(address, contacts, consents)
        if(request.getId() != null && !request.getId().isBlank()){
            UserConnector userConnector = new UserConnector();
            // 3.2 - address
            List<UserConnectorAddress> addresses = UserConnectorUtil.getAddressUser(request);
            if(addresses != null && !addresses.isEmpty()){
                userConnector.setUserId(request.getId());
                userConnector.setAddresses(addresses);
                UserConnectorRequest userConnectorAddressRequest =
                                     new UserConnectorRequest(userConnector);
                UserConnectorResponse addressesUserResponse =
                                      userConnectorClient.addAddressUser(userConnectorAddressRequest);
            }
           
            // 3.3 - consents
            List<UserConnectorConsent> consents = UserConnectorUtil.getConsentsUser(request);
            if(consents != null && !consents.isEmpty()){
                userConnector.setUserId(request.getId());
                userConnector.setConsents(consents);
                UserConnectorRequest userConnectorConsentsRequest =
                                    new UserConnectorRequest(userConnector);
                UserConnectorResponse consentsUserResponse =
                                      userConnectorClient.addConsentsUser(userConnectorConsentsRequest);
            }
           
            // 3.4 - contacts
            lstContactsUserConnector = new ArrayList<>();
            lstPartialErrors = new ArrayList<>();
            evaluateContacts(request, lstContactsUserConnector, lstPartialErrors, now);
            tmf632Response.setPartialErrors(lstPartialErrors);
            if(!lstContactsUserConnector.isEmpty()){
                userConnector.setUserId(request.getId());
                userConnector.setContacts(lstContactsUserConnector);
                UserConnectorRequest userConnectorContactsRequest =
                                  new UserConnectorRequest(userConnector);          
            }
         }else {
            // 1.CIAM - creacion / rollback
            SCIM2Request ciamRequest = SCIAM2Util.getCIAMRequestToCreate(request);
            SCIM2Response ciamResponse = customSCIM2Client.addUser(ciamRequest);
    
               // Se crea caracteristica userName y se agrega a response
              StringCharacteristic userNameCh = new StringCharacteristic();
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
            UserConnectorProfile profile = new UserConnectorProfile(request.getBirthDate(),
                                                                   request.getPreferredGivenName());
            UserConnectorRequest userConnectorRequest = new UserConnectorRequest(
                new UserConnector(
                    ciamResponse.getUser().getUserId(),
                    ciamRequest.getUser().getPhone(),
                    ciamRequest.getUser().getEmail(),
                    false,
                    new ArrayList<>(),
                    false,
                    profile,
                    true,
                    now,
                    now,
                    UserConnectorUtil.getAddressUser(request),
                    UserConnectorUtil.getConsentsUser(request),
                    lstContactsUserConnector
                )
            );
           
            UserConnectorResponse userConnectorResponse = userConnectorClient.createUser(userConnectorRequest);

            if(userConnectorResponse != null){
              tmf632Response.setId(ciamResponse.getUser().getUserId());
            }else{
              customSCIM2Client.deleteUserById(ciamResponse.getUser().getUserId());
              throw new ValidationResponseException("01", MSISDN_NON_EXISTENT, "");
            }  
        }                
       
        return tmf632Response;
    }


    /**
     * Evaluate contacts.
     *
     * @param request                  the request
     * @param lstContactsUserConnector the lst contacts user connector
     * @param lstPartialErrors         the lst partial errors
     * @param now                      the now
     */
    public void evaluateContacts(IndividualTMF632 request, List<UserConnectorContact> lstContactsUserConnector,
                                 List<PartialError> lstPartialErrors, String now){
      
      List<Contact> lstContacts = IndividualTMF632Util.getContactsFromRequest(request);
      for (Contact aContact : lstContacts) {
          List<TMF629CustomResponse> tmf629CustomResponses = tmf629Port.getUser(aContact.getContactPhone());
          boolean tmf629IsEmpty=true;
          if(tmf629CustomResponses != null){
            tmf629IsEmpty = tmf629CustomResponses.get(0).getCharacteristic() == null;
          }

          //IF -      Evaluate response from TMF629, if contact list is empty add Partial error
          if(tmf629IsEmpty){
            PartialError partialErrorDomain = new PartialError();
            partialErrorDomain.setPath("partyCharacteristic[name: " + aContact.getAlias() + "]");
            partialErrorDomain.setCode("01");
            partialErrorDomain.setMessage(MSISDN_NON_EXISTENT);
          
            lstPartialErrors.add(partialErrorDomain);
          
           //ELSE IF-  Evaluate response from TMF629, if contact list is NOT empty 
          //           but it does not match with filters add Partial error
          } 
          else if(!isValidPaymentCategory(tmf629CustomResponses)){
            PartialError partialErrorDomain = new PartialError();
            partialErrorDomain.setPath("partyCharacteristic[name: " + aContact.getAlias() + "]");
            partialErrorDomain.setCode("01");
            partialErrorDomain.setMessage(MSISDN_INVALID);
          
            lstPartialErrors.add(partialErrorDomain);
          
          //ELSE -    Add the current contact to the new list to can registe in User Connector later...
          } 
          else {
            lstContactsUserConnector.add( new UserConnectorContact(
            aContact.getContactId(),
            aContact.getAlias(),
            aContact.getContactPhone(),
            Boolean.TRUE.equals(aContact.getIsActive()),
            now,
            now));
          }   
        }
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