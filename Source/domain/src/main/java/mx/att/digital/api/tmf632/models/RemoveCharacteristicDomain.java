package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoveCharacteristicDomain extends AbstractCharacteristicDomain{

     private List<RemoveDomain> value;


}
