package mx.att.digital.api.tmf632.models;

import java.util.ArrayList;
import java.util.List;

import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;

/**
 * The type User connector mock.
 */
public class UserConnectorMock {

    /**
     * Get user by id user connector get response.
     *
     * @return the user connector get response
     */
    public static UserConnectorGetResponse getUserById(){

           ContactUserConnector contact1 = new ContactUserConnector("1", "Val Yañez",
                               "5515100151", true, "2022-12-06T14:53:00Z",
                                  "2022-12-06T14:55:00Z");
            ContactUserConnector contact2 = new ContactUserConnector("2", "Yuls Yañez",
                               "5518202020", true, "2022-12-06T14:58:00Z",
                                  "2022-12-06T15:52:00Z");
           List<ContactUserConnector> contacts = new ArrayList<>();
           contacts.add(contact1);
           contacts.add(contact2);

           ConsentUserConnector consent1 = new ConsentUserConnector("Login app", "check screen",
                                    "granted", "2022-12-06T19:52:00Z", "2022-12-06T19:52:00Z");
           ConsentUserConnector consent2 = new ConsentUserConnector("Purchase offer", "06500",
                                    "pending", "2022-12-06T19:54:00Z", "2022-12-06T19:55:00Z");
            List<ConsentUserConnector> consents = new ArrayList<>();
           consents.add(consent1);
           consents.add(consent2);

        AddressUserConnector address1 = new AddressUserConnector("Casa principal", "06500",
                           "Cuauhtemoc", "Ciudad de Mexico", "Cuauhtemoc",
                        "Rio Lerma 232",
                            "Esta en Paseo de la Reforma, cerca de la Fuente de la Diana Cazadora" ,
                              true, "2022-12-06T14:52:00Z" , "2022-12-06T14:52:00Z");

        AddressUserConnector address2 = new AddressUserConnector("Trabajo", "54030",
                         "Tlalnepantla de Baz", "Estado de Mexico", "Tlalnepantla de Baz",
                       "Filiberto Gomez #48-A", "Frente a la clinica 21 del IMSS" ,
                             false, "2022-12-06T14:52:00Z" , "2022-12-06T14:52:00Z");

        List<AddressUserConnector>  addresses = new ArrayList<>();
            addresses.add(address1);
            addresses.add(address2);

        List<String>  interestedTAGs = new ArrayList<>();
            interestedTAGs.add("Celulares");
            interestedTAGs.add("Ofertas");
            interestedTAGs.add("Viajes");

        UserConnector user = new UserConnector(
                    "0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8",
                    "5530305696",
                    "mb837p@hotmail.com",
                    true,
                    interestedTAGs,
                    true,
                    true,
                    "2022-12-06T14:52:00Z",
                    "2022-12-06T14:52:00Z",
                    addresses,
                    consents,
                    contacts
            );

            return new UserConnectorGetResponse(user);

    }

    /**
     * Delete user user connector delete response.
     *
     * @return the user connector delete response
     */
    public static UserConnectorDeleteResponse deleteUser(){
           UserConnectorDelete user = new UserConnectorDelete("00", "User deleted successfully",
                                                   "0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8");
           return new UserConnectorDeleteResponse(user);

    }

}
