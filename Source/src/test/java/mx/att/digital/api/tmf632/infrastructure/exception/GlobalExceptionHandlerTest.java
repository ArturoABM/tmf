package mx.att.digital.api.tmf632.infrastructure.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Set;

import mx.att.digital.api.tmf632.domain.constants.Constants;
import mx.att.digital.api.tmf632.domain.enums.BuilderErrorEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void missingHeader() {
        var ex = mock(MissingRequestHeaderException.class);
        when(ex.getHeaderName()).thenReturn("X-Header");
        when(ex.getMessage()).thenReturn("msg");
        ResponseEntity<ResponseException> resp = handler.handleConstraintViolation(ex);
        assertTrue(resp.getStatusCode().toString().contains(BuilderErrorEnum.MISSING_REQUIRED_PARAM.getHttpStatus().toString()));
        assertEquals("-1X-Header", resp.getBody().getMessage());
    }

    @Test
    void methodNotSupported() {
        var ex = mock(HttpRequestMethodNotSupportedException.class);
        when(ex.getMethod()).thenReturn("PUT");
        when(ex.getMessage()).thenReturn("msg");
        ResponseEntity<ResponseException> resp = handler
                .handleHttpRequestMethodNotSupportedException(ex);
        assertTrue(resp.getStatusCode().toString().contains(BuilderErrorEnum.MISSING_REQUIRED_PARAM.getHttpStatus().toString()));
        assertEquals("-1PUT", resp.getBody().getMessage());
    }

    @Test
    void unrecognizedProperty() {
        var ex = new UnrecognizedPropertyException(
                "bad", null, null, "fieldX", null);
        ResponseEntity<ResponseException> resp =
                handler.handleUnrecognizedPropertyExceptionResponse(ex);
        assertTrue(resp.getStatusCode().toString().contains(BuilderErrorEnum.MISSING_REQUIRED_PARAM.getHttpStatus().toString()));
        assertEquals("-1fieldX", resp.getBody().getMessage());
    }

    @Test
    void validationException_missingAndFormatting() {
        var ex = mock(MethodArgumentNotValidException.class);
        var br = mock(BindingResult.class);
        var fe1 = new FieldError("o","f", Constants.ContentError.BODY_INCOMPLETE_PARAMS);
        when(br.getFieldErrors()).thenReturn(List.of(fe1));
        when(ex.getBindingResult()).thenReturn(br);

        var resp = handler.handleValidationException(ex);
        assertTrue(resp.getStatusCode().toString().contains(BuilderErrorEnum.MISSING_REQUIRED_PARAM.getHttpStatus().toString()));
        assertFalse(resp.getBody().getMessage().contains("FieldError"));
    }

    @Test
    void runtimeException_notConnected_and_formatting_and_default() {
        // not connected
        var ex1 = new RuntimeException("Connection refused");
        var r1 = handler.handleRuntimeExceptionResponse(ex1);
        assertTrue(r1.getStatusCode().toString().contains(BuilderErrorEnum.NOT_CONNECTED.getHttpStatus().toString()));

        // body formatting
        var cause = new RuntimeException("Duplicate field");
        var ex2 = new RuntimeException(null, cause);
        var r2 = handler.handleRuntimeExceptionResponse(ex2);
        assertTrue(r2.getStatusCode().toString().contains(BuilderErrorEnum.MISSING_REQUIRED_PARAM.getHttpStatus().toString()));

        // default
        var ex3 = new RuntimeException("xyz");
        var r3 = handler.handleRuntimeExceptionResponse(ex3);
        assertTrue(r3.getStatusCode().toString().contains(BuilderErrorEnum.UNEXPECTED_ERROR.getHttpStatus().toString()));
    }

    @Test
    void notFoundException() {
        var ex = new NotFoundException("nope", null);
        var resp = handler.handleRuntimeNotFoundExceptionResponse(ex);

        assertTrue(resp.getStatusCode().toString().contains(BuilderErrorEnum.NOT_FOUND.getHttpStatus().toString()));

        assertEquals("nope", resp.getBody().getMessage());
    }
}
