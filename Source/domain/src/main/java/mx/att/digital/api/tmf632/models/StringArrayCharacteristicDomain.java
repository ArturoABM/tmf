package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

@Data
public class StringArrayCharacteristicDomain extends AbstractCharacteristicDomain{

    private List<String> value;

}
