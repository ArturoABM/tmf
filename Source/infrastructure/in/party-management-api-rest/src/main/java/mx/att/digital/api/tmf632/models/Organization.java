package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Represents an organization party in the TMF632 Party Management API.
 * An organization is a legal entity that may have multiple characteristics,
 * contact points, and external references. This model follows the TMF632
 * specification for organization party representation.
 */
public class Organization {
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
    private boolean isLegalEntity;
    private String tradingName;
    private List<Map<String, Object>> contactMedium;
    private List<Map<String, Object>> characteristic;
    private TimePeriod existsDuring;
    private List<ExternalReference> externalReference;

    /**
     * Represents a time period with start and end date/time.
     * Used to specify when an organization exists or is valid.
     */
    public static class TimePeriod {
        private String startDateTime;
        private String endDateTime;
        public String getStartDateTime() { return startDateTime; }
        public void setStartDateTime(String startDateTime) { this.startDateTime = startDateTime; }
        public String getEndDateTime() { return endDateTime; }
        public void setEndDateTime(String endDateTime) { this.endDateTime = endDateTime; }
    }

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

    public boolean getIsLegalEntity() { return isLegalEntity; }
    public void setIsLegalEntity(boolean isLegalEntity) { this.isLegalEntity = isLegalEntity; }

    public String getTradingName() { return tradingName; }
    public void setTradingName(String tradingName) { this.tradingName = tradingName; }

    public List<Map<String, Object>> getContactMedium() { return contactMedium; }
    public void setContactMedium(List<Map<String, Object>> contactMedium) { this.contactMedium = contactMedium; }

    public List<Map<String, Object>> getCharacteristic() { return characteristic; }
    public void setCharacteristic(List<Map<String, Object>> characteristic) { this.characteristic = characteristic; }

    public TimePeriod getExistsDuring() { return existsDuring; }
    public void setExistsDuring(TimePeriod existsDuring) { this.existsDuring = existsDuring; }

    public List<ExternalReference> getExternalReference() { return externalReference; }
    public void setExternalReference(List<ExternalReference> externalReference)
    { this.externalReference = externalReference; }
}
