package mx.att.digital.api.tmf632.routing;

import java.util.zip.CRC32;

/**
 * Utility class for determining routing rules for party data.
 * Provides deterministic segment selection based on party identifiers.
 */
public final class RoutingRules {
  private RoutingRules() {}

    /**
     * Determines the platform segment for a given party identifier.
     * Uses a deterministic rule based on CRC32 checksum:
     * - Even checksum (% 2 == 0) routes to postpaid (Amdocs)
     * - Odd checksum routes to prepaid (Matrixx)
     *
     * @param id the party identifier
     * @return "postpaid" or "prepaid" segment identifier
     */
    public static String platformFor(String id) {
    if (id == null) {
      return "postpaid";
    }
    CRC32 crc = new CRC32();
    crc.update(id.getBytes());
    long v = crc.getValue();
    return (v % 2 == 0) ? "postpaid" : "prepaid";
  }
}
