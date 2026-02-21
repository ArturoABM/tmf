package mx.att.digital.api.tmf632.config;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Interceptor que agrega Authorization: Basic ... únicamente a llamadas del conector PREPAID.
 * No modifica otras llamadas.
 */
public class PrepaidAuthInterceptor implements ClientHttpRequestInterceptor {

    private final String authHeaderValue;

    /**
     * Creates a new PrepaidAuthInterceptor with the specified credentials.
     *
     * @param username the username for basic authentication
     * @param password the password for basic authentication
     */
    public PrepaidAuthInterceptor(String username, String password) {
        String raw = (username == null ? "" : username) + ":" + (password == null ? "" : password);
        String basic = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        this.authHeaderValue = "Basic " + basic;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        String url = request.getURI().toString();
        // Solo para el conector PREPAID
        if (url.contains("customer-prepaid-connector")) {
            HttpHeaders headers = request.getHeaders();
            if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
                headers.add(HttpHeaders.AUTHORIZATION, authHeaderValue);
            }
        }
        return execution.execute(request, body);
    }
}