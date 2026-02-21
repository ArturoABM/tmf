package mx.att.digital.api.tmf632.handlers;

import mx.att.digital.api.tmf632.error.ErrorResponse;
import mx.att.digital.api.tmf632.error.exception.BalancePlatformConnectionErrorException;
import mx.att.digital.api.tmf632.error.exception.ExternalSystemError;
import mx.att.digital.api.tmf632.error.exception.ValidationResponseException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.client.RestClientException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Controller advice test.
 */
class ControllerAdviceTest {

  private final ControllerAdvice advice = new ControllerAdvice();

    /**
     * Handle connection error exception builds service unavailable error response.
     */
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

    /**
     * Handle external system error builds internal server error response.
     */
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

    /**
     * Handle validation exception builds bad request with code reason and details.
     */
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

    /**
     * Handle connection error exception with null message.
     */
    @Test
  void handleConnectionErrorException_withNullMessage() {
    BalancePlatformConnectionErrorException ex =
        new BalancePlatformConnectionErrorException(new RestClientException(""));

    ResponseEntity<ErrorResponse> response = advice.handleConnectionErrorException(ex);

    assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    assertNotNull(response.getBody());
  }

    /**
     * Handle external system error with empty message.
     */
    @Test
  void handleExternalSystemError_withEmptyMessage() {
    ExternalSystemError ex = new ExternalSystemError("");

    ResponseEntity<ErrorResponse> response = advice.handleExternalSystemError(ex);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    assertNotNull(response.getBody());
  }

    /**
     * Handle validation exception with null details.
     */
    @Test
  void handleValidationException_withNullDetails() {
    ValidationResponseException ex =
        new ValidationResponseException("40", "Error de validación", null);

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals("40", body.get("code"));
    assertEquals("Error de validación", body.get("reason"));
    assertEquals(null, body.get("details"));
  }

    /**
     * Handle validation exception with empty strings.
     */
    @Test
  void handleValidationException_withEmptyStrings() {
    ValidationResponseException ex =
        new ValidationResponseException("", "", "");

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals("", body.get("code"));
    assertEquals("", body.get("reason"));
    assertEquals("", body.get("details"));
  }

    /**
     * Handle validation exception with null code.
     */
    @Test
  void handleValidationException_withNullCode() {
    ValidationResponseException ex =
        new ValidationResponseException(null, "reason", "details");

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals(null, body.get("code"));
    assertEquals("reason", body.get("reason"));
    assertEquals("details", body.get("details"));
  }

    /**
     * Handle validation exception with null reason.
     */
    @Test
  void handleValidationException_withNullReason() {
    ValidationResponseException ex =
        new ValidationResponseException("50", null, "details");

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals("50", body.get("code"));
    assertEquals(null, body.get("reason"));
    assertEquals("details", body.get("details"));
  }

    /**
     * Handle validation exception with all null values.
     */
    @Test
  void handleValidationException_withAllNullValues() {
    ValidationResponseException ex =
        new ValidationResponseException(null, null, null);

    ResponseEntity<Map<String, Object>> response = advice.handleValidationException(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals(null, body.get("code"));
    assertEquals(null, body.get("reason"));
    assertEquals(null, body.get("details"));
  }

    /**
     * Handle connection error exception with different cause.
     */
    @Test
  void handleConnectionErrorException_withDifferentCause() {
    BalancePlatformConnectionErrorException ex =
        new BalancePlatformConnectionErrorException(new RestClientException("Connection refused"));

    ResponseEntity<ErrorResponse> response = advice.handleConnectionErrorException(ex);

    assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    ErrorResponse body = response.getBody();
    assertNotNull(body);
    assertEquals("30", body.getCode());
  }

    /**
     * Handle external system error with null message.
     */
    @Test
  void handleExternalSystemError_withNullMessage() {
    ExternalSystemError ex = new ExternalSystemError((String) null);

    ResponseEntity<ErrorResponse> response = advice.handleExternalSystemError(ex);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    ErrorResponse body = response.getBody();
    assertNotNull(body);
    assertEquals("30", body.getCode());
  }

    /**
     * Handle validation exceptions with field errors.
     *
     * @throws Exception the exception
     */
    @Test
  void handleValidationExceptions_withFieldErrors() throws Exception {
    Object target = new Object();
    BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "testObject");
    bindingResult.addError(new FieldError("testObject", "email", "must be a valid email"));
    bindingResult.addError(new FieldError("testObject", "name", "must not be blank"));

    MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

    ResponseEntity<Map<String, Object>> response = advice.handleValidationExceptions(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);
    assertEquals("30", body.get("code"));
    assertEquals("Formato Invalido", body.get("reason"));

    @SuppressWarnings("unchecked")
    Map<String, String> details = (Map<String, String>) body.get("details");
    assertNotNull(details);
    assertEquals(2, details.size());
    assertEquals("must be a valid email", details.get("email"));
    assertEquals("must not be blank", details.get("name"));
  }

    /**
     * Handle validation exceptions with single field error.
     *
     * @throws Exception the exception
     */
    @Test
  void handleValidationExceptions_withSingleFieldError() throws Exception {
    Object target = new Object();
    BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "testObject");
    bindingResult.addError(new FieldError("testObject", "username", "size must be between 3 and 20"));

    MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

    ResponseEntity<Map<String, Object>> response = advice.handleValidationExceptions(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);

    @SuppressWarnings("unchecked")
    Map<String, String> details = (Map<String, String>) body.get("details");
    assertNotNull(details);
    assertEquals(1, details.size());
    assertTrue(details.containsKey("username"));
  }

    /**
     * Handle validation exceptions with multiple errors on same field.
     *
     * @throws Exception the exception
     */
    @Test
  void handleValidationExceptions_withMultipleErrorsOnSameField() throws Exception {
    Object target = new Object();
    BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "testObject");
    bindingResult.addError(new FieldError("testObject", "password", "must not be blank"));
    bindingResult.addError(new FieldError("testObject", "password", "size must be at least 8"));

    MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

    ResponseEntity<Map<String, Object>> response = advice.handleValidationExceptions(ex);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    Map<String, Object> body = response.getBody();
    assertNotNull(body);

    @SuppressWarnings("unchecked")
    Map<String, String> details = (Map<String, String>) body.get("details");
    assertNotNull(details);
    assertTrue(details.containsKey("password"));
  }
}
