package mx.att.digital.api.tmf632.models;

import java.util.List;
import java.util.Map;

import lombok.*;

/**
 * The type Object array characteristic.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class ObjectArrayCharacteristic extends AbstractPartyCharacteristicRequest {

  private List<Map<String, Object>> value;

}
