package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationDomain {
  private String id;
  private String type;      // "@type"
  private String baseType;  // "@baseType"
  private String name;
  private String status;
  private boolean isLegalEntity;
}
