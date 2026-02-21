package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Represents an individual party in the TMF632 Party Management API.
 * An individual is a single human being (a party characterized as a person).
 * This model follows the TMF632 specification for individual party representation.
 */
public class Individual {
    private String id;

    @JsonProperty("@type")
    private String type;

    @JsonProperty("@baseType")
    private String baseType;

    @JsonProperty("@schemaLocation")
    private String schemaLocation;

    @JsonProperty("href")
    private String href;

    private String name;
    private String status;
    private List<Map<String, Object>> contactMedium;
    private List<Map<String, Object>> characteristic;
    private List<ExternalReference> externalReference;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBaseType() { return baseType; }
    public void setBaseType(String baseType) { this.baseType = baseType; }

    public String getSchemaLocation() { return schemaLocation; }
    public void setSchemaLocation(String schemaLocation) { this.schemaLocation = schemaLocation; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Map<String, Object>> getContactMedium() { return contactMedium; }
    public void setContactMedium(List<Map<String, Object>> contactMedium) { this.contactMedium = contactMedium; }

    public List<Map<String, Object>> getCharacteristic() { return characteristic; }
    public void setCharacteristic(List<Map<String, Object>> characteristic) { this.characteristic = characteristic; }

    public List<ExternalReference> getExternalReference() { return externalReference; }
    public void setExternalReference(List<ExternalReference> externalReference)
    { this.externalReference = externalReference; }
}
