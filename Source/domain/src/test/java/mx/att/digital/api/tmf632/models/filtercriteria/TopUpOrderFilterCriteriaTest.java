package mx.att.digital.api.tmf632.models.filtercriteria;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Top up order filter criteria test.
 */
class TopUpOrderFilterCriteriaTest {

    /**
     * Builder sets audit fields.
     */
    @Test
  void builder_sets_audit_fields() {
    OffsetDateTime now = OffsetDateTime.now();
    TopUpOrderFilterCriteria f = TopUpOrderFilterCriteria.builder()
        .createdAt(now)
        .modifiedAt(now)
        .createdBy("tester")
        .modifiedBy("tester")
        .build();

    assertEquals(now, f.getCreatedAt());
    assertEquals(now, f.getModifiedAt());
    assertEquals("tester", f.getCreatedBy());
    assertEquals("tester", f.getModifiedBy());
  }
}
