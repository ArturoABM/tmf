package mx.att.digital.api.tmf632.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrepaidAuthInterceptorTest {

    @Mock
    private HttpRequest request;

    @Mock
    private ClientHttpRequestExecution execution;

    @Mock
    private ClientHttpResponse response;

    private PrepaidAuthInterceptor interceptor;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        interceptor = new PrepaidAuthInterceptor("testuser", "testpass");
        headers = new HttpHeaders();
        lenient().when(request.getHeaders()).thenReturn(headers);
    }

    @Test
    void testIntercept_WithPrepaidConnectorUrl_AddsAuthHeader() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/customer-prepaid-connector/customer");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
        assertTrue(authHeader.startsWith("Basic "));

        String expectedCredentials = Base64.getEncoder()
            .encodeToString("testuser:testpass".getBytes(StandardCharsets.UTF_8));
        assertEquals("Basic " + expectedCredentials, authHeader);

        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void testIntercept_WithoutPrepaidConnectorUrl_DoesNotAddAuthHeader() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/other-service/data");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNotNull(result);
        assertFalse(headers.containsKey(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void testIntercept_WithExistingAuthHeader_DoesNotOverride() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/customer-prepaid-connector/customer");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);

        String existingAuth = "Bearer existing-token";
        headers.add(HttpHeaders.AUTHORIZATION, existingAuth);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        assertEquals(existingAuth, headers.getFirst(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void testConstructor_WithNullUsername() {
        // Arrange & Act
        PrepaidAuthInterceptor interceptor = new PrepaidAuthInterceptor(null, "password");

        // Assert
        assertNotNull(interceptor);
    }

    @Test
    void testConstructor_WithNullPassword() {
        // Arrange & Act
        PrepaidAuthInterceptor interceptor = new PrepaidAuthInterceptor("username", null);

        // Assert
        assertNotNull(interceptor);
    }

    @Test
    void testConstructor_WithBothNull() {
        // Arrange & Act
        PrepaidAuthInterceptor interceptor = new PrepaidAuthInterceptor(null, null);

        // Assert
        assertNotNull(interceptor);
    }

    @Test
    void testIntercept_WithEmptyBody() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/customer-prepaid-connector/customer");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);
        byte[] emptyBody = new byte[0];

        // Act
        ClientHttpResponse result = interceptor.intercept(request, emptyBody, execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, emptyBody);
    }

    @Test
    void testIntercept_WithNonEmptyBody() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/customer-prepaid-connector/customer");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);
        byte[] body = "{\"test\":\"data\"}".getBytes();

        // Act
        ClientHttpResponse result = interceptor.intercept(request, body, execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, body);
    }

    @Test
    void testIntercept_WithUrlContainingPrepaidInPath() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/api/customer-prepaid-connector");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void testIntercept_WithUrlContainingPrepaidAsQueryParam() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/api?service=customer-prepaid-connector");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenReturn(response);

        // Act
        ClientHttpResponse result = interceptor.intercept(request, new byte[0], execution);

        // Assert
        assertNotNull(result);
        assertTrue(headers.containsKey(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, new byte[0]);
    }

    @Test
    void testIntercept_ExecutionThrowsIOException() throws IOException {
        // Arrange
        URI uri = URI.create("https://api.example.com/customer-prepaid-connector/customer");
        when(request.getURI()).thenReturn(uri);
        when(execution.execute(any(), any())).thenThrow(new IOException("Connection failed"));

        // Act & Assert
        assertThrows(IOException.class, () -> {
            interceptor.intercept(request, new byte[0], execution);
        });
    }
}
