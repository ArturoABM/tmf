package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

/**
 * The type Consent array characteristics domain.
 */
@Data
public class ConsentArrayCharacteristicsDomain extends AbstractCharacteristicDomain {

    private List<ConsentDomain> value;

}
