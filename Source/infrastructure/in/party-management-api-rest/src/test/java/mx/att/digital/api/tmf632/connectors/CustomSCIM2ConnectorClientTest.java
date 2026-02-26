package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2DelResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2GetResponse;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.TokenRecord.Token;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomSCIM2ConnectorClientTest {

    @Mock
    RestTemplate restTemplate;

    @InjectMocks
    CustomSCIM2ConnectorClient client;

    @BeforeEach
    void setUp() {
        // configure private @Value fields via reflection
        ReflectionTestUtils.setField(client, "baseUrl", "http://ciam2/api/users");
        ReflectionTestUtils.setField(client, "urlTokenApi", "http://wso2/token");
        ReflectionTestUtils.setField(client, "username", "myUser");
        ReflectionTestUtils.setField(client, "password", "myPass");
    }

    @Test
    void createBasicAuthHeader_shouldReturnProperBasic() throws Exception {
        // call private method
        Method method = CustomSCIM2ConnectorClient.class
                .getDeclaredMethod("createBasicAuthHeader");
        method.setAccessible(true);

        String hdr = (String) method.invoke(client);
        String expected = "Basic " + Base64.getEncoder()
                .encodeToString("myUser:myPass".getBytes(StandardCharsets.UTF_8));

        assertEquals(expected, hdr);
    }

    @Test
    void getValidToken_success_setsValidToken() throws Exception {
        // prepare fake token JSON
        String json = "{\"access_token\":\"tok123\",\"expires_in\":3600}";
        ResponseEntity<String> tokenResp = new ResponseEntity<>(json, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("http://wso2/token"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(tokenResp);

        // invoke private getValidToken()
        Method m = CustomSCIM2ConnectorClient.class
                .getDeclaredMethod("getValidToken");
        m.setAccessible(true);
        m.invoke(client);

        // verify validToken was set
        Token tok = (Token) ReflectionTestUtils.getField(client, "validToken");
        assertNotNull(tok);
        assertEquals("tok123", tok.access_token());
    }

    @Test
    void getValidToken_onError_doesNotThrowAndLeavesValidTokenNull() throws Exception {
        // simulate exception in token call
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)))
            .thenThrow(new RuntimeException("fail"));

        Method m = CustomSCIM2ConnectorClient.class
                .getDeclaredMethod("getValidToken");
        m.setAccessible(true);
        // shouldn't throw
        m.invoke(client);

        assertNull(ReflectionTestUtils.getField(client, "validToken"));
    }

    @Test
    void retrieveUserInfoByName_success_returnsUser() throws Exception {
        // prepare spying on client to skip actual token-retrieval
        CustomSCIM2ConnectorClient spyClient = spy(client);
        // stub getValidToken to do nothing and set validToken manually
        Token fake = mock(Token.class);
        when(fake.access_token()).thenReturn("dummy");
        doNothing().when(spyClient).getValidToken();
        ReflectionTestUtils.setField(spyClient, "validToken", fake);

        // stub REST GET
        ResponseEntity<String> getResp = new ResponseEntity<>("{\"user\":{}}", HttpStatus.OK);
        when(restTemplate.exchange(
                eq("http://ciam2/api/users?userName=john"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(getResp);

        // stub mapping
        ObjectMapper mockMapper = mock(ObjectMapper.class);
        ReflectionTestUtils.setField(spyClient, "mapper", mockMapper);
        CustomSCIM2GetResponse fakeResp = mock(CustomSCIM2GetResponse.class);
        UserCIM2 dummyUser = mock(UserCIM2.class);
        when(fakeResp.user()).thenReturn(dummyUser);
        when(mockMapper.readValue(anyString(), eq(CustomSCIM2GetResponse.class)))
            .thenReturn(fakeResp);

        UserCIM2 result = spyClient.retrieveUserInfoByName("john");
        assertSame(dummyUser, result);
    }

    @Test
    void retrieveUserInfoByName_error_throwsConnectorException() {
        // simulate valid token OK
        String tokenJson = "{\"access_token\":\"t\",\"expires_in\":1}";
        when(restTemplate.exchange(
                eq("http://wso2/token"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(new ResponseEntity<>(tokenJson, HttpStatus.OK));

        // simulate GET failure
        when(restTemplate.exchange(
                contains("ciam2/api/users?userName=john"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)))
            .thenThrow(new RuntimeException("oops"));

        ConnectorRequestException ex = assertThrows(
            ConnectorRequestException.class,
            () -> client.retrieveUserInfoByName("john")
        );
        assertTrue(ex.getMessage().contains("Failed to retrieve individual"));
    }

    @Test
    void retrieveUserInfoById_success_returnsUser() throws Exception {
        // same pattern as byName
        CustomSCIM2ConnectorClient spyClient = spy(client);
        Token fake = mock(Token.class);
        when(fake.access_token()).thenReturn("tok");
        doNothing().when(spyClient).getValidToken();
        ReflectionTestUtils.setField(spyClient, "validToken", fake);

        ResponseEntity<String> getResp = new ResponseEntity<>("{\"user\":{}}", HttpStatus.OK);
        when(restTemplate.exchange(
                eq("http://ciam2/api/users/123"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(getResp);

        ObjectMapper mm = mock(ObjectMapper.class);
        ReflectionTestUtils.setField(spyClient, "mapper", mm);
        CustomSCIM2GetResponse fr = mock(CustomSCIM2GetResponse.class);
        UserCIM2 du = mock(UserCIM2.class);
        when(fr.user()).thenReturn(du);
        when(mm.readValue(anyString(), eq(CustomSCIM2GetResponse.class))).thenReturn(fr);

        assertSame(du, spyClient.retrieveUserInfoById("123"));
    }

    @Test
    void retrieveUserInfoById_error_throwsConnectorException() {
        // token OK
        when(restTemplate.exchange(
                eq("http://wso2/token"),
                eq(HttpMethod.POST),
                any(HttpEntity.class), eq(String.class)))
            .thenReturn(new ResponseEntity<>("{\"access_token\":\"x\"}", HttpStatus.OK));

        // GET fails
        when(restTemplate.exchange(
                contains("/123"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)))
            .thenThrow(new RuntimeException("fail"));

        assertThrows(ConnectorRequestException.class,
            () -> client.retrieveUserInfoById("123"));
    }

    @Test
    void deleteUserById_success_returnsDeletedUser() throws Exception {
        CustomSCIM2ConnectorClient spyClient = spy(client);
        Token fake = mock(Token.class);
        when(fake.access_token()).thenReturn("tok");
        doNothing().when(spyClient).getValidToken();
        ReflectionTestUtils.setField(spyClient, "validToken", fake);

        ResponseEntity<String> delResp = new ResponseEntity<>("{\"user\":{}}", HttpStatus.OK);
        when(restTemplate.exchange(
                eq("http://ciam2/api/users/321"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(delResp);

        ObjectMapper mm = mock(ObjectMapper.class);
        ReflectionTestUtils.setField(spyClient, "mapper", mm);
        CustomSCIM2DelResponse fr = mock(CustomSCIM2DelResponse.class);
        UserDeleteCIM2 du = mock(UserDeleteCIM2.class);
        when(fr.user()).thenReturn(du);
        when(mm.readValue(anyString(), eq(CustomSCIM2DelResponse.class))).thenReturn(fr);

        assertSame(du, spyClient.deleteUserById("321"));
    }

    @Test
    void deleteUserById_error_throwsConnectorException() {
        when(restTemplate.exchange(
                eq("http://wso2/token"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)))
            .thenReturn(new ResponseEntity<>("{\"access_token\":\"z\"}", HttpStatus.OK));

        when(restTemplate.exchange(
                contains("/999"),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                eq(String.class)))
            .thenThrow(new RuntimeException("fail"));

        assertThrows(ConnectorRequestException.class,
            () -> client.deleteUserById("999"));
    }
}
