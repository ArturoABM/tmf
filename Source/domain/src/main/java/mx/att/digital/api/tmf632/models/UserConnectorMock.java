package mx.att.digital.api.tmf632.models;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;

@Slf4j
public class UserConnectorMock {

    public static UserConnectorGetResponse resp;
    public static UserConnector user;
    public static List<String> interestedTAGs;
    public static AddressUserConnector address1;
    public static AddressUserConnector address2;
    public static List<AddressUserConnector> addresses;
    public static ConsentUserConnector consent1;
    public static ConsentUserConnector consent2;
    public static List<ConsentUserConnector> consents;
    public static ContactUserConnector contact1;
    public static ContactUserConnector contact2;
    public static List<ContactUserConnector> contacts;
    public static ObjectMapper mapper;

    
    public static UserConnectorGetResponse getUserById(){
             
           contact1 = new ContactUserConnector("1", "Val Yañez", "5515100151", true, "2022-12-06T14:52:00Z", "2022-12-06T14:52:00Z");
           contact2 = new ContactUserConnector("2", "Yuls Yañez", "5518202020", true, "2022-12-06T14:52:00Z", "2022-12-06T14:52:00Z");
           contacts = new ArrayList<>();
           contacts.add(contact1);
           contacts.add(contact2);

           consent1 = new ConsentUserConnector("Login app", "check screen", "granted", "2022-12-06T14:52:00Z", "2022-12-06T14:52:00Z");
           consent2 = new ConsentUserConnector("Purchase offer", "06500", "pending", "2022-12-06T14:52:00Z", "2022-12-06T14:52:00Z");
           consents = new ArrayList<>();
           consents.add(consent1);
           consents.add(consent2);

           address1 = new AddressUserConnector("Casa principal", "06500", "Cuauhtemoc", "Ciudad de Mexico", "Cuauhtemoc", "Rio Lerma 232",
                                               "Esta en Paseo de la Reforma, cerca de la Fuente de la Diana Cazadora" , true, "2022-12-06T14:52:00Z" , "2022-12-06T14:52:00Z"); 
                                               
           address2 = new AddressUserConnector("Trabajo", "54030", "Tlalnepantla de Baz", "Estado de Mexico", "Tlalnepantla de Baz", "Filiberto Gomez #48-A",
                                               "Frente a la clinica 21 del IMSS" , false, "2022-12-06T14:52:00Z" , "2022-12-06T14:52:00Z");                           
           
            addresses = new ArrayList<>();
            addresses.add(address1);
            addresses.add(address2);

            interestedTAGs = new ArrayList<>();
            interestedTAGs.add("Celulares");
            interestedTAGs.add("Ofertas");
            interestedTAGs.add("Viajes");

            user = new UserConnector(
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

    public static UserConnectorDeleteResponse deleteUser(){
           UserConnectorDelete user = new UserConnectorDelete("00", "User deleted successfully","0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8");
           return new UserConnectorDeleteResponse(user);

    }

}
