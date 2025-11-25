package mx.att.digital.api.tmf632.routing;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;

@Service("mockRoutingQueryPort")
@Profile("mock")
@RequiredArgsConstructor
public class MockRoutingQueryPort implements PartyQueryPort {

    @Override
    public IndividualDomain retrieveIndividual(String id, String segment) {
        // mock simple: devolver null o un dummy si lo necesitas
        return null;
    }

    @Override
    public OrganizationDomain retrieveOrganization(String id, String fields) {
        return null;
    }
}
