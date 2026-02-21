package mx.att.digital.api.tmf632.models;

import java.util.List;
import lombok.*;


/**
 * The type String array characteristic.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class StringArrayCharacteristic extends AbstractPartyCharacteristicRequest {

  private List<String> value;
  
}


