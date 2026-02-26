package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Medium characteristic.
 */
@Getter
@Setter
public class MediumCharacteristicDomain {

    @JsonProperty("@type")
    private String type;
    private String neighborhood;
    private String municipality;
    private String reference;

}
