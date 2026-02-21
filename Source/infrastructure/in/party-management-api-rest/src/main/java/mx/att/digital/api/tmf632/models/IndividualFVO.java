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

    /**
     * Instantiates a new Individual fvo.
     */
    public IndividualFVO() {}

    /**
     * Gets id.
     *
     * @return the id
     */
    public String getId() { return id; }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(String id) { this.id = id; }

    /**
     * Gets type.
     *
     * @return the type
     */
    public String getType() { return type; }

    /**
     * Sets type.
     *
     * @param type the type
     */
    public void setType(String type) { this.type = type; }

    /**
     * Gets base type.
     *
     * @return the base type
     */
    public String getBaseType() { return baseType; }

    /**
     * Sets base type.
     *
     * @param baseType the base type
     */
    public void setBaseType(String baseType) { this.baseType = baseType; }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() { return name; }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) { this.name = name; }

    /**
     * Gets status.
     *
     * @return the status
     */
    public String getStatus() { return status; }

    /**
     * Sets status.
     *
     * @param status the status
     */
    public void setStatus(String status) { this.status = status; }

    /**
     * Gets contact medium.
     *
     * @return the contact medium
     */
    public List<Map<String, Object>> getContactMedium() { return contactMedium; }

    /**
     * Sets contact medium.
     *
     * @param contactMedium the contact medium
     */
    public void setContactMedium(List<Map<String, Object>> contactMedium) { this.contactMedium = contactMedium; }
}
