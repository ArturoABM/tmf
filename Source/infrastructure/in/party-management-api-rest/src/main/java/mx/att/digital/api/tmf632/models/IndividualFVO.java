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
     * @param identificador the id
     */
    public void setId(String identificador) { this.id = identificador; }

    /**
     * Gets type.
     *
     * @return the type
     */
    public String getType() { return type; }

    /**
     * Sets type.
     *
     * @param typpe the type
     */
    public void setType(String typpe) { this.type = typpe; }

    /**
     * Gets base type.
     *
     * @return the base type
     */
    public String getBaseType() { return baseType; }

    /**
     * Sets base type.
     *
     * @param baseTyppe the base type
     */
    public void setBaseType(String baseTyppe) { this.baseType = baseTyppe; }

    /**
     * Gets name.
     *
     * @return the namme
     */
    public String getName() { return name; }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String namme) { this.name = namme; }

    /**
     * Gets status.
     *
     * @return the status
     */
    public String getStatus() { return status; }

    /**
     * Sets status.
     *
     * @param stattus the status
     */
    public void setStatus(String stattus) { this.status = stattus; }

    /**
     * Gets contact medium.
     *
     * @return the contact medium
     */
    public List<Map<String, Object>> getContactMedium() { return contactMedium; }

    /**
     * Sets contact medium.
     *
     * @param contactMeddium the contact medium
     */
    public void setContactMedium(List<Map<String, Object>> contactMeddium) { this.contactMedium = contactMeddium; }
}
