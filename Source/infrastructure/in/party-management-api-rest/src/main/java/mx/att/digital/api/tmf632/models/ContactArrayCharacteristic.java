package mx.att.digital.api.tmf632.models;

import java.util.List;
import java.util.Map;

import lombok.*;

/**
 * The type Contact array characteristic.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class ContactArrayCharacteristic extends AbstractPartyCharacteristicRequest{

  private List<Map<String, Contact>> value;

}
