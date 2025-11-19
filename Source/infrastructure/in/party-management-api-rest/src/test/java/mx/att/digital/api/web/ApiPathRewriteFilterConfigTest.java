package mx.att.digital.api.web;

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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiPathRewriteFilterConfigTest {

  @Mock
  HttpServletRequest request;

  @Mock
  HttpServletResponse response;

  @Mock
  FilterChain chain;

  @Test
  void apiPathRewriteFilter_forwardsV5PrefixToPartyManagement() throws ServletException, IOException {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();
    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();
    OncePerRequestFilter filter = bean.getFilter();

    assertNotNull(filter);

    String originalUri = "/v5/individual/123";
    when(request.getRequestURI()).thenReturn(originalUri);

    String expectedTarget = "/partyManagement" + originalUri;
    RequestDispatcher dispatcher = mock(RequestDispatcher.class);
    when(request.getRequestDispatcher(expectedTarget)).thenReturn(dispatcher);

    filter.doFilter(request, response, chain);

    verify(chain, never()).doFilter(any(), any());
    verify(request, times(1)).getRequestDispatcher(expectedTarget);
    verify(dispatcher, times(1)).forward(request, response);
  }

  @Test
  void apiPathRewriteFilter_leavesNonV5UrisUntouched() throws ServletException, IOException {
    ApiPathRewriteFilterConfig cfg = new ApiPathRewriteFilterConfig();
    FilterRegistrationBean<OncePerRequestFilter> bean = cfg.apiPathRewriteFilter();
    OncePerRequestFilter filter = bean.getFilter();

    when(request.getRequestURI()).thenReturn("/other/path/123");

    filter.doFilter(request, response, chain);

    verify(chain, times(1)).doFilter(request, response);
    verify(request, never()).getRequestDispatcher(any());
  }
}
