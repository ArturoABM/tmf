package mx.att.digital.api.tmf632.connectors.query;

import org.springframework.stereotype.Component;

/**
 * Canonical builder for connector query paths, per Reporte 632.
 * - Individual prepaid:  customer?objectId=0-1-5-{id}
 * - Individual pospaid & Organization: customer?customerid={id}
 */
@Component
public class ConnectorQueryFactory {

  /** Prepaid (Individual): "customer?objectId=0-1-5-{id}" */
  public String buildPrepaidPath(String rawId) {
    String id = sanitize(rawId);
    return "customer?objectId=0-1-5-" + (id == null ? "" : id);
  }

  /** Pospaid (Individual/Organization): "customer?customerid={id}" */
  public String buildPospaidPath(String rawId) {
    String id = sanitize(rawId);
    return "customer?customerid=" + (id == null ? "" : id);
  }

  /** Utility: quick URL join (base + path) without double slashes */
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
