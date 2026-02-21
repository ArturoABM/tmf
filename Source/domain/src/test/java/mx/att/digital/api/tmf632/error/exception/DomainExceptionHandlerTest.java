package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The Class DomainExceptionHandlerTest.
 */
class DomainExceptionHandlerTest {

	/** The handler. */
	private DomainExceptionHandler handler;

 /** The closeable. */
 private AutoCloseable closeable;

    /**
     * Setup.
     */
    @BeforeEach
 void setup() {
     handler = new DomainExceptionHandler();
 }

    /**
     * Tear down.
     *
     * @throws Exception the exception
     */
    @AfterEach
 void tearDown() throws Exception {
        // no-op
    }

    /**
     * Test handle validation exceptions.
     *
     * @throws Exception the exception
     */
    @Test
 void testHandleValidationExceptions() throws Exception {
        // Construir un BindingResult real con errores de campo
        Object target = new Object();
        BeanPropertyBindingResult realBindingResult = new BeanPropertyBindingResult(target, "objectName");
        FieldError fieldError1 = new FieldError("objectName", "field1", "must not be null");
        FieldError fieldError2 = new FieldError("objectName", "field2", "size must be between 1 and 10");
        realBindingResult.addError(fieldError1);
        realBindingResult.addError(fieldError2);

        MethodParameter methodParameter = null; // no se usa en el handler
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, realBindingResult);

        ResponseEntity<Map<String, Object>> response = handler
                .handleValidationExceptions(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("30", body.get("code"));
		assertEquals("Formato Invalido", body.get("reason"));

		@SuppressWarnings("unchecked")
		Map<String, String> details = (Map<String, String>) body.get("details");
		assertEquals(2, details.size());
		assertEquals("must not be null", details.get("field1"));
		assertEquals("size must be between 1 and 10", details.get("field2"));
	}

