package mx.att.digital.api.tmf632.models;

import lombok.*;

/**
 * The type String characteristic.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class StringCharacteristic extends AbstractPartyCharacteristicRequest {

  private String value;
  
}
