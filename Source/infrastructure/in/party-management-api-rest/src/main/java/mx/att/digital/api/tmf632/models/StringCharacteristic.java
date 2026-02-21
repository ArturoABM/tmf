package mx.att.digital.api.tmf632.models;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class StringCharacteristic extends PartyCharacteristicRequest {

  private String value;
  
}