    /**
     * Test handle validation exception.
     */
    @Test
	void testHandleValidationException() {
		ValidationResponseException ex = new ValidationResponseException("20", "Invalid Data", "invalid");

		ResponseEntity<Map<String, Object>> response = handler.handleValidationException(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("20", body.get("code"));
		assertEquals("Invalid Data", body.get("reason"));
		assertEquals("invalid", body.get("details"));
	}

    /**
     * Test handle all exceptions.
     */
    @Test
	void testHandleAllExceptions() {
		Exception ex = new Exception("Some internal error");

		ResponseEntity<Map<String, Object>> response = handler.handleAllExceptions(ex);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("500", body.get("code"));
		assertEquals("Error interno del servidor", body.get("reason"));
		assertEquals("Some internal error", body.get("details"));
	}

    /**
     * Test handle validation exceptions with no errors.
     *
     * @throws Exception the exception
     */
    @Test
	void testHandleValidationExceptionsWithNoErrors() throws Exception {
		Object target = new Object();
		BeanPropertyBindingResult realBindingResult = new BeanPropertyBindingResult(target, "objectName");
		// No agregamos errores

		MethodParameter methodParameter = null;
		MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, realBindingResult);

		ResponseEntity<Map<String, Object>> response = handler.handleValidationExceptions(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("30", body.get("code"));
		assertEquals("Formato Invalido", body.get("reason"));

		@SuppressWarnings("unchecked")
		Map<String, String> details = (Map<String, String>) body.get("details");
		assertEquals(0, details.size());
	}

    /**
     * Test handle validation exceptions with single error.
     *
     * @throws Exception the exception
     */
    @Test
	void testHandleValidationExceptionsWithSingleError() throws Exception {
		Object target = new Object();
		BeanPropertyBindingResult realBindingResult = new BeanPropertyBindingResult(target, "objectName");
		FieldError fieldError = new FieldError("objectName", "email", "must be a valid email");
		realBindingResult.addError(fieldError);

		MethodParameter methodParameter = null;
		MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, realBindingResult);

		ResponseEntity<Map<String, Object>> response = handler.handleValidationExceptions(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("30", body.get("code"));

		@SuppressWarnings("unchecked")
		Map<String, String> details = (Map<String, String>) body.get("details");
		assertEquals(1, details.size());
		assertEquals("must be a valid email", details.get("email"));
	}

    /**
     * Test handle validation exception with null details.
     */
    @Test
	void testHandleValidationExceptionWithNullDetails() {
		ValidationResponseException ex = new ValidationResponseException("40", "Validation Error", null);

		ResponseEntity<Map<String, Object>> response = handler.handleValidationException(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("40", body.get("code"));
		assertEquals("Validation Error", body.get("reason"));
		assertEquals(null, body.get("details"));
	}

    /**
     * Test handle validation exception with empty code.
     */
    @Test
	void testHandleValidationExceptionWithEmptyCode() {
		ValidationResponseException ex = new ValidationResponseException("", "Empty Code Error", "empty");

		ResponseEntity<Map<String, Object>> response = handler.handleValidationException(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("", body.get("code"));
		assertEquals("Empty Code Error", body.get("reason"));
	}

    /**
     * Test handle all exceptions with null message.
     */
    @Test
	void testHandleAllExceptionsWithNullMessage() {
		Exception ex = new Exception((String) null);

		ResponseEntity<Map<String, Object>> response = handler.handleAllExceptions(ex);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("500", body.get("code"));
		assertEquals("Error interno del servidor", body.get("reason"));
		assertEquals(null, body.get("details"));
	}

    /**
     * Test handle all exceptions with runtime exception.
     */
    @Test
	void testHandleAllExceptionsWithRuntimeException() {
		RuntimeException ex = new RuntimeException("Runtime error occurred");

		ResponseEntity<Map<String, Object>> response = handler.handleAllExceptions(ex);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("500", body.get("code"));
		assertEquals("Error interno del servidor", body.get("reason"));
		assertEquals("Runtime error occurred", body.get("details"));
	}

    /**
     * Test handle all exceptions with illegal argument exception.
     */
    @Test
	void testHandleAllExceptionsWithIllegalArgumentException() {
		IllegalArgumentException ex = new IllegalArgumentException("Invalid argument provided");

		ResponseEntity<Map<String, Object>> response = handler.handleAllExceptions(ex);

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("500", body.get("code"));
		assertEquals("Error interno del servidor", body.get("reason"));
		assertEquals("Invalid argument provided", body.get("details"));
	}

    /**
     * Test handle validation exceptions with multiple field errors.
     *
     * @throws Exception the exception
     */
    @Test
	void testHandleValidationExceptionsWithMultipleFieldErrors() throws Exception {
		Object target = new Object();
		BeanPropertyBindingResult realBindingResult = new BeanPropertyBindingResult(target, "user");
		realBindingResult.addError(new FieldError("user", "username", "must not be blank"));
		realBindingResult.addError(new FieldError("user", "password", "must be at least 8 characters"));
		realBindingResult.addError(new FieldError("user", "age", "must be greater than 0"));

		MethodParameter methodParameter = null;
		MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, realBindingResult);

		ResponseEntity<Map<String, Object>> response = handler.handleValidationExceptions(ex);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

		Map<String, Object> body = response.getBody();
		assertNotNull(body);
		assertEquals("30", body.get("code"));

		@SuppressWarnings("unchecked")
		Map<String, String> details = (Map<String, String>) body.get("details");
		assertEquals(3, details.size());
		assertEquals("must not be blank", details.get("username"));
		assertEquals("must be at least 8 characters", details.get("password"));
		assertEquals("must be greater than 0", details.get("age"));
	}

    /**
     * Test constant values.
     */
    @Test
	void testConstantValues() {
		assertEquals("reason", DomainExceptionHandler.REASON);
		assertEquals("details", DomainExceptionHandler.DETAILS);
		assertEquals("code", DomainExceptionHandler.CODE);
	}
}
