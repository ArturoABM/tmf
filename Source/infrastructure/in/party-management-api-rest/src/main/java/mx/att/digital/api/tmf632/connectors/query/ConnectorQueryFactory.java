package mx.att.digital.api.tmf632.connectors.query;

import org.springframework.stereotype.Component;

/**
 * Canonical builder for connector query paths, per Reporte 632.
 * - Individual prepaid:  customer?objectId=0-1-5-{id}
 * - Individual pospaid & Organization: customer?customerid={id}
 */
@Component
public class ConnectorQueryFactory {

    /**
     * Builds the query path for prepaid individual customers.
     * Format: "customer?objectId=0-1-5-{id}"
     *
     * @param rawId the raw customer identifier
     * @return the formatted prepaid query path
     */
    public String buildPrepaidPath(String rawId) {
    String id = sanitize(rawId);
    return "customer?objectId=0-1-5-" + (id == null ? "" : id);
  }

    /**
     * Builds the query path for pospaid individual and organization customers.
     * Format: "customer?customerid={id}"
     *
     * @param rawId the raw customer identifier
     * @return the formatted pospaid query path
     */
    public String buildPospaidPath(String rawId) {
    String id = sanitize(rawId);
    return "customer?customerid=" + (id == null ? "" : id);
  }

    /**
     * Joins a base URL with a path, ensuring no double slashes in the result.
     * This utility method properly concatenates URL segments.
     *
     * @param baseUrl the base URL (may end with or without slash)
     * @param path    the path to append (may start with or without slash)
     * @return the joined URL string
     */
    public String join(String baseUrl, String path) {
    if (baseUrl == null) return path;
    String b = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length()-1) : baseUrl;
    String p = (path == null) ? "" : (path.startsWith("/") ? path.substring(1) : path);
    return b + "/" + p;
  }

  private String sanitize(String s) {
    if (s == null) return null;
    String t = s.trim();
    return t.isEmpty() ? null : t;
  }
}
