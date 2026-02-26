package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.*;
import lombok.*;


/**
 * The type Party request.
 */
@JsonTypeInfo(
  use = JsonTypeInfo.Id.NAME,
  include = JsonTypeInfo.As.PROPERTY,
  property = "@type",
  visible = true
)
@JsonSubTypes({
  @JsonSubTypes.Type(value = IndividualRequest.class, name = "Individual")
})
@Data @NoArgsConstructor @AllArgsConstructor
public abstract class AbstractPartyRequest {
  @JsonProperty("@type") private String type;
  @JsonProperty("@baseType") private String baseType;
  @JsonProperty("@schemaLocation")  private String schemaLocation;
  @JsonProperty("href") private String href;
}