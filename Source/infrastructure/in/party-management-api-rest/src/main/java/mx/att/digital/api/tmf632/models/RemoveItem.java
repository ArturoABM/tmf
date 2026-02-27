package mx.att.digital.api.tmf632.models;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class RemoveItem {
    private String contactId;
    private String consentId;
}
