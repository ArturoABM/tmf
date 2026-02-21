package mx.att.digital.api.tmf632.models;

import java.util.List;
import java.util.Map;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class ObjectArrayCharacteristic extends PartyCharacteristicRequest {

  private List<Map<String, Object>> value;

}
