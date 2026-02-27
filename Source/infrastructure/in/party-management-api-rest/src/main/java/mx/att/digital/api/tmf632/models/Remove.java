package mx.att.digital.api.tmf632.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class Remove {
       @JsonProperty("@op")
       private String operation;
       private List<RemoveItem> items;

}
