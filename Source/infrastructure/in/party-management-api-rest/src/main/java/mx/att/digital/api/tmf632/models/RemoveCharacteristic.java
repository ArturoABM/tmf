package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class RemoveCharacteristic  extends AbstractPartyCharacteristicRequest{

    private Remove value;

}
