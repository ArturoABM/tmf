package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * The type User connector record.
 */
@Data
@Setter
@Getter
public class UserConnectorContacts {

    /**
     * The type User connector get response.
     */
    public record UserConnectorContactsObj(
               UserConnectorCont user    
        ){}

    /**
     * The type User connector.
     */
    public record UserConnectorCont(
                String userId,
                List<ContactUserConnector> contacts

        ){}

}
