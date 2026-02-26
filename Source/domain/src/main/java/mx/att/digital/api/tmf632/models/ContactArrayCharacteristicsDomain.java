package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

/**
 * The type Contact array characteristics domain.
 */
@Data
public class ContactArrayCharacteristicsDomain extends AbstractCharacteristicDomain {

    private List<ContactDomain> value;

}
