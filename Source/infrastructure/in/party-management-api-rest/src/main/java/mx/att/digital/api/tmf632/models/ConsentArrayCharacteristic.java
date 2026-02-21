package mx.att.digital.api.tmf632.models;

import java.util.List;
import java.util.Map;

import lombok.*;

/**
 * The type Consent array characteristic.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class ConsentArrayCharacteristic extends AbstractPartyCharacteristicRequest {

  private List<Map<String, Consent>> value;

}