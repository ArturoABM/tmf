package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.*;
import lombok.*;

/**
 * The type Party characteristic request.
 */
@JsonTypeInfo(
  use = JsonTypeInfo.Id.NAME,
  include = JsonTypeInfo.As.PROPERTY,
  property = "@type"
)
@JsonSubTypes({
  @JsonSubTypes.Type(value = StringArrayCharacteristic.class, name = "StringArrayCharacteristic"),
  @JsonSubTypes.Type(value = StringCharacteristic.class,      name = "StringCharacteristic"),
  @JsonSubTypes.Type(value = ObjectArrayCharacteristic.class, name = "ObjectArrayCharacteristic")
})
@Data @NoArgsConstructor @AllArgsConstructor
public abstract class AbstractPartyCharacteristicRequest {
  @JsonProperty("@type") 
  private String type;
  private String valueType;
  private String name;
}
