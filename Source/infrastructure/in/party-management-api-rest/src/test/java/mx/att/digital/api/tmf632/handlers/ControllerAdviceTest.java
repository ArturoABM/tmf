package mx.att.digital.api.tmf632.handlers;

import mx.att.digital.api.tmf632.error.ErrorResponse;
import mx.att.digital.api.tmf632.error.exception.BalancePlatformConnectionErrorException;
import mx.att.digital.api.tmf632.error.exception.ExternalSystemError;
import mx.att.digital.api.tmf632.error.exception.ValidationResponseException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControllerAdviceTest {

  private final ControllerAdvice advice = new ControllerAdvice();

  @Test
  void handleConnectionErrorException_buildsServiceUnavailableErrorResponse() {
    BalancePlatformConnectionErrorException ex =
        new BalancePlatformConnectionErrorException(new RestClientException("timeout"));

    ResponseEntity<ErrorResponse> response = advice.handleConnectionErrorException(ex);

    assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    ErrorResponse body = response.getBody();
    assertNotNull(body);
    assertEquals(ex.getCode(), body.getCode());
    assertEquals(ex.getReason(), body.getReason());
    assertEquals(ex.getMessage(), body.getMessage());
  }

  @Test
  void handleExternalSystemError_buildsInternalServerErrorResponse() {
    ExternalSystemError ex = new ExternalSystemError("json parse error");

    ResponseEntity<ErrorResponse> response = advice.handleExternalSystemError(ex);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    ErrorResponse body = response.getBody();
    assertNotNull(body);
    assertEquals(ex.getCode(), body.getCode());
    assertEquals(ex.getReason(), body.getReason());
    assertEquals(ex.getMessage(), body.getMessage());
  }

  @Test
  void handleValidationException_buildsBadRequestWithCodeReasonAndDetails() {
    ValidationResponseException ex =
        new ValidationResponseException("30", "Formato Invalido", "Campo X es obligatorio");

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals("30", body.get("code"));
    assertEquals("Formato Invalido", body.get("reason"));
    assertEquals("Campo X es obligatorio", body.get("details"));
  }
}
