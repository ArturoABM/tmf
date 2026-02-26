package mx.att.digital.api.tmf632.services;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorMock;
import mx.att.digital.api.tmf632.models.util.IndividualUtil;
import mx.att.digital.api.tmf632.models.util.ModelUtil;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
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
      return individual;
  }

  @Override
  public IndividualNewDomain createUser(String id, IndividualNewDomain individualRequest){
        UserConnector userConnector = new UserConnectorMock().getUserById().user();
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
         IndividualNewDomain response = null;
         if (!StringUtils.hasText(id)) {
             log.warn("[USE CASE - updateUser] Invalid individual id");
             return null;
        }
       
        ModelUtil util = new ModelUtil();
        UserSCIM2 actualCIM2 = customSCIM2Client.retrieveUserInfoById(id);
        UserSCIM2 requestCIM2 = util.buildUserSCIM2(individualNewDomain, actualCIM2);
        UserSCIM2 userCIM2reponse = null;

        if(requestCIM2 != null){
           userCIM2reponse = customSCIM2Client.updateUserById(id, requestCIM2);
          
           if(userCIM2reponse != null){
               individualNewDomain.setId(userCIM2reponse.getUserId());
               individualNewDomain.setFullName(userCIM2reponse.getFirstName() + " " + userCIM2reponse.getLastName());
               response = individualNewDomain;
            }     
        } else{
          log.warn("[USE CASE - updateUserFromSCIM2] Invalid individual id");
        }
        UserConnector userConnector = new UserConnectorMock().getUserById().user();
        IndividualUtil utilInd = new IndividualUtil();
        return utilInd.buildIndividualDomain(userCIM2reponse, userConnector);
  }

 

  }    

