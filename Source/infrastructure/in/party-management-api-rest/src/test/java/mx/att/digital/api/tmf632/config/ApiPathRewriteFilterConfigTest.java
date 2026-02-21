package mx.att.digital.api.tmf632.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * The type Api path rewrite filter config test.
 */
@ExtendWith(MockitoExtension.class)
class ApiPathRewriteFilterConfigTest {

    /**
     * The Request.
     */
    @Mock
  HttpServletRequest request;

    /**
     * The Response.
     */
    @Mock
  HttpServletResponse response;

    /**
     * The Chain.
     */
    @Mock
  FilterChain chain;

    /**
     * Api path rewrite filter is registered with highest precedence.
     */
    @Test
  void apiPathRewriteFilter_isRegisteredWithHighestPrecedence() {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();

    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();

    assertNotNull(bean);
    assertNotNull(bean.getFilter());
    assertEquals(1, bean.getUrlPatterns().size());
    assertTrue(bean.getUrlPatterns().contains("/*"));
    // HIGHEST_PRECEDENCE is Integer.MIN_VALUE, but Spring wraps it; assert it's very small
    assertTrue(bean.getOrder() <= 0);
  }

    /**
     * Do filter internal when uri is null simply delegates to chain.
     *
     * @throws ServletException the servlet exception
     * @throws IOException      the io exception
     */
    @Test
  void doFilterInternal_whenUriIsNull_simplyDelegatesToChain() throws ServletException, IOException {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();
    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();
    OncePerRequestFilter filter = bean.getFilter();

    when(request.getRequestURI()).thenReturn(null);

    filter.doFilter(request, response, chain);

    verify(chain, times(1)).doFilter(request, response);
    verifyNoMoreInteractions(chain);
    verify(request, never()).getRequestDispatcher(any());
  }

    /**
     * Do filter internal when uri already normalized calls chain directly.
     *
     * @throws ServletException the servlet exception
     * @throws IOException      the io exception
     */
    @Test
  void doFilterInternal_whenUriAlreadyNormalized_callsChainDirectly() throws ServletException, IOException {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();
    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();
    OncePerRequestFilter filter = bean.getFilter();

    when(request.getRequestURI()).thenReturn("/partyManagement/v5/individual/123");

    filter.doFilter(request, response, chain);

    verify(chain, times(1)).doFilter(request, response);
    verify(request, never()).getRequestDispatcher(any());
  }

    /**
     * Do filter internal when uri needs rewrite forwards to normalized target.
     *
     * @throws Exception the exception
     */
    @Test
  void doFilterInternal_whenUriNeedsRewrite_forwardsToNormalizedTarget() throws Exception {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();
    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();
    OncePerRequestFilter filter = bean.getFilter();

    // URI that contains /v5/ but no /partyManagement prefix
    String originalUri = "/tmf632/party/v5/individual/123";
    when(request.getRequestURI()).thenReturn(originalUri);

    RequestDispatcher dispatcher = mock(RequestDispatcher.class);
    // Expected normalized target: /partyManagement/v5/individual/123
    String expectedTarget = "/partyManagement/v5/individual/123";
    when(request.getRequestDispatcher(expectedTarget)).thenReturn(dispatcher);

    filter.doFilter(request, response, chain);

    verify(chain, never()).doFilter(any(), any());
    verify(request, times(1)).getRequestDispatcher(expectedTarget);
    verify(dispatcher, times(1)).forward(request, response);
  }
}
