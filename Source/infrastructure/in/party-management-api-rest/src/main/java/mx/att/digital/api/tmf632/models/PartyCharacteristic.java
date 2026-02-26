package mx.att.digital.api.tmf632.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Party characteristic.
 */
@Getter
@Setter
public class PartyCharacteristic {

    @JsonProperty("@type")
    private String type;
    private String valueType;
    private String name;
    private List<?> value;

}
