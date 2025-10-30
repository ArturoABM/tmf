package mx.att.digital.api.tmf632.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.core.Ordered;

import java.io.IOException;
import java.util.Collections;

/**
 * Rewrites the short form "/v5/**" into the canonical TMF path "/partyManagement/v5/**".
 * Ensure this package is under the application's component-scan base package.
 */
@Configuration
public class ApiPathRewriteFilterConfig {
  private static final String TARGET_PREFIX = "/partyManagement";

  @Bean
  public FilterRegistrationBean<OncePerRequestFilter> apiPathRewriteFilter() {
    FilterRegistrationBean<OncePerRequestFilter> reg = new FilterRegistrationBean<>();
    reg.setFilter(new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
          throws ServletException, IOException {
        final String uri = request.getRequestURI(); // e.g. "/v5/individual/123"
        if (uri != null && uri.startsWith("/v5/")) {
          final String target = TARGET_PREFIX + uri;
          request.getRequestDispatcher(target).forward(request, response);
          return;
        }
        chain.doFilter(request, response);
      }
    });
    reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
    reg.setUrlPatterns(Collections.singletonList("/*"));
    return reg;
  }
}
