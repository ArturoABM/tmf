package mx.att.digital.api.tmf632.models;

import java.util.List;
import lombok.*;

/**
 * The type Individual request.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class IndividualRequest extends AbstractPartyRequest {
  private String id;
  private String status;
  private String birthDate;
  private String givenName;
  private String preferredGivenName;
  private String familyName;
  private String fullName;
  private List<AbstractPartyCharacteristicRequest> partyCharacteristic;
  private List<ContactMedium> contactMedium;
}
