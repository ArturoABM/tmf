package mx.att.digital.api.tmf632.error.exception;

import mx.att.digital.api.tmf632.models.enums.ResultCode;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Balance platform connection error exception more test.
 */
class BalancePlatformConnectionErrorExceptionMoreTest {

    /**
     * Constructor sets cause and default code reason.
     */
    @Test
  void constructor_sets_cause_and_default_code_reason() {
    RestClientException cause = new RestClientException("downstream");
    BalancePlatformConnectionErrorException ex = new BalancePlatformConnectionErrorException(cause);

    assertSame(cause, ex.getCause());
    assertNotNull(ex.getCode());
    assertNotNull(ex.getReason());
    assertFalse(ex.getCode().isEmpty());
    assertFalse(ex.getReason().isEmpty());

    // If enums are wired as in source (DECEASED), check values match
    assertEquals(String.valueOf(ResultCode.DECEASED.getCode()), ex.getCode());
    assertEquals(String.valueOf(ResultCode.DECEASED.getMessage()), ex.getReason());
  }
}
