package mx.att.digital.api.tmf632.routing;

import java.util.zip.CRC32;

public final class RoutingRules {
  private RoutingRules() {}

  /** Deterministic rule for mocks: CRC32(id) % 2 == 0 -> postpaid (Amdocs), else prepaid (Matrixx). */
  public static String platformFor(String id) {
    if (id == null) return "postpaid";
    CRC32 crc = new CRC32();
    crc.update(id.getBytes());
    long v = crc.getValue();
    return (v % 2 == 0) ? "postpaid" : "prepaid";
  }
}
