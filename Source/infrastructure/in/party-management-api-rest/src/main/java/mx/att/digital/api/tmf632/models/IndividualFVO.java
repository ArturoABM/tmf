package mx.att.digital.api.tmf632.models;

import java.util.List;
import java.util.Map;

/**
 * Minimal FVO (Full View Object) for requests/mapping to domain.
 * Keep fields generic; adjust as the OpenAPI model evolves.
 */
public class IndividualFVO {
    private String id;
    private String type;
    private String baseType;
    private String name;
    private String status;
    private List<Map<String, Object>> contactMedium;

    public IndividualFVO() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBaseType() { return baseType; }
    public void setBaseType(String baseType) { this.baseType = baseType; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Map<String, Object>> getContactMedium() { return contactMedium; }
    public void setContactMedium(List<Map<String, Object>> contactMedium) { this.contactMedium = contactMedium; }
}
