package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class RemoveDomain {

       private String operation;
       private List<RemoveItemDomain> items;

}
