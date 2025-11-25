package mx.att.digital.api.tmf632.config;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration  
public class ConnectorsStubConfig {

  // @Bean  //  DESCOMENTAR ESTA LÍNEA
  // @ConditionalOnMissingBean(PostpaidConnectorPort.class)
  // PostpaidConnectorPort postpaidConnectorStub() {
  //   return new PostpaidConnectorPort() {
  //     @Override
  //     public IndividualDomain retrieveIndividual(String id) {
  //       IndividualDomain ind = new IndividualDomain();
  //       try { ind.getClass().getMethod("setId", String.class).invoke(ind, id); } catch (Exception ignored) {}
  //       try { ind.getClass().getMethod("setName", String.class).invoke(ind, "Juan Pérez (POSTPAID)"); } catch (Exception ignored) {}
  //       try { ind.getClass().getMethod("setStatus", String.class).invoke(ind, "active"); } catch (Exception ignored) {}
  //       return ind;
  //     }
  //     @Override
  //     public OrganizationDomain retrieveOrganization(String id) {
  //       OrganizationDomain org = new OrganizationDomain();
  //       try { org.getClass().getMethod("setId", String.class).invoke(org, id); } catch (Exception ignored) {}
  //       try { org.getClass().getMethod("setName", String.class).invoke(org, "ACME S.A. de C.V. (POSTPAID)"); } catch (Exception ignored) {}
  //       try { org.getClass().getMethod("setStatus", String.class).invoke(org, "active"); } catch (Exception ignored) {}
  //       try { org.getClass().getMethod("setIsLegalEntity", boolean.class).invoke(org, true); } catch (Exception ignored) {}
  //       return org;
  //     }
  //   };
  // }

  // @Bean  // DESCOMENTAR ESTA LÍNEA
  // @ConditionalOnMissingBean(PrepaidConnectorPort.class)
  // PrepaidConnectorPort prepaidConnectorStub() {
  //   return new PrepaidConnectorPort() {
  //     @Override
  //     public IndividualDomain retrieveIndividual(String id) {
  //       IndividualDomain ind = new IndividualDomain();
  //       try { ind.getClass().getMethod("setId", String.class).invoke(ind, id); } catch (Exception ignored) {}
  //       try { ind.getClass().getMethod("setName", String.class).invoke(ind, "Juan Pérez (PREPAID)"); } catch (Exception ignored) {}
  //       try { ind.getClass().getMethod("setStatus", String.class).invoke(ind, "active"); } catch (Exception ignored) {}
  //       return ind;
  //     }
  //     @Override
  //     public OrganizationDomain retrieveOrganization(String id) {
  //       OrganizationDomain org = new OrganizationDomain();
  //       try { org.getClass().getMethod("setId", String.class).invoke(org, id); } catch (Exception ignored) {}
  //       try { org.getClass().getMethod("setName", String.class).invoke(org, "ACME S.A. de C.V. (PREPAID)"); } catch (Exception ignored) {}
  //       try { org.getClass().getMethod("setStatus", String.class).invoke(org, "active"); } catch (Exception ignored) {}
  //       try {
  //           org.getClass().getMethod("setIsLegalEntity", boolean.class).invoke(org, true);
  //       } catch (Exception ignored) { /* Skip invocation error */ }
  //       return org;
  //     }
  //   };
  // }
}