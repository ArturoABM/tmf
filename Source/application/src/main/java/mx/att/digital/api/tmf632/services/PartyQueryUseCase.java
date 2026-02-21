package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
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
    public   UserCIM2 retrieveUserFromSCIM2(String id){
        log.info("[USE CASE] retrieveUserFromSCIM2 id={}", id);

        if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
        }

        if(id.length() > 30){
           return customSCIM2.retrieveUserInfoById(id);
        }else{
           return customSCIM2.retrieveUserInfoByName(id);
        }
       
    }
    
  @Override
  public UserDeleteCIM2 deleteUserFromSCIM2(String id){
     log.info("[USE CASE] deleteUserFromSCIM2 id={}", id);
         if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
         }
    return customSCIM2.deleteUserById(id);
  }

  @Override
  public UserConnector retrieveUserByIdFromConnector(String id){
    log.info("[USE CASE] retrieveUserByIdFromConnector id={}", id);
         if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
         }
    return userConnector.retrieveUserById(id).user();
  }
  @Override
  public UserConnectorDelete deleteUserByIdFromConnector(String id){
    log.info("[USE CASE]  deleteUserByIdFromConnector id={}", id);
         if (id == null || id.isBlank()) {
            log.warn("[USE CASE] Blank id -> returning null");
            return null;
         }
    return userConnector.deleteUserById(id).user();
  }

}
