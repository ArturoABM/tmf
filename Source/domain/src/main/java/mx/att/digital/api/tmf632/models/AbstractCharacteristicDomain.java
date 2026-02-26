package mx.att.digital.api.tmf632.models;

import lombok.Data;

/**
 * The type Party characteristic.
 */
@Data
public abstract class AbstractCharacteristicDomain {

    private String type;
    private String valueType;
    private String name;

}
