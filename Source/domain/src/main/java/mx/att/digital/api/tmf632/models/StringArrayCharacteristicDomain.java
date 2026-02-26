package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

/**
 * The type String array characteristic domain.
 */
@Data
public class StringArrayCharacteristicDomain extends AbstractCharacteristicDomain{

    private List<String> value;

}
