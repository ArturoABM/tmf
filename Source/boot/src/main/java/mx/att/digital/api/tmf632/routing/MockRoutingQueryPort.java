package mx.att.digital.api.tmf632.routing;

import lombok.RequiredArgsConstructor;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.in.PartyQueryPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
@RequiredArgsConstructor
public class MockRoutingQueryPort implements PartyQueryPort {

  private final PostpaidConnectorPort postpaid;
  private final PrepaidConnectorPort prepaid;

  @Override
  public IndividualDomain retrieveIndividual(String id, String segment) {
    String platform = RoutingRules.platformFor(id);
    return "postpaid".equals(platform) ? postpaid.retrieveIndividual(id) : prepaid.retrieveIndividual(id);
  }

  @Override
  public OrganizationDomain retrieveOrganization(String id, String segment) {
    String platform = RoutingRules.platformFor(id);
    return "postpaid".equals(platform) ? postpaid.retrieveOrganization(id) : prepaid.retrieveOrganization(id);
  }
}
