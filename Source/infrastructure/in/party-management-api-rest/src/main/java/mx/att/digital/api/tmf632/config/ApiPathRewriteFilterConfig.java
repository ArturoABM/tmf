package mx.att.digital.api.tmf632.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Configuration for API path rewriting filter.
 * Registers a filter that rewrites incoming requests from /v5/** to /partyManagement/v5/**
 * to ensure TMF632 API paths conform to the expected pattern.
 */
@Configuration
public class ApiPathRewriteFilterConfig {
  private static final String MGMT_PREFIX = "/partyManagement";

    /**
     * Creates and configures a filter that rewrites API paths.
     * The filter intercepts requests to /v5/** and forwards them to /partyManagement/v5/**
     * while preserving the original request parameters and body.
     *
     * @return the configured filter registration bean
     */
    @Bean
  public FilterRegistrationBean<OncePerRequestFilter> apiPathRewriteFilter() {
    FilterRegistrationBean<OncePerRequestFilter> reg = new FilterRegistrationBean<>();
    reg.setFilter(new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
          throws ServletException, IOException {
        final String uri = request.getRequestURI();
        if (uri == null) { chain.doFilter(request, response); return; }

        if (uri.startsWith(MGMT_PREFIX + "/v5/")) {
          chain.doFilter(request, response);
          return;
        }

        final int idx = uri.indexOf("/v5/");
        if (idx >= 0) {
          final String normalized = uri.substring(idx);
          final String target = MGMT_PREFIX + normalized;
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
