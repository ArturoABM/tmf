package mx.att.digital.api.tmf632.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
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
                return safeGet(() -> postpaid.retrieveIndividual(id));
            case "PREPAID":
                return safeGet(() -> prepaid.retrieveIndividual(id));
            default:
                IndividualDomain p = safeGet(() -> postpaid.retrieveIndividual(id));
                if (p != null) {
                    return p;
                }
                return safeGet(() -> prepaid.retrieveIndividual(id));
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
                return safeGet(() -> postpaid.retrieveOrganization(id));
            case "PREPAID":
                return safeGet(() -> prepaid.retrieveOrganization(id));
            default:
                OrganizationDomain org = safeGet(() -> postpaid.retrieveOrganization(id));
                if (org != null) {
                    return org;
                }
                return safeGet(() -> prepaid.retrieveOrganization(id));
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
                return safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));
            case "PREPAID":
                return safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
            default:
                IndividualDomain p = safeGet(() -> postpaid.retrieveIndividualByCustomerdn(msisdn));
                if (p != null) {
                    return p;
                }
                return safeGet(() -> prepaid.retrieveIndividualByMdn(msisdn));
        }
    }

    @SuppressWarnings("java:S1166")
    private <T> T safeGet(SupplierWithException<T> supplier) {
        try {
            return supplier.get();
        } catch (ConnectorRequestException e) {
            log.error("[USE CASE] Connector error: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.error("[USE CASE] Runtime error: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("[USE CASE] Unexpected checked error: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            throw new ConnectorRequestException(
                    "Unexpected error in downstream connector",
                    "connector call failed",
                    e);
        }
    }

    @FunctionalInterface
    private interface SupplierWithException<T> {
        T get();
    }
}
