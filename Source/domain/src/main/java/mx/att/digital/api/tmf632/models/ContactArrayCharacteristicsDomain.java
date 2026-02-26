package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

@Data
public class ContactArrayCharacteristicsDomain extends AbstractCharacteristicDomain {

    private List<ContactDomain> value;

}
